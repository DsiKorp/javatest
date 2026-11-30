package com.dsikorp.epam.javatest.q05.sortinghashset.collections;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Tests del modelo de cubos: comprueban que predice el mismo orden de iteración que el JDK.
 */
class HashBucketsTest {

	@Test
	@DisplayName("el hash disperso mezcla los bits altos con los bajos")
	void spreadsTheHash() {
		assertThat(HashBuckets.spread(0)).isZero();
		assertThat(HashBuckets.spread(100)).isEqualTo(100);
		assertThat(HashBuckets.spread(0xFFFF0000)).isEqualTo(0xFFFFFFFF);
	}

	@Test
	@DisplayName("el cubo de un valor sale de su hash y de la capacidad de la tabla")
	void bucketIndexDependsOnHashAndCapacity() {
		HashBuckets buckets = new HashBuckets();

		assertThat(buckets.capacity()).isEqualTo(16);
		assertThat(buckets.bucketIndexOf(5)).isEqualTo(5);
		assertThat(buckets.bucketIndexOf(16)).isZero();
		assertThat(buckets.bucketIndexOf(17)).isEqualTo(1);
	}

	@Test
	@DisplayName("no es una colección: no implementa Set")
	void isNotACollection() {
		assertThat(new HashBuckets()).isNotInstanceOf(Set.class);
	}

	@Test
	@DisplayName("el orden de iteración predice el del HashSet del JDK")
	void predictsTheJdkIterationOrder() {
		HashBuckets buckets = new HashBuckets();
		for (Integer value : List.of(3, 17, 100, 5, 9, 33, 1)) {
			buckets.add(value);
		}

		assertThat(buckets.iterationOrder()).containsExactly(17, 33, 1, 3, 100, 5, 9);
		assertThat(buckets.buckets()).containsExactly(List.of(17, 33, 1), List.of(3), List.of(100),
				List.of(5), List.of(9));
	}

	@Test
	@DisplayName("los duplicados no se repiten, como en un Set")
	void ignoresDuplicates() {
		HashBuckets buckets = new HashBuckets();
		buckets.add(5);
		buckets.add(5);

		assertThat(buckets.size()).isEqualTo(1);
		assertThat(buckets.iterationOrder()).containsExactly(5);
	}

	@Test
	@DisplayName("la tabla dobla su tamaño al superar el factor de carga")
	void growsWhenTheLoadFactorIsExceeded() {
		HashBuckets buckets = new HashBuckets();
		assertThat(buckets.threshold()).isEqualTo(12);

		for (int value = 1; value <= 12; value++) {
			buckets.add(value);
		}
		assertThat(buckets.capacity()).isEqualTo(16);

		buckets.add(13);
		assertThat(buckets.capacity()).isEqualTo(32);
		assertThat(buckets.threshold()).isEqualTo(24);
	}

	@Test
	@DisplayName("al crecer la tabla, los elementos de un cubo conservan su orden relativo")
	void keepsTheRelativeOrderInsideABucketAfterResizing() {
		HashBuckets buckets = new HashBuckets();
		buckets.add(33);
		buckets.add(1);
		assertThat(buckets.iterationOrder()).containsExactly(33, 1);

		for (int value = 100; value <= 110; value++) {
			buckets.add(value);
		}

		assertThat(buckets.capacity()).isEqualTo(32);
		assertThat(buckets.iterationOrder().indexOf(33)).isLessThan(buckets.iterationOrder().indexOf(1));
	}

	@Test
	@DisplayName("el modelo acierta con 200 conjuntos pseudoaleatorios")
	void predictsTheJdkOrderForManyRandomSets() {
		Random random = new Random(20261129L);

		for (int round = 0; round < 200; round++) {
			int size = random.nextInt(31);
			List<Integer> values = new ArrayList<>();
			for (int i = 0; i < size; i++) {
				values.add(random.nextInt(1000));
			}

			HashSet<Integer> hashSet = new HashSet<>();
			HashBuckets buckets = new HashBuckets();
			for (Integer value : values) {
				hashSet.add(value);
				buckets.add(value);
			}

			assertThat(buckets.iterationOrder())
				.as("el modelo debe predecir el orden del JDK con los valores %s", values)
				.isEqualTo(new ArrayList<>(hashSet));
		}
	}
}
