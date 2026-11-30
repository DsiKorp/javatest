package com.dsikorp.epam.javatest.q05.sortinghashset.verification;

import static com.dsikorp.epam.javatest.common.verification.Verifications.equal;
import static com.dsikorp.epam.javatest.common.verification.Verifications.isTrue;
import static com.dsikorp.epam.javatest.common.verification.Verifications.throwsException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.IntStream;

import com.dsikorp.epam.javatest.common.verification.Check;
import com.dsikorp.epam.javatest.q05.sortinghashset.collections.HashBuckets;

/**
 * La batería de comprobaciones de la pregunta 5.
 *
 * <p>Está partida en dos grupos, porque son dos respuestas distintas:</p>
 * <ul>
 * <li>{@link #unorderedChecks()}: por qué un {@code HashSet} no se puede ordenar en el sitio y por
 * qué su orden de iteración es el que es. Etiqueta: {@code HashSet}.</li>
 * <li>{@link #sortingSolutionsChecks()}: las formas de conseguir un conjunto ordenado. Etiqueta:
 * {@code TreeSet | LinkedHashSet | List}.</li>
 * </ul>
 *
 * <p>Las comprobaciones que dependen de detalles de implementación del JDK (la capacidad inicial
 * de 16 casillas, el factor de carga 0,75 y el reparto de los cubos al crecer la tabla) son
 * comprobaciones <em>del modelo de cubos contra el JDK real</em>: si el JDK cambiara su
 * comportamiento, fallaría el check que predice el orden, que es justo el que interesa
 * comprobar.</p>
 */
public final class HashSetChecks {

	/** Etiqueta del grupo que describe el comportamiento del {@code HashSet}. */
	public static final String HASH_SET = "HashSet";

	/** Etiqueta del grupo que describe las soluciones de ordenación. */
	public static final String SORTING_SOLUTIONS = "TreeSet | LinkedHashSet | List";

	/** Los enteros del 1 al 15, que con una tabla de 16 casillas caen en el cubo de su valor. */
	private static final List<Integer> SMALL_INTEGERS = IntStream.rangeClosed(1, 15).boxed().toList();

	/** Un conjunto cuyo orden de iteración no coincide con ningún orden natural. */
	private static final List<Integer> HASH_ORDERED_EXAMPLE = List.of(3, 17, 100, 5, 9, 33, 1);

	private HashSetChecks() {
	}

	/**
	 * Devuelve las comprobaciones sobre el {@code HashSet}: por qué no se puede ordenar en el sitio
	 * y por qué su orden de iteración es el que es.
	 *
	 * @return las comprobaciones del grupo {@code HashSet}
	 */
	public static List<Check> unorderedChecks() {
		List<Check> checks = new ArrayList<>();

		checks.add(new Check("la interfaz Set no ofrece ningún método para ordenar", () -> {
			isTrue(!declaresSort(Set.class), "Set no debe declarar ningún método 'sort'");
			isTrue(!declaresSort(Collection.class), "Collection tampoco debe declarar ningún método 'sort'");
		}));

		checks.add(new Check("la interfaz List sí ofrece sort: por eso el List es la estructura adicional", () -> {
			isTrue(declaresSort(List.class), "List debe declarar un método 'sort'");
		}));

		checks.add(new Check("ordenar una copia no ordena el HashSet original", () -> {
			Set<Integer> hashSet = new HashSet<>();
			hashSet.add(5);
			hashSet.add(100);

			List<Integer> copy = new ArrayList<>(hashSet);
			copy.sort(Comparator.naturalOrder());

			equal(List.of(5, 100), copy, "la copia debe quedar ordenada");
			equal(List.of(100, 5), new ArrayList<>(hashSet), "el HashSet conserva su orden de iteración");
		}));

		checks.add(new Check("un HashSet no implementa SortedSet", () -> {
			Set<Integer> hashSet = new HashSet<>();
			isTrue(!(hashSet instanceof SortedSet), "un HashSet no puede ser un SortedSet");
		}));

		checks.add(new Check("el orden de iteración no depende del orden de inserción", () -> {
			Set<Integer> primero = new HashSet<>();
			primero.add(5);
			primero.add(100);

			Set<Integer> segundo = new HashSet<>();
			segundo.add(100);
			segundo.add(5);

			equal(new ArrayList<>(primero), new ArrayList<>(segundo),
					"los dos conjuntos deben iterar en el mismo orden");
			equal(List.of(100, 5), new ArrayList<>(primero), "el orden real de iteración");
		}));

		checks.add(new Check("los enteros pequeños se iteran en ascendente: es la casualidad del cubo, no un orden", () -> {
			Set<Integer> hashSet = new HashSet<>();
			for (int value = 15; value >= 1; value--) {
				hashSet.add(value);
			}
			equal(SMALL_INTEGERS, new ArrayList<>(hashSet), "el orden de iteración");

			HashBuckets model = new HashBuckets();
			for (Integer value : SMALL_INTEGERS) {
				model.add(value);
			}
			isTrue(model.bucketIndexOf(7) == 7, "con esta tabla, el cubo del 7 es el 7");
			equal(SMALL_INTEGERS, model.iterationOrder(), "el modelo explica ese orden");
		}));

		checks.add(new Check("el orden de iteración cambia cuando la tabla crece", () -> {
			Set<Integer> hashSet = new HashSet<>();
			hashSet.add(16);
			hashSet.add(5);
			equal(List.of(16, 5), new ArrayList<>(hashSet), "con 16 casillas, el 16 va primero");

			for (int value = 1; value <= 12; value++) {
				hashSet.add(value);
			}

			equal(13, hashSet.size(), "el número de elementos");
			List<Integer> afterResize = new ArrayList<>(hashSet);
			isTrue(afterResize.indexOf(16) > afterResize.indexOf(5),
					"tras crecer la tabla, el 16 va detrás del 5: " + afterResize);
		}));

		checks.add(new Check("el modelo de cubos predice el orden real de iteración del HashSet", () -> {
			Set<Integer> hashSet = new HashSet<>();
			for (Integer value : HASH_ORDERED_EXAMPLE) {
				hashSet.add(value);
			}

			HashBuckets model = new HashBuckets();
			for (Integer value : HASH_ORDERED_EXAMPLE) {
				model.add(value);
			}

			equal(List.of(17, 33, 1, 3, 100, 5, 9), new ArrayList<>(hashSet), "el orden real del JDK");
			equal(new ArrayList<>(hashSet), model.iterationOrder(), "el modelo debe predecir ese orden");
		}));

		return checks;
	}

	/**
	 * Devuelve las comprobaciones sobre las soluciones de ordenación.
	 *
	 * @return las comprobaciones del grupo {@code TreeSet | LinkedHashSet | List}
	 */
	public static List<Check> sortingSolutionsChecks() {
		List<Check> checks = new ArrayList<>();

		checks.add(new Check("un TreeSet itera en orden natural ascendente", () -> {
			TreeSet<Integer> treeSet = new TreeSet<>(List.of(5, 100, 3));
			equal(List.of(3, 5, 100), new ArrayList<>(treeSet), "el orden natural");
		}));

		checks.add(new Check("copiar el HashSet en un TreeSet produce el mismo resultado ordenado", () -> {
			Set<Integer> hashSet = new HashSet<>();
			hashSet.add(5);
			hashSet.add(100);
			hashSet.add(3);

			equal(List.of(3, 5, 100), new ArrayList<>(new TreeSet<>(hashSet)), "la copia ordenada");
		}));

		checks.add(new Check("un LinkedHashSet conserva el orden de inserción (y por eso no está ordenado)", () -> {
			LinkedHashSet<Integer> linked = new LinkedHashSet<>(List.of(5, 100, 3));
			equal(List.of(5, 100, 3), new ArrayList<>(linked), "el orden de inserción");
		}));

		checks.add(new Check("copiar a List y llamar a List.sort produce el orden natural", () -> {
			Set<Integer> hashSet = new HashSet<>();
			hashSet.add(5);
			hashSet.add(100);
			hashSet.add(3);

			List<Integer> list = new ArrayList<>(hashSet);
			list.sort(Comparator.naturalOrder());
			equal(List.of(3, 5, 100), list, "la lista ordenada");
		}));

		checks.add(new Check("el stream sorted() produce el mismo resultado que List.sort", () -> {
			Set<Integer> hashSet = new HashSet<>();
			hashSet.add(5);
			hashSet.add(100);
			hashSet.add(3);

			equal(List.of(3, 5, 100), hashSet.stream().sorted().toList(), "el stream ordenado");
		}));

		checks.add(new Check("ordenar el array de toArray produce el mismo resultado", () -> {
			Set<Integer> hashSet = new HashSet<>();
			hashSet.add(5);
			hashSet.add(100);
			hashSet.add(3);

			Integer[] array = hashSet.toArray(new Integer[0]);
			Arrays.sort(array);
			equal(List.of(3, 5, 100), List.of(array), "el array ordenado");
		}));

		checks.add(new Check("las cuatro soluciones coinciden exactamente", () -> {
			Set<Integer> hashSet = new HashSet<>();
			for (Integer value : List.of(5, 100, 3, 17, 33, 1)) {
				hashSet.add(value);
			}
			List<Integer> expected = List.of(1, 3, 5, 17, 33, 100);

			equal(expected, new ArrayList<>(new TreeSet<>(hashSet)), "la solución con TreeSet");

			List<Integer> list = new ArrayList<>(hashSet);
			list.sort(Comparator.naturalOrder());
			equal(expected, list, "la solución con List.sort");

			equal(expected, hashSet.stream().sorted().toList(), "la solución con el stream");

			Integer[] array = hashSet.toArray(new Integer[0]);
			Arrays.sort(array);
			equal(expected, List.of(array), "la solución con toArray y Arrays.sort");
		}));

		checks.add(new Check("el orden descendente se consigue con Comparator.reverseOrder()", () -> {
			Set<Integer> hashSet = new HashSet<>();
			hashSet.add(5);
			hashSet.add(100);
			hashSet.add(3);
			List<Integer> expected = List.of(100, 5, 3);

			TreeSet<Integer> treeSet = new TreeSet<>(Comparator.reverseOrder());
			treeSet.addAll(hashSet);
			equal(expected, new ArrayList<>(treeSet), "el TreeSet descendente");

			List<Integer> list = new ArrayList<>(hashSet);
			list.sort(Comparator.reverseOrder());
			equal(expected, list, "la lista descendente");
		}));

		checks.add(new Check("un TreeSet con orden natural no admite null, un HashSet sí", () -> {
			Set<Integer> hashSet = new HashSet<>();
			hashSet.add(null);
			isTrue(hashSet.contains(null), "el HashSet admite un null");

			throwsException(NullPointerException.class, () -> new TreeSet<>(hashSet),
					"el TreeSet con orden natural no puede admitir un null");
		}));

		checks.add(new Check("el TreeSet conserva el número de elementos: deduplica igual que el HashSet", () -> {
			Set<Integer> hashSet = new HashSet<>();
			for (Integer value : List.of(5, 5, 100, 3)) {
				hashSet.add(value);
			}
			equal(3, hashSet.size(), "el tamaño del HashSet");
			equal(3, new TreeSet<>(hashSet).size(), "el tamaño del TreeSet");
		}));

		return checks;
	}

	/**
	 * Indica si una interfaz declara algún método llamado {@code sort}.
	 *
	 * @param type la interfaz que se inspecciona
	 * @return si declara un método 'sort'
	 */
	private static boolean declaresSort(Class<?> type) {
		return Arrays.stream(type.getMethods()).anyMatch(method -> "sort".equals(method.getName()));
	}
}
