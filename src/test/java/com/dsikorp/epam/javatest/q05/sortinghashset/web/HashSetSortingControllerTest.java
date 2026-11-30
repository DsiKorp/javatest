package com.dsikorp.epam.javatest.q05.sortinghashset.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.dsikorp.epam.javatest.q05.sortinghashset.service.HashSetSortingService;

/**
 * Tests del slice web: comprueban el contrato HTTP de la pregunta 5 (rutas, códigos de estado y
 * forma del JSON) sin tocar la lógica de ordenación, que ya tiene sus propios tests.
 *
 * <p><strong>Sobre las rutas.</strong> Aquí no aparece el prefijo {@code /api}: MockMvc manda la
 * petición directamente al dispatcher, que ya ha recibido la petición sin el context-path. El
 * mapeo del controlador es {@code /q5/sort}, y a ese responde el dispatcher.</p>
 */
@WebMvcTest(HashSetSortingController.class)
@Import(HashSetSortingService.class)
class HashSetSortingControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	@DisplayName("devuelve los seis órdenes y dice si el HashSet está ordenado")
	void returnsEveryOrder() throws Exception {
		mockMvc.perform(post("/q5/sort").contentType(MediaType.APPLICATION_JSON)
			.content("{\"values\":[5,100,3,17,33,1]}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.hashSetOrder[0]").value(17))
			.andExpect(jsonPath("$.hashSetOrder.length()").value(6))
			.andExpect(jsonPath("$.bucketModelOrder.length()").value(6))
			.andExpect(jsonPath("$.treeSetOrder[0]").value(1))
			.andExpect(jsonPath("$.linkedHashSetOrder[0]").value(5))
			.andExpect(jsonPath("$.sortedAscending[0]").value(1))
			.andExpect(jsonPath("$.sortedDescending[0]").value(100))
			.andExpect(jsonPath("$.hashSetOrderIsSorted").value(false));
	}

	@Test
	@DisplayName("una lista vacía se responde con 400 y el error común de la API")
	void rejectsAnEmptyList() throws Exception {
		mockMvc.perform(post("/q5/sort").contentType(MediaType.APPLICATION_JSON)
			.content("{\"values\":[]}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.status").value(400))
			.andExpect(jsonPath("$.error").value("Bad Request"))
			.andExpect(jsonPath("$.path").value("/q5/sort"))
			.andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("empty")));
	}

	@Test
	@DisplayName("un null en la lista se responde con 400")
	void rejectsNullValues() throws Exception {
		mockMvc.perform(post("/q5/sort").contentType(MediaType.APPLICATION_JSON)
			.content("{\"values\":[1,null]}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("null")));
	}
}
