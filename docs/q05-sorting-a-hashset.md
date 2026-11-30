# Cómo ordenar un HashSet de enteros — la respuesta corta y el porqué

Pregunta 5 del listado de EPAM. El enunciado pide dos cosas:

> «**5. How to sort HashSet of integers?** This is a tricky question, as the Set is by default an
> unordered structure. So the answer is simply no unless we use an additional data structure.
> Starting from this question, it's possible to: — Investigate the candidate's knowledge of Java
> collections. TreeSet, LinkedHashSet, and List are only some of the possible solutions. — Proceed
> further with HashSet's internal checks. Why do you think Sets are unordered? Why is it called a
> HASH set?»

**Lo que hace este módulo:** la respuesta literal (*no se puede*), las soluciones que sí funcionan,
y una explicación **verificable** de por qué el orden de un `HashSet` es el que es. Nada de esto
requiere reimplementar las colecciones del JDK: se usan `HashSet`, `TreeSet`, `LinkedHashSet` y
`List` tal cual, y sólo se añade un modelo pequeño de la tabla de cubos que **predice** el orden
real del JDK para poder compararlos.

---

## 1. La respuesta corta

> **No se puede ordenar un `HashSet`.** No porque el JDK lo prohíba, sino porque un `Set` **no
> tiene orden**: no ofrece ningún método para ordenar. Para tener un conjunto ordenado hace falta
> **otra estructura**: un `TreeSet` (orden natural), o copiar a un `List` y ordenarla.

La prueba es literal y está en la suite: la interfaz `Set` no declara ningún método `sort`.

```java
Arrays.stream(Set.class.getMethods()).anyMatch(m -> m.getName().equals("sort"));
// → false
Arrays.stream(List.class.getMethods()).anyMatch(m -> m.getName().equals("sort"));
// → true
```

Y `Collection` tampoco lo tiene: la capacidad de ordenar es de `List`, no de la jerarquía de
`Collection` en general. Por eso la respuesta a «¿cómo ordeno un `HashSet`?» es siempre «cambiando
de estructura», y nunca «llamando a un método que me falte».

---

## 2. Las soluciones

Todas dan el mismo resultado; lo que cambia es lo que cuestan y lo que significan.

| Solución | Cómo | Costo | Cuándo |
|---|---|---|---|
| `TreeSet` | `new TreeSet<>(hashSet)` | O(log n) por inserción, O(n log n) en total | Cuando el conjunto **debe** estar ordenado de forma permanente |
| `List` + `sort` | `new ArrayList<>(hashSet).sort(...)` | O(n log n) por la ordenación, O(n) de copia | Cuando sólo hay que ordenar **una vez** |
| `stream().sorted()` | `hashSet.stream().sorted().toList()` | Igual que la anterior, más el `Stream` | Cuando el caso ya es una tubería de `Stream` |
| `toArray()` + `Arrays.sort` | `Arrays.sort(hashSet.toArray(new Integer[0]))` | Igual | Cuando el destino es un array |
| `LinkedHashSet` | `new LinkedHashSet<>(hashSet)` | O(1) por inserción | **No ordena**: conserva el orden de inserción. Sirve cuando lo que se quiere es un orden *estable*, no un orden natural |
| `Comparator.reverseOrder()` | `new TreeSet<>(Comparator.reverseOrder())` | — | Para el orden inverso |

En Java 8+ el `TreeSet` también admite **orden por comparator**, no sólo orden natural:

```java
TreeSet<String> porLongitud = new TreeSet<>(Comparator.comparingInt(String::length));
```

### Un matiz que se lleva un `NullPointerException`

Un `HashSet` admite un `null`. Un `TreeSet` con orden natural **no**: al insertarlo explota un
`NullPointerException` dentro de `TreeMap.compare`. Es un buen motivo para rechazar el `null` en
la entrada (aquí, con un 400 y el `ErrorResponse` común de la API) y no dejarlo pasar hasta el
`TreeSet`.

---

## 3. Por qué un `HashSet` es «desordenado» y por qué se llama HASH set

Un `HashSet` no es una lista con los elementos desordenados: es **una tabla de cubos**. Cada
elemento se guarda en el cubo que le toca por su hash, y al iterar se recorre la tabla de cubos en
orden de índice. Por eso el orden depende del **hash**, no del orden de inserción.

Los tres pasos, tal y como los hace `java.util.HashMap`:

```java
// 1. El hash de la clave, disperso para que los bits altos también cuenten
int h = key.hashCode();          // Integer.hashCode(v) == v
int hash = h ^ (h >>> 16);       // HashMap.hash(key)

// 2. El cubo: la tabla es un array de tamaño potencia de dos
int index = hash & (capacity - 1);

// 3. Al iterar se recorre la tabla de índice 0 al último
for (Node<K, V>[] tab : table) { ... }
```

### La consecuencia práctica: el orden no depende de la inserción

```java
new HashSet<>(List.of(5, 100)).iterator()   // → 100, 5
new HashSet<>(List.of(100, 5)).iterator()   // → 100, 5   (¡el mismo!)
```

Los dos conjuntos.iteran igual: el `5` cae en el cubo 5 y el `100` en el cubo 4, así que el `100`
sale primero en los dos casos. Si el orden dependiera de la inserción, saldrían distintos.

### La trampa clásica: los enteros pequeños sí salen ordenados

```java
Set<Integer> set = new HashSet<>();
for (int i = 15; i >= 1; i--) set.add(i);
set  // → [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15]
```

Insertados en descendente y salen en ascendente. **No es un orden**: es que con una tabla de 16
casillas el cubo del número *es* el número (`15 & 15 == 15`). En cuanto la tabla crece a 32
casillas, `16 & 31 == 16` y el `16` cambia de cubo. Si el código depende de ese orden, funciona en
las pruebas y se rompe en producción.

### Y el orden ni siquiera es estable cuando el conjunto crece

```java
Set<Integer> set = new HashSet<>();
set.add(16);
set.add(5);
set  // → [16, 5]      con 16 casillas, el 16 va en el cubo 0

// ... y al insertar el elemento 13 (el umbral es 12), la tabla dobla:
set  // → [1, 2, ..., 12, 16]   con 32 casillas, el 16 pasa al cubo 16
```

El mismo conjunto, con los mismos elementos, **en un orden distinto** según cuándo se miró. Por eso
el contrato de `Set` dice «no se garantiza ningún orden»: es una promesa del JDK, no un descuido.

---

## 4. El modelo de cubos (`HashBuckets`)

Para que la explicación anterior sea algo más que una anecdote, el módulo trae un modelo de la
tabla: `collections/HashBuckets`.

**No es una colección.** No implementa `Set` ni `Map`, no sabe si un elemento está dentro ni cómo
se elimina. Sólo calcula:

- el **hash disperso** (`spread(h) = h ^ (h >>> 16)`),
- el **índice del cubo** (`spread(hash) & (capacity - 1)`),
- el **reparto** en cubos y el **orden de iteración** que predice,
- el **crecimiento** de la tabla: dobla cuando se supera el factor de carga (0,75) y reparte cada
  cubo en dos conservando el orden relativo de sus elementos.

```java
HashBuckets buckets = new HashBuckets();
for (Integer value : List.of(3, 17, 100, 5, 9, 33, 1)) buckets.add(value);

buckets.buckets();         // [[17, 33, 1], [3], [100], [5], [9]]
buckets.iterationOrder();  // [17, 33, 1, 3, 100, 5]
```

Y ese último orden **es exactamente** el que devuelve el `HashSet` del JDK con los mismos valores.
El check *«el modelo de cubos predice el orden real de iteración del HashSet»* compara las dos
listas y falla si el JDK deja de comportarse como se espera.

**Lo que el modelo no reproduce** (está escrito en el Javadoc de la clase, para no prometer más de
lo que se cumple):

- la *treeificación* de `HashMap`: un cubo con 8 o más entradas se convierte en un árbol
  rojo-negro cuando la tabla tiene 64 o más casillas;
- la clave `null`, que el JDK guarda en el cubo 0;
- las colisiones entre objetos con el mismo `hashCode`, porque el modelo sólo trabaja con `int`.

---

## 5. Estructura del paquete

```
src/main/java/com/dsikorp/epam/javatest/q05/sortinghashset/
├── collections/     HashBuckets: el modelo de la tabla de cubos
├── dto/             SortRequest, SortResponse
├── exception/       InvalidValuesException
├── service/         HashSetSortingService, HashSetVerificationService
├── verification/    HashSetChecks: las 18 comprobaciones
└── web/             HashSetSortingController, HashSetVerificationController,
                     HashSetExceptionHandler
```

Los tests van en el paquete espejo, bajo `src/test/java/.../q05/sortinghashset/`.

---

## 6. Cómo ejecutarlo

```bash
./mvnw -o clean verify      # compila y pasa toda la suite (121 tests)
./mvnw -o spring-boot:run   # arranca en http://localhost:8080/api
./mvnw -o test -Dtest='q05/**'
```

---

## 7. La prueba en un click

```bash
curl -s -X POST http://localhost:8080/api/q5/verify | jq '{total, passed, failed, durationMs}'
# → { "total": 18, "passed": 18, "failed": 0, "durationMs": 27 }
```

Las dieciocho comprobaciones:

| # | Grupo | Comprobación |
|---|---|---|
| 1 | HashSet | La interfaz `Set` no ofrece ningún método para ordenar |
| 2 | HashSet | La interfaz `List` sí ofrece `sort`: por eso el `List` es la estructura adicional |
| 3 | HashSet | Ordenar una copia no ordena el `HashSet` original |
| 4 | HashSet | Un `HashSet` no implementa `SortedSet` |
| 5 | HashSet | El orden de iteración no depende del orden de inserción |
| 6 | HashSet | Los enteros pequeños se iteran en ascendente: es la casualidad del cubo, no un orden |
| 7 | HashSet | El orden de iteración cambia cuando la tabla crece |
| 8 | HashSet | **El modelo de cubos predice el orden real de iteración del `HashSet`** |
| 9 | Soluciones | Un `TreeSet` itera en orden natural ascendente |
| 10 | Soluciones | Copiar el `HashSet` en un `TreeSet` produce el mismo resultado ordenado |
| 11 | Soluciones | Un `LinkedHashSet` conserva el orden de inserción (y por eso no está ordenado) |
| 12 | Soluciones | Copiar a `List` y llamar a `List.sort` produce el orden natural |
| 13 | Soluciones | El `stream().sorted()` produce el mismo resultado que `List.sort` |
| 14 | Soluciones | Ordenar el array de `toArray()` produce el mismo resultado |
| 15 | Soluciones | Las cuatro soluciones coinciden exactamente |
| 16 | Soluciones | El orden descendente se consigue con `Comparator.reverseOrder()` |
| 17 | Soluciones | Un `TreeSet` con orden natural no admite `null`, un `HashSet` sí |
| 18 | Soluciones | El `TreeSet` conserva el número de elementos: deduplica igual que el `HashSet` |

La comprobación 8 es la que une las dos mitades de la pregunta: el modelo explica el orden y el
JDK lo confirma.

---

## 8. API REST

| Método | Ruta | Body | Respuesta |
|---|---|---|---|
| `POST` | `/api/q5/sort` | `{"values":[5,100,3,17,33,1]}` | los seis órdenes y la comparación |
| `GET`/`POST` | `/api/q5/verify` | — | informe de las 18 comprobaciones |

```bash
curl -s -X POST http://localhost:8080/api/q5/sort \
  -H 'Content-Type: application/json' \
  -d '{"values":[5,100,3,17,33,1]}' | jq
```

```json
{
  "hashSetOrder":       [17, 33, 1, 3, 100, 5],
  "bucketModelOrder":   [17, 33, 1, 3, 100, 5],
  "treeSetOrder":       [1, 3, 5, 17, 33, 100],
  "linkedHashSetOrder": [5, 100, 3, 17, 33, 1],
  "sortedAscending":    [1, 3, 5, 17, 33, 100],
  "sortedDescending":   [100, 33, 17, 5, 3, 1],
  "hashSetOrderIsSorted": false
}
```

| Error | Cuándo | Respuesta |
|---|---|---|
| `400` | La lista de valores está vacía | `ErrorResponse` con `message: "the list of values is empty"` |
| `400` | La lista contiene un `null` | `ErrorResponse` con `message: "the list of values contains a null…"` |

La colección de Postman con las cinco peticiones (la suite, los tres casos y los dos errores) está
en [`docs/postman/q05-sorting-a-hashset.postman_collection.json`](postman/q05-sorting-a-hashset.postman_collection.json).

---

## 9. Decisiones de diseño

- **No se reimplementa ninguna colección del JDK.** La pregunta no lo pide: pide conocer el
  comportamiento de las que hay. `HashSet`, `TreeSet`, `LinkedHashSet` y `List` se usan tal cual.
- **El `HashSet` se construye elemento a elemento**, no con `new HashSet<>(values)`. El
  constructor de copia dimensiona la tabla de golpe con una fórmula que ya cambió en el JDK 19
  (`ceil(n/0.75)` redondeado a potencia de dos); el camino incremental hace que la tabla del modelo
  y la del JDK crezcan en el mismo momento (al superar el factor de carga). El resultado final
  coincide en los dos caminos, pero el incremental no depende de esa fórmula.
- **`HashBuckets` no es una colección**, y su propio test lo comprueba (`isNotInstanceOf(Set.class)`).
  Es un modelo del mecanismo, no una imitación de la estructura.
- **Los checks que dependen del JDK** (capacidad inicial de 16, factor de carga 0,75 y el reparto
  de los cubos al crecer) son checks del modelo *contra* el JDK real. Si el JDK cambiara, fallaría
  el check que predice el orden: que es exactamente la comprobación que interesa.

---

## 10. Tests

| Test | Qué cubre |
|---|---|
| `HashBucketsTest` | El hash disperso, el índice del cubo, el orden de iteración, el crecimiento de la tabla y la conservación del orden dentro de un cubo al redimensionar; y una **propiedad**: 200 conjuntos pseudoaleatorios (semilla fija) en los que el modelo predice el orden del JDK |
| `HashSetSortingServiceTest` | Los seis órdenes que devuelve el servicio y las dos reglas de dominio (lista vacía y `null`) |
| `HashSetVerificationServiceTest` | Que las 18 comprobaciones se superan sobre el JDK que las ejecuta, y que el informe viene en los dos grupos |
| `HashSetSortingControllerTest` | El contrato HTTP de `/q5/sort`: los valores de la respuesta y los dos 400 con el `ErrorResponse` común de la API |

---

*Volver al [índice del examen](../README.md).*
