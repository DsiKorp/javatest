# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Qué es este repo

Banco de pruebas para un examen de entrevistas Java senior (EPAM). Cada pregunta del listado se
resuelve como **un módulo autónomo**: su propia implementación, sus propios tests, su propio
contrato, su propio endpoint HTTP de autoverificación y su propia documentación. Java 25 ·
Spring Boot 4.1.2 · Maven · 103 tests.

Módulos implementados hoy:

| # | Pregunta | Paquete | Autoverificación | Doc |
|---|---|---|---|---|
| 01 | ArrayList vs LinkedList | `q01.arraylistvslinkedlist` | `POST /api/q1/verify` (52 checks) | `docs/q01-arraylist-vs-linkedlist.md` |
| 02 | REST frente a SOAP (WSDL + OpenAPI) | `q02.restvssoap` | `POST /api/q2/verify` (10 checks) | `docs/q02-rest-vs-soap.md` |

## Comandos

El build **debe** ir offline (`-o`): el entorno no tiene red y las dependencias ya están en `~/.m2`.

```bash
./mvnw -o clean verify              # compila + suite completa
./mvnw -o spring-boot:run           # arranca en http://localhost:8080/api
./mvnw -o test -Dtest=MyListContractTest          # una clase
./mvnw -o test -Dtest=MyListContractTest#someTest # un método
./mvnw -o test -Dtest='q01/**'                     # un paquete (patrón surefire)
```

Si el puerto 8080 está ocupado (p. ej. la app arrancada desde IntelliJ): `./mvnw -o spring-boot:run
-Dspring-boot.run.arguments=--server.port=8081`.

Comprobación rápida de los endpoints de autoverificación:

```bash
curl -s -X POST http://localhost:8080/api/q1/verify | jq '{total, passed, failed, durationMs}'
curl -s -X POST http://localhost:8080/api/q2/verify | jq '{total, passed, failed, durationMs}'
```

## Arquitectura

### Una pregunta = un paquete

```
src/main/java/com/dsikorp/epam/javatest/
├── JavatestApplication.java
├── common/                     ← sólo lo que de verdad comparten las preguntas
│   ├── dto/ErrorResponse.java
│   └── verification/           Check · CheckAction · CheckResult · VerificationReport ·
│                               VerificationRunner · Verifications
└── qNN/<tema>/                 ← minúsculas, sin separadores: q01.arraylistvslinkedlist
    ├── collections/            ← la implementación propia (el núcleo del ejercicio)
    ├── dto/                    ← records de entrada y salida
    ├── exception/              ← errores de dominio
    ├── service/                ← lógica de aplicación
    ├── verification/           ← la batería de comprobaciones del contrato
    └── web/                    ← controladores y manejo de errores
```

Los tests van en el paquete espejo bajo `src/test/java/...`.

**Reglas de aislamiento (no negociables):**

- Cada pregunta tiene su propio espacio de URLs (`/api/qNN/...`) y su propio `@RestControllerAdvice`.
- Spring deriva el **nombre del bean** del nombre de la clase, así que **dos preguntas no pueden
  tener clases con el mismo nombre simple** (q02 usa `ContractVerificationService`, no
  `VerificationService`).
- El `basePackages` del `@RestControllerAdvice` tiene que ser un **prefijo del paquete del
  controlador** que quiere cubrir: Spring compara ese prefijo con el paquete de la clase del
  controlador, no con el del advice. q01 usa `...q01.arraylistvslinkedlist.web` (allí sus
  controladores viven todos en `web`); q02 usa `...q02.restvssoap` (el módulo entero) porque los
  suyos están repartidos entre `rest`, `contract` y `web`. Lo seguro es copiar el patrón de q02.
- No se crea `common/` por si acaso: se extrae a `common/` sólo cuando dos preguntas necesitan
  lo mismo. Hoy lo que hay es el marco de verificación, que es genérico.

### Context-path y rutas

`server.servlet.context-path=/api` (en `application.properties`). El contenedor quita el
context-path antes de la petición, así que los `@RequestMapping` **no** llevan `/api`; cada módulo
añade su propio `/qNN`:

- `server.servlet.context-path=/api` + `@RequestMapping("/q1/lists")` → `http://localhost:8080/api/q1/lists`
- `@RequestMapping("/q2/rest/quotes")` → `http://localhost:8080/api/q2/rest/quotes`

La superficie HTTP completa (todo cuelga de `/api`):

| URL | Qué es |
|---|---|
| `POST /api/q1/verify` | informe de las 52 comprobaciones de q01 |
| `/api/q1/lists/{arraylist\|linkedlist}/{id}` | CRUD de listas (`ListType.parse` acepta `array-list`, `linked_list`… sin distinguir mayúsculas, guiones ni guiones bajos) |
| `POST /api/q2/verify` | informe de las 10 comprobaciones de q02 (**hace llamadas HTTP reales al propio servidor**: la app tiene que estar arrancada) |
| `POST /api/q2/rest/quotes` | la operación de negocio por REST |
| `POST /api/q2/soap/quote-service` | la misma operación por SOAP (la `soap:address` del WSDL) |
| `GET /api/q2/soap/quote-service.wsdl` | el WSDL |
| `GET /api/q2/openapi.yaml` \| `.json` | el contrato OpenAPI |

En los tests con **MockMvc** las rutas van **sin** `/api` (MockMvc manda la petición directamente
al dispatcher). Sólo `ContextPathIntegrationTest` levanta un Tomcat real y comprueba la URL pública.

> **Ojo con `README.md`:** su sección "Prefijo de las URLs" dice `server.servlet.context-path=/api/q1`
> y que la app arranca en `http://localhost:8080`. Está **desactualizado**: el valor real es `/api`
> (ver `application.properties`) y todo cuelga de `/api`. `CLAUDE.md` manda.

El servlet SOAP se registra a mano en `/q2/soap/*` (`spring.webservices.path=/q2/soap`), y su WSDL se
publica en `/api/q2/soap/quote-service.wsdl` (el servlet busca beans `WsdlDefinition` **por
nombre**, y el bean se llama `quote-service`).

### El marco de verificación (el corazón del repo)

Cada módulo expone un endpoint `/api/qN/verify` que ejecuta una suite de checks y devuelve un
informe JSON (`total`, `passed`, `failed`, `durationMs` + el detalle de cada check). El informe
**nunca "falla"**: recoge el resultado de cada comprobación para que quien evalúa vea qué pasa.

Puntos clave:

- Las suites de verificación viven en **código de producción** (es lo que se expone por HTTP), así
  que no pueden usar AssertJ (dependencia de test). `common/verification/Verifications` es su
  equivalente mínimo: `isTrue`, `equal`, `throwsException`; lanzan `AssertionError`.
- `Check` es un `record(String name, CheckAction action)`; `CheckAction` es un
  `@FunctionalInterface` con `void verify() throws Exception`. Un check que falla lanza
  `AssertionError`; cualquier otra excepción cuenta también como fallo.
- `VerificationRunner.run(impl, checks)` ejecuta cada `Check` capturando `AssertionError` y
  `Exception`; `VerificationRunner.toReport(...)` arma el `VerificationReport`.
- Los checks de q02 necesitan la URL del propio servidor: `ContractVerificationService.baseUrl()`
  la saca del `ServletWebServerApplicationContext` (puerto real + context path). Como los checks
  hacen llamadas HTTP de verdad (REST + SOAP + los dos contratos), `POST /api/q2/verify` sólo
  funciona **con la aplicación arrancada** y tarda varios segundos.

### q01 — ArrayList vs LinkedList

Familia copiada del diseño del JDK: `MyList<E> extends java.util.List<E>` →
`AbstractMyList<E>` (todos los algoritmos, una sola vez) → `MyArrayList<E>` (`Object[]`,
`RandomAccess`) y `MyLinkedList<E>` (nodos `prev/next`, `Deque`), más `MySubList<E>` (vista) y
`MyListIterator<E>` (fail-fast con `modCount`).

`AbstractMyList` sólo declara seis primitivas abstractas — `size`, `get`, `set`, `add(int,E)`,
`remove(int)`, `listIterator(int)`— y de ellas salen `indexOf`, `contains`, `toArray`, `toString`,
`equals`, `hashCode`, `addAll`, `removeAll`, `retainAll` y `sort` (merge sort propio y estable).

**Regla de oro del paquete:** ninguna clase de `q01/.../collections/` puede usar
`java.util.ArrayList`, `LinkedList`, `Collections`, `Arrays` ni `HashMap`. Sí se permiten las
*interfaces* del JDK (`List`, `Iterator`, `ListIterator`, `Deque`, `RandomAccess`) y las excepciones.
Implementar las interfaces está permitido; delegar en sus implementaciones, no.

`MyListMatchesJdkTest` es la prueba más fuerte del repo: aplica la misma secuencia de 500
operaciones aleatorias sobre la implementación propia y sobre `java.util.ArrayList`/`LinkedList`, y
compara tamaño, contenido, array, hash e igualdad después de **cada** operación.

### q02 — REST frente a SOAP

La misma operación de negocio (`PricingService`) expuesta en los dos protocolos, con los contratos
escritos a mano:

- SOAP: `src/main/resources/q02/wsdl/quote-service.wsdl` (WSDL 1.1 + XML Schema)
- REST: `src/main/resources/q02/contract/openapi.yaml` (OpenAPI 3.1), servido en
  `GET /api/q2/openapi.yaml` y `.json`

Los dos stubs de cliente (`client/`) imitan la forma de los generadores: `QuoteRestClient` lee
`servers[0].url` y `paths` del OpenAPI; `QuoteService`/`QuoteSoapClient` resuelven el
`soap:address` del WSDL y construyen el sobre SOAP a mano con el DOM del JDK.

El check clave es *"los dos contratos describen la misma operación"*: se parsean los dos ficheros
(WSDL con el DOM del JDK, OpenAPI con SnakeYAML), se extraen los campos de petición y respuesta de
cada uno y se comparan.

**Gotchas de Spring WS 5 + Spring Boot 4 (ya resueltos aquí, no reintroducirlos):**

- `@PayloadMethod` ya no existe → `@PayloadRoot(namespace, localPart)` + `@ResponsePayload`, y la
  clase del endpoint debe llevar `@Endpoint` (con `@Component` a secas el dispatcher responde
  «no mapping for request»).
- Boot 4 aparta su auto-configuración de web services en cuanto hay un `WsConfigurationSupport`
  (lo crea `@EnableWs`), así que el `ServletRegistrationBean<MessageDispatcherServlet>` hay que
  registrarlo a mano.
- El WSDL se publica en `<nombre-del-bean>.wsdl`, no en `?wsdl`.
- `wsdl4j` no está disponible en este entorno: Spring WS no puede generar el WSDL desde
  anotaciones, sólo servir uno escrito a mano.
- Los elementos hijos del payload SOAP tienen que ir **calificados con namespace**
  (`<ns2:sku>`, `<ns2:quantity>`, …, con `ns2` = `http://example.com/quote`). Si se mandan sin
  prefix (`<sku>`), JAXB no los enlaza, `quantity` se queda a 0 y el endpoint responde con un
  SOAP Fault «quantity must be greater than 0, was 0» — un fallo silencioso que parece de
  negocio. El `soap:address` del WSDL (`/api/q2/soap/quote-service`) es también la ruta a la que
  hay que POSTear: el servlet está mapeado a `/q2/soap/*` pero la operación vive en ese path.

### Configuración local

`application.properties` importa `optional:file:.env[.properties]`. El `.env` de la raíz está en
`.gitignore`; `.env.example` sí se versiona. Formato properties plano (`clave=valor`, sin comillas ni
`export`). El prefijo `optional:` es obligatorio: sin él Spring aborta si el fichero no existe.

## Convenciones de código

- **Javadoc en español en todas las clases y métodos públicos**, con un `<p>Ejemplo:</p>` en
  `<pre>{@code ...}</pre>` cuando la clase tiene API que merece explicación. Es la norma del repo.
- **Indentación con tabuladores**, como el resto del proyecto.
- Nombres de paquete y clase en camelCase, sin guiones.
- DTOs = `record`; los payloads de error usan siempre `common/dto/ErrorResponse` para que toda la
  API devuelva la misma forma.
- Nombres de clase en inglés, comentarios y documentación en español.
- La documentación de cada módulo va en `docs/qNN-<tema>.md`; `README.md` es sólo el índice.
  `docs/guia.html` es la guía de lectura y `docs/postman/` las colecciones de Postman.

## Documentos que conviene leer antes de tocar nada

- `README.md` — índice de los módulos, convención de paquetes, el prefijo de URLs (su sección del
  context-path está desactualizada, ver más arriba).
- `docs/guia.html` — mapa del proyecto, orden de lectura de q01, las seis decisiones que se
  preguntan en la entrevista, y los tres golpes de Spring WS 5 + Boot 4.
- `docs/q01-arraylist-vs-linkedlist.md` y `docs/q02-rest-vs-soap.md` — decisiones de diseño por módulo.
- `10 senior Java developer interview questions and answers.docx` — el listado de preguntas del
  examen que da origen a los módulos; `Resumen.txt` es la respuesta en borrador de la #1.
