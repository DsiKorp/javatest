/**
 * El modelo de la tabla de cubos de un {@code HashMap}:
 * {@link com.dsikorp.epam.javatest.q05.sortinghashset.collections.HashBuckets}.
 *
 * <h2>Regla de oro de este paquete</h2>
 * <p>La pregunta 5 <strong>no pide reimplementar ninguna colección</strong>: pregunta por el
 * comportamiento de las que ya existen. Por eso en este paquete <strong>no hay ninguna
 * implementación de {@code Set} ni de {@code Map}</strong>, y
 * {@link com.dsikorp.epam.javatest.q05.sortinghashset.collections.HashBuckets} no es una
 * excepción: es un <em>modelo</em> del mecanismo, no una imitación de la estructura.</p>
 *
 * <p>Lo que sí hace el modelo es calcular a mano la aritmética que el JDK hace en su tabla:
 * el hash disperso ({@code h ^ (h >>> 16)}), el índice del cubo
 * ({@code spread(hash) & (capacity - 1)}), el reparto de los cubos al crecer la tabla y el
 * orden en que se recorren. Ese cálculo es lo que permite <strong>predecir</strong> el orden de
 * iteración del {@code HashSet} del JDK y comprobar, check a check, que la predicción es
 * correcta.</p>
 *
 * <p><strong>Ejemplo.</strong> El modelo y el JDK tienen que contar lo mismo:</p>
 * <pre>{@code
 * HashBuckets modelo = new HashBuckets();
 * for (Integer valor : List.of(3, 17, 100, 5, 9, 33, 1)) {
 * modelo.add(valor);
 * }
 *
 * modelo.iterationOrder();   // [17, 33, 1, 3, 100, 5, 9]
 * new HashSet&lt;&gt;(List.of(3, 17, 100, 5, 9, 33, 1));   // itera igual
 * }</pre>
 *
 * <p><strong>Lo que el modelo no reproduce</strong> (está escrito en el Javadoc de la clase):
 * la <em>treeificación</em> de {@code HashMap} (un cubo con 8 o más entradas en una tabla de 64 o
 * más casillas se convierte en un árbol rojo-negro), ni la clave {@code null}, ni las colisiones
 * entre objetos con el mismo {@code hashCode}.</p>
 */
package com.dsikorp.epam.javatest.q05.sortinghashset.collections;
