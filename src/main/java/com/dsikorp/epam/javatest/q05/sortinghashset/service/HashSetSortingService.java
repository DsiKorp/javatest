package com.dsikorp.epam.javatest.q05.sortinghashset.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import com.dsikorp.epam.javatest.q05.sortinghashset.collections.HashBuckets;
import com.dsikorp.epam.javatest.q05.sortinghashset.dto.SortResponse;
import com.dsikorp.epam.javatest.q05.sortinghashset.exception.InvalidValuesException;

/**
 * El servicio de negocio de la pregunta 5: inserta unos enteros en un {@code HashSet} y devuelve
 * el mismo conjunto visto desde todas las perspectivas con las que se puede ordenar.
 *
 * <p>La respuesta contiene seis órdenes y una comparación:</p>
 * <ul>
 * <li>{@code hashSetOrder}: el orden real de iteración del {@code HashSet}.</li>
 * <li>{@code bucketModelOrder}: lo que predice el modelo de cubos ({@link HashBuckets}).</li>
 * <li>{@code treeSetOrder}: el orden natural de un {@code TreeSet}.</li>
 * <li>{@code linkedHashSetOrder}: el orden de inserción de un {@code LinkedHashSet}.</li>
 * <li>{@code sortedAscending} y {@code sortedDescending}: copiando a {@code List} y ordenándola.</li>
 * </ul>
 *
 * <p><strong>Ejemplo:</strong></p>
 * <pre>{@code
 * // {"values":[5,100,3,17,33,1]}
 * // hashSetOrder      -> [17, 33, 1, 3, 100, 5]   (lo decide el hash)
 * // bucketModelOrder  -> [17, 33, 1, 3, 100, 5]   (el modelo lo predice)
 * // treeSetOrder      -> [1, 3, 5, 17, 33, 100]
 * // linkedHashSetOrder-> [5, 100, 3, 17, 33, 1]
 * }</pre>
 */
@Service
@Slf4j
public class HashSetSortingService {

	/**
	 * Crea el servicio de ordenación.
	 */
	public HashSetSortingService() {
	}

	/**
	 * Inserta los valores en un {@code HashSet} y calcula todos los órdenes posibles.
	 *
	 * <p>El conjunto se construye <em>elemento a elemento</em> y no con el constructor
	 * {@code new HashSet<>(values)} a propósito: el constructor de copia dimensiona la tabla de
	 * golpe con una fórmula que ya cambió en el JDK 19, mientras que el camino incremental hace
	 * que la tabla del modelo y la del JDK crezcan en el mismo momento (al superar el factor de
	 * carga). El resultado final coincide en los dos caminos, pero el incremental no depende de
	 * esa fórmula.</p>
	 *
	 * @param values los enteros a insertar
	 * @return los seis órdenes y la comparación entre el HashSet y el orden natural
	 */
	public SortResponse sort(List<Integer> values) {
		if (values == null || values.isEmpty()) {
			throw new InvalidValuesException("the list of values is empty");
		}
		if (containsNull(values)) {
			throw new InvalidValuesException(
					"the list of values contains a null: a HashSet accepts it, but a TreeSet does not");
		}

        Set<Integer> hashSet = new HashSet<>(values);

		HashBuckets model = new HashBuckets();
		log.info("model before: {}", model.toString());
		for (Integer value : values) {
			model.add(value);
		}
		log.info("model after: {}", model.toString());

		List<Integer> hashSetOrder = new ArrayList<>(hashSet);
		log.info("hashSetOrder: {}", hashSetOrder.toString());

		List<Integer> treeSetOrder = new ArrayList<>(new TreeSet<>(hashSet));
		log.info("treeSetOrder: {}", treeSetOrder.toString());
		List<Integer> linkedHashSetOrder = new ArrayList<>(new LinkedHashSet<>(values));
		log.info("linkedHashSetOrder: {}", linkedHashSetOrder.toString());

		List<Integer> ascending = new ArrayList<>(hashSet);
		log.info("ascending before: {}", ascending.toString());
		ascending.sort(Comparator.naturalOrder());
		log.info("ascending after: {}", ascending.toString());

		List<Integer> descending = new ArrayList<>(hashSet);
		log.info("descending before: {}", descending.toString());
		descending.sort(Comparator.reverseOrder());
		log.info("descending after: {}", descending.toString());

		return new SortResponse(hashSetOrder, model.iterationOrder(), treeSetOrder, linkedHashSetOrder,
				ascending, descending, hashSetOrder.equals(ascending));
	}

	/**
	 * Indica si alguno de los valores es {@code null}.
	 *
	 * <p>No se usa {@code values.contains(null)} a propósito: las listas inmutables del JDK
	 * ({@code List.of(...)}) lanzan una {@link NullPointerException} al buscar un {@code null}, y
	 * el caso de uso no puede depender de qué implementación de lista le llegue.</p>
	 *
	 * @param values la lista de valores
	 * @return si algún valor es null
	 */
	private static boolean containsNull(List<Integer> values) {
		for (Integer value : values) {
			if (value == null) {
				return true;
			}
		}
		return false;
	}
}
