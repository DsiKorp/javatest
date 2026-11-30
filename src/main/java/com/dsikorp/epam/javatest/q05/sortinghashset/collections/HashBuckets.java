package com.dsikorp.epam.javatest.q05.sortinghashset.collections;

import java.util.ArrayList;
import java.util.List;

/**
 * Modelo de la tabla de cubos en la que un {@link java.util.HashMap} (y por tanto un
 * {@link java.util.HashSet}) guarda sus elementos.
 *
 * <p><strong>Esto no es una colección.</strong> No implementa {@code Set} ni {@code Map}, no sabe
 * si un elemento está dentro ni cómo se elimina: sólo modela <em>dónde</em> acaba cada valor y en
 * qué orden se recorren los cubos. Su único propósito es hacer visible el motivo por el que un
 * {@code HashSet} de enteros no está ordenado, y permitir <em>predecir</em> el orden de iteración
 * que el JDK da de verdad.</p>
 *
 * <p>La tabla es un array de cubos cuyo tamaño es siempre una potencia de dos. Cada elemento cae
 * en el cubo {@code spread(hash) & (capacity - 1)}, y {@link java.util.HashMap} recorre la tabla
 * de índice 0 al último: de ahí que el orden de iteración dependa del hash y no del orden de
 * inserción.</p>
 *
 * <p><strong>Ejemplo:</strong></p>
 * <pre>{@code
 * HashBuckets buckets = new HashBuckets();
 * buckets.add(5);
 * buckets.add(100);
 *
 * buckets.buckets();          // [[100], [5]]  -> el cubo 4 y el cubo 5
 * buckets.iterationOrder();   // [100, 5]     -> el orden en que el HashSet los recorre
 * }</pre>
 *
 * <p><strong>Lo que este modelo no reproduce</strong> (está documentado a propósito, para no
 * prometer más de lo que se cumple): la <em>treeificación</em> de {@code HashMap}, que convierte un
 * cubo con 8 o más entradas en un árbol rojo-negro cuando la tabla tiene 64 o más casillas; ni la
 * clave {@code null}, que el JDK guarda en el cubo 0; ni las colisiones con objetos cuyo
 * {@code hashCode} coincida, que aquí no se pueden representar porque el modelo sólo trabaja con
 * {@code int}.</p>
 */
public final class HashBuckets {

	/** Capacidad inicial de la tabla, la misma que usa {@code new HashSet<>()}. */
	public static final int DEFAULT_CAPACITY = 16;

	/** Factor de carga: al superarlo, la tabla dobla su tamaño. */
	public static final double LOAD_FACTOR = 0.75;

	/** La tabla de cubos: un cubo por índice, en orden. */
	private List<List<Integer>> table;

	/** Número de casillas de la tabla (siempre una potencia de dos). */
	private int capacity;

	/** Número de elementos a partir del cual la tabla dobla su tamaño. */
	private int threshold;

	/** Número de elementos guardados. */
	private int size;

	/**
	 * Crea el modelo con la capacidad inicial por defecto (16 casillas).
	 */
	public HashBuckets() {
		this(DEFAULT_CAPACITY);
	}

	/**
	 * Crea el modelo con una capacidad inicial concreta, redondeada hacia arriba a la siguiente
	 * potencia de dos, igual que hace {@code HashMap}.
	 *
	 * @param initialCapacity número de casillas inicial
	 */
	public HashBuckets(int initialCapacity) {
		this.capacity = tableSizeFor(Math.max(initialCapacity, 1));
		this.threshold = (int) (capacity * LOAD_FACTOR);
		this.table = emptyTable(capacity);
	}

	/**
	 * Añade un valor al cubo que le corresponde por su hash. Si ya estaba, no lo añade otra vez:
	 * un {@code Set} no repite elementos.
	 *
	 * @param value valor a guardar
	 */
	public void add(int value) {
		List<Integer> bucket = table.get(bucketIndexOf(value));
		if (bucket.contains(value)) {
			return;
		}
		bucket.add(value);
		size++;
		if (size > threshold) {
			resize();
		}
	}

	/**
	 * Devuelve el índice del cubo en el que cae un valor con la capacidad actual.
	 *
	 * @param value valor cuyo cubo se busca
	 * @return el índice del cubo, entre 0 y {@code capacity - 1}
	 */
	public int bucketIndexOf(int value) {
		return spread(Integer.hashCode(value)) & (capacity - 1);
	}

	/**
	 * Devuelve los cubos no vacíos, en orden de índice.
	 *
	 * @return la lista de cubos con su contenido
	 */
	public List<List<Integer>> buckets() {
		List<List<Integer>> nonEmpty = new ArrayList<>();
		for (List<Integer> bucket : table) {
			if (!bucket.isEmpty()) {
				nonEmpty.add(List.copyOf(bucket));
			}
		}
		return nonEmpty;
	}

	/**
	 * Devuelve el orden en que se recorren los elementos: cubos de menor a mayor índice y, dentro
	 * de cada cubo, el orden de inserción. Es el orden que predice el JDK.
	 *
	 * @return los elementos en el orden de iteración predicted
	 */
	public List<Integer> iterationOrder() {
		List<Integer> order = new ArrayList<>(size);
		for (List<Integer> bucket : table) {
			order.addAll(bucket);
		}
		return order;
	}

	/**
	 * Devuelve el número de elementos guardados.
	 *
	 * @return el número de elementos
	 */
	public int size() {
		return size;
	}

	/**
	 * Devuelve el número de casillas de la tabla.
	 *
	 * @return la capacidad actual
	 */
	public int capacity() {
		return capacity;
	}

	/**
	 * Devuelve el número de elementos a partir del cual la tabla dobla su tamaño.
	 *
	 * @return el umbral actual
	 */
	public int threshold() {
		return threshold;
	}

	/**
	 * Dispersa el hash para que los bits altos también cuenten en el reparto de los cubos.
	 *
	 * <p>Es la misma operación que hace {@code HashMap.hash(Object)}: {@code h ^ (h >>> 16)}. Sin
	 * ella, dos claves que sólo se diferencian en sus bits altos caerían en el mismo cubo.</p>
	 *
	 * @param hash hash de la clave
	 * @return el hash disperso
	 */
	public static int spread(int hash) {
		return hash ^ (hash >>> 16);
	}

	/**
	 * Duplica la tabla y reparte cada cubo en dos, conservando el orden relativo dentro de cada
	 * cubo nuevo. Es la semántica de {@code HashMap.resize()} en Java 8 y posteriores.
	 */
	private void resize() {
		capacity = capacity << 1;
		threshold = (int) (capacity * LOAD_FACTOR);

		List<List<Integer>> resized = emptyTable(capacity);
		for (List<Integer> bucket : table) {
			for (Integer value : bucket) {
				resized.get(bucketIndexOf(value)).add(value);
			}
		}
		table = resized;
	}

	/**
	 * Crea una tabla vacía con el número de casillas indicado.
	 *
	 * @param capacity número de casillas
	 * @return la tabla vacía
	 */
	private static List<List<Integer>> emptyTable(int capacity) {
		List<List<Integer>> empty = new ArrayList<>(capacity);
		for (int i = 0; i < capacity; i++) {
			empty.add(new ArrayList<>());
		}
		return empty;
	}

	/**
	 * Devuelve la menor potencia de dos mayor o igual que el número dado, como
	 * {@code HashMap.tableSizeFor()}.
	 *
	 * @param capacity número de casillas deseado
	 * @return la potencia de dos correspondiente
	 */
	private static int tableSizeFor(int capacity) {
		int result = 1;
		while (result < capacity) {
			result = result << 1;
		}
		return result;
	}
}
