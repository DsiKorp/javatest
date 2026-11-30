package com.dsikorp.epam.javatest.q05.sortinghashset.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import com.dsikorp.epam.javatest.q05.sortinghashset.dto.SortResponse;
import com.dsikorp.epam.javatest.q05.sortinghashset.exception.InvalidValuesException;

/**
 * Tests del servicio de ordenación: comprueban los seis órdenes que devuelve y las reglas de
 * dominio.
 */
class HashSetSortingServiceTest {

	private final HashSetSortingService sortingService = new HashSetSortingService();

	@Test
	@DisplayName("devuelve el mismo conjunto en los seis órdenes posibles")
	void returnsEveryOrder() {
		SortResponse response = sortingService.sort(List.of(5, 100, 3, 17, 33, 1));

		assertThat(response.hashSetOrder()).containsExactly(17, 33, 1, 3, 100, 5);
		assertThat(response.bucketModelOrder()).containsExactly(17, 33, 1, 3, 100, 5);
		assertThat(response.treeSetOrder()).containsExactly(1, 3, 5, 17, 33, 100);
		assertThat(response.linkedHashSetOrder()).containsExactly(5, 100, 3, 17, 33, 1);
		assertThat(response.sortedAscending()).containsExactly(1, 3, 5, 17, 33, 100);
		assertThat(response.sortedDescending()).containsExactly(100, 33, 17, 5, 3, 1);
		assertThat(response.hashSetOrderIsSorted()).isFalse();
	}

	@Test
	@DisplayName("con los enteros pequeños el HashSet parece ordenado: es la casualidad del cubo")
	void theHashSetOnlyLooksSortedWithSmallIntegers() {
		SortResponse response = sortingService.sort(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15));

		assertThat(response.hashSetOrder()).containsExactly(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15);
		assertThat(response.hashSetOrderIsSorted()).isTrue();
		assertThat(response.bucketModelOrder()).isEqualTo(response.hashSetOrder());
	}

	@Test
	@DisplayName("los duplicados no se repiten y el orden de inserción los conserva")
	void removesDuplicates() {
		SortResponse response = sortingService.sort(List.of(5, 5, 100, 3));

		assertThat(response.linkedHashSetOrder()).containsExactly(5, 100, 3);
		assertThat(response.treeSetOrder()).containsExactly(3, 5, 100);
	}

	@Test
	@DisplayName("una lista vacía es un error de dominio")
	void rejectsAnEmptyList() {
		assertThatThrownBy(() -> sortingService.sort(List.of()))
			.isInstanceOf(InvalidValuesException.class)
			.hasMessageContaining("empty");
	}

	@Test
	@DisplayName("un null dentro de la lista es un error de dominio")
	void rejectsNullValues() {
		assertThatThrownBy(() -> sortingService.sort(Arrays.asList(5, null)))
			.isInstanceOf(InvalidValuesException.class)
			.hasMessageContaining("null");
	}
}
