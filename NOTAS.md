# NOTAS · dónde lo dejamos

> Notas de continuidad del repo. No es documentación de ningún módulo (eso vive en `docs/`),
> sino el **estado del proyecto, lo que se decidió y lo que queda por hacer**, para poder
> retomarlo en otra sesión o en otro ordenador sin tener que reconstruir el contexto.
>
> Última actualización: **29 de noviembre de 2026**.

---

## 1. El repo en una línea

Banco de pruebas para el examen de entrevistas Java senior de EPAM (10 preguntas). Cada pregunta
del listado es un **módulo autónomo**: su implementación, sus tests, su endpoint HTTP de
autoverificación (`POST /api/qN/verify`) y su documentación.

**Java 25 · Spring Boot 4.2.0 · Maven · 121 tests.**

| # | Pregunta | Paquete | Autoverificación | Doc |
|---|---|---|---|---|
| 01 | ArrayList vs LinkedList | `q01.arraylistvslinkedlist` | `POST /api/q1/verify` (52 checks) | `docs/q01-arraylist-vs-linkedlist.md` |
| 02 | REST frente a SOAP | `q02.restvssoap` | `POST /api/q2/verify` (10 checks) | `docs/q02-rest-vs-soap.md` |
| 05 | Cómo ordenar un HashSet | `q05.sortinghashset` | `POST /api/q5/verify` (18 checks) | `docs/q05-sorting-a-hashset.md` |

Las preguntas **03, 04, 06, 07, 08, 09 y 10** del listado están pendientes. El esqueleto vacío de
algunas ya existe (`q10/getlimitations/…`), pero sin código.

---

## 2. Qué se hizo en la última sesión

### 2.1 Módulo q05 completo (punto 5)

La pregunta es *«How to sort HashSet of integers?»*. **No pide reimplementar ninguna colección**:
se usan `HashSet`, `TreeSet`, `LinkedHashSet` y `List` del JDK tal cual.

Lo propio del módulo es `collections/HashBuckets`: un **modelo** de la tabla de cubos de
`HashMap` que **no implementa `Set` ni `Map`** (hay un test que lo comprueba) y que sirve para
explicar y *predecir* el orden real de iteración del JDK. El check que cierra la pregunta es
*«el modelo de cubos predice el orden real de iteración del HashSet»*.

Ficheros creados (producción + tests + doc + colección de Postman):

```
src/main/java/com/dsikorp/epam/javatest/q05/sortinghashset/
├── collections/HashBuckets.java + package-info.java
├── dto/SortRequest.java, SortResponse.java
├── exception/InvalidValuesException.java
├── service/HashSetSortingService.java, HashSetVerificationService.java
├── verification/HashSetChecks.java            (18 checks)
└── web/HashSetSortingController.java, HashSetVerificationController.java, HashSetExceptionHandler.java

src/test/java/.../q05/sortinghashset/
├── collections/HashBucketsTest.java            (8 tests, incl. propiedad de 200 conjuntos)
├── service/HashSetSortingServiceTest.java      (5)
├── service/HashSetVerificationServiceTest.java (2)
└── web/HashSetSortingControllerTest.java       (3)

docs/q05-sorting-a-hashset.md
docs/postman/q05-sorting-a-hashset.postman_collection.json + .postman_environment.json
```

### 2.2 Upgrade a Spring Boot 4.2.0

**Una sola línea** en `pom.xml` (la versión del `spring-boot-starter-parent`). **No hizo falta tocar
ni una línea de código**: todo el repo es compatible.

| | antes | ahora |
|---|---|---|
| Spring Boot | 4.1.2 | **4.2.0** |
| Spring Framework | 7.0.10 | **7.1.0** |
| Spring WS | 5.0.3 | **5.1.0** |
| Jackson | 3.1.7 | 3.1.8 |

Verificado tras el upgrade: 121 tests en verde, los tres endpoints de autoverificación OK, el WSDL
y el OpenAPI servidos, y una petición SOAP real devolviendo el total correcto.

### 2.3 Java 25.0.5.1 + IntelliJ

- Instalada la última JDK 25 por SDKMAN: `25.0.5.1+2-tem`, y **puesta como default**
  (el symlink `~/.sdkman/candidates/java/current` apunta a ella).
- Reconstruido el proyecto con ella: 121 tests en verde.
- **IntelliJ** (`~/.config/JetBrains/IntelliJIdea2026.2/options/jdk.table.xml`): la entrada de JDK
  llamada `25` apuntaba a `25.0.4-tem`; se repointó a `25.0.5.1+2-tem` (139 referencias `jrt://`
  incluidas). Backup en `jdk.table.xml.bak`.

---

## 3. Decisiones de q05 que hay que conocer (para no romperlo)

1. **El `HashSet` del servicio se construye elemento a elemento** (`new HashSet<>()` + `add`), no
   con `new HashSet<>(values)`. El constructor de copia dimensiona la tabla de golpe con una
   fórmula que **ya cambió en el JDK 19** (`ceil(n/0.75)`); el camino incremental mantiene la tabla
   del modelo y la del JDK sincronizadas paso a paso. El resultado final coincide en los dos
   caminos, pero el incremental no depende de esa fórmula.
2. **`List.of(...).contains(null)` lanza `NullPointerException`**: las listas inmutables del JDK no
   admiten un `null` ni siquiera para buscarlo. Para detectar un `null` hay que **iterar**, no
   llamar a `contains` (por eso existe `HashSetSortingService.containsNull`).
3. **Los checks 6, 7 y 8 dependen de detalles de implementación del JDK** (capacidad inicial de 16,
   factor de carga 0,75 y el reparto de cubos al crecer la tabla). Se verificaron con JDK 25; si
   el JDK cambiara, falla justo el check que predice el orden, que es la comprobación que interesa.
4. `HashBuckets` **no** modela la *treeificación* de `HashMap` (cubo con 8+ entradas en tabla de
   64+ → árbol rojo-negro), ni la clave `null`, ni colisiones entre objetos con el mismo
   `hashCode`. Está escrito en el Javadoc de la clase y en el `package-info.java`.

---

## 4. Verificación

```bash
./mvnw -o clean verify              # 121 tests, offline
./mvnw -o test -Dtest='q05/**'      # sólo un módulo
./mvnw -o spring-boot:run           # http://localhost:8080/api

curl -s -X POST http://localhost:8080/api/q5/verify | jq '{total, passed, failed}'
curl -s -X POST http://localhost:8080/api/q5/sort \
  -H 'Content-Type: application/json' -d '{"values":[5,100,3,17,33,1]}' | jq
```

> `POST /api/q2/verify` **hace llamadas HTTP reales al propio servidor**: la app tiene que estar
> arrancada, y tarda varios segundos.

El build **debe** ir offline (`-o`); las dependencias (Spring Boot 4.2.0 incluida) ya están en
`~/.m2`. Si alguna vez falta alguna, hay red y basta con quitar el `-o`.

---

## 5. Qué NO viaja con el repo

Esto es **configuración de la máquina**, no del proyecto. En otro ordenador hay que rehacerlo:

| Qué | Dónde | Cómo |
|---|---|---|
| JDK 25.0.5.1 | SDKMAN | `sdk install java 25.0.5.1+2-tem` (SDKMAN la pone de default automáticamente) |
| IntelliJ → 25.0.5.1 | `~/.config/JetBrains/IntelliJIdea2026.2/options/jdk.table.xml` | o por GUI: File → Project Structure → SDKs |
| `.env` local | raíz del repo (ignorado por git) | copiar de `.env.example`; el prefijo `optional:` es obligatorio |
| Dependencias de Maven | `~/.m2` | se re-descargan (o copiar el `~/.m2`) |

---

## 6. Pendiente

### 6.1 Lo inmediato: commitear

**Todo el trabajo de esta sesión está sin commitear.** Para llevárselo a otro ordenador:

```bash
git add -A
git commit -m "feat: q05 ordenar un HashSet + upgrade a Spring Boot 4.2.0"
git push
```

Y en el otro ordenador:

```bash
git clone https://github.com/DsiKorp/javatest.git
cd javatest && ./mvnw -o clean verify
```

Rama: `main`, remoto `origin` → `https://github.com/DsiKorp/javatest.git`.

### 6.2 Módulos que faltan (del listado de EPAM)

| # | Pregunta | Enfoque |
|---|---|---|
| 03 | Merge vs rebase | Git puro: se puede resolver con llamadas reales al binario `git` sobre un repo temporal |
| 04 | Pirámide de testing | Las capas (unit, integration, component, E2E) implementadas de verdad + un endpoint que clasifique los tests del propio repo |
| 06 | Jerarquía de excepciones | `Throwable`/`Error`/`Exception`, checked vs unchecked, *fault barriers* |
| 07 | Rendimiento y profiling | Medición antes de optimizar: `jfr`, `async-profiler`, microbenchmarks |
| 08 | Redis con datos masivos | Troceado, compresión, y por qué la respuesta correcta suele ser «no metas eso en Redis» |
| 09 | AOP | Spring AOP y su trampa: proxy, reflection y el coste; self-invocation |
| 10 | Limitaciones de GET | Parámetros en la URL, longitud ~2K, idempotencia, semántica de caché (esqueleto ya creado en `q10/`) |

### 6.3 Mejoras opcionales

- **`.sdkmanrc`** en la raíz del repo para que el proyecto fije su JDK
  (`sdkman_java_version=25.0.5.1+2-tem` + `sdkman_auto_use=true`). Requiere activar
  `sdkman_auto_use` en `~/.sdkman/etc/config` y recargar la shell.
- Un `docs/q05-anatomia.html` al estilo de `docs/q01-anatomia.html` (el punto 1 tiene una
  profundización en HTML y el 5 no).
- Añadir la sección de q05 a `docs/q01-anatomia.html`… no: cada módulo con su propio fichero.

---

## 7. Trampas del entorno que ya están pisadas

- **El healthcheck de SDKMAN falla en shells no interactivas** con
  `curl: option --connect-timeout: expected a proper numerical parameter`. En una terminal normal
  `sdk` funciona: no está roto, es un artefacto de cómo se invoque la shell.
- **Al cambiar el default de Java, las terminales ya abiertas siguen con la anterior**: su PATH
  tiene la ruta vieja por delante de `current/bin`. Se arregla con `sdk use java <v>` o abriendo
  una terminal nueva.
- **`sdk upgrade java` no se queda en la 25**: sube a la última Java en general (actualmente la
  27). Para la línea 25 hay que instalar la versión concreta.
- `pom.xml` usa `spring-boot-starter-webmvc` y `spring-boot-starter-webmvc-test` (Boot 4 renombró
  los starters; **no** existen `spring-boot-starter-web` ni `spring-boot-starter-test`).
- En los tests con **MockMvc** las rutas van **sin** `/api`; sólo `ContextPathIntegrationTest`
  levanta un Tomcat real y comprueba la URL pública.

---

*El índice del examen es el [`README.md`](README.md). La guía de lectura es
[`docs/guia.html`](docs/guia.html).*
