package com.dsikorp.epam.javatest.q05.sortinghashset.dto;

import java.util.List;

/**
 * Respuesta de la ordenación: los mismos enteros vistos desde las seis perspectivas que pide la
 * pregunta.
 *
 * <p>Es la respuesta que resume la pregunta 5 de un vistazo: un {@code HashSet} no está ordenado
 * (su orden depende del hash), y ordenarlo exige cambiar de estructura.</p>
 *
 * @param hashSetOrder el orden real de iteración del {@code HashSet}
 * @param bucketModelOrder el orden que predice el modelo de cubos ({@code HashBuckets})
 * @param treeSetOrder el orden natural de un {@code TreeSet}
 * @param linkedHashSetOrder el orden de inserción de un {@code LinkedHashSet}
 * @param sortedAscending el resultado de copiar a {@code List} y ordenarla
 * @param sortedDescending el resultado de ordenar en sentido inverso
 * @param hashSetOrderIsSorted si el orden del {@code HashSet} coincide con el orden natural
 */
public record SortResponse(
		List<Integer> hashSetOrder,
		List<Integer> bucketModelOrder,
		List<Integer> treeSetOrder,
		List<Integer> linkedHashSetOrder,
		List<Integer> sortedAscending,
		List<Integer> sortedDescending,
		boolean hashSetOrderIsSorted) {
}
