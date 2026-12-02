package com.dsikorp.epam.javatest.q05.sortinghashset.web;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dsikorp.epam.javatest.q05.sortinghashset.dto.SortRequest;
import com.dsikorp.epam.javatest.q05.sortinghashset.dto.SortResponse;
import com.dsikorp.epam.javatest.q05.sortinghashset.service.HashSetSortingService;

/**
 * Endpoint de la pregunta 5: inserta unos enteros en un {@code HashSet} y devuelve el mismo
 * conjunto visto desde las seis perspectiva con las que se puede ordenar.
 *
 * <p><strong>Ejemplo de uso con {@code curl}:</strong></p>
 * <pre>{@code
 * curl -s -X POST http://localhost:8080/api/q5/sort \
 *   -H 'Content-Type: application/json' \
 *   -d '{"values":[5,100,3,17,33,1]}' | jq
 *
 * # -> hashSetOrder      [17, 33, 1, 3, 100, 5]   (lo decide el hash)
 * # -> bucketModelOrder  [17, 33, 1, 3, 100, 5]   (el modelo lo predice)
 * # -> treeSetOrder      [1, 3, 5, 17, 33, 100]
 * # -> linkedHashSetOrder [5, 100, 3, 17, 33, 1]
 * # -> sortedAscending   [1, 3, 5, 17, 33, 100]
 * # -> sortedDescending  [100, 33, 17, 5, 3, 1]
 * # -> hashSetOrderIsSorted false
 * }</pre>
 */
@RestController
@RequestMapping("/q5/sort")
@Slf4j
public class HashSetSortingController {

	private final HashSetSortingService sortingService;

	/**
	 * Crea el controlador.
	 *
	 * @param sortingService el servicio de ordenación
	 */
	public HashSetSortingController(HashSetSortingService sortingService) {
		this.sortingService = sortingService;
	}

	/**
	 * Inserta los valores en un {@code HashSet} y devuelve todos los órdenes posibles.
	 *
	 * @param request los enteros a insertar
	 * @return los seis órdenes y la comparación entre el HashSet y el orden natural
	 */
	@PostMapping
	public ResponseEntity<SortResponse> sort(@RequestBody SortRequest request) {
		log.info("sort req: {}", request);
		return ResponseEntity.ok(sortingService.sort(request.values()));
	}
}
