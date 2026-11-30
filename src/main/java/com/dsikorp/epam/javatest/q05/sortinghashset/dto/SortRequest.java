package com.dsikorp.epam.javatest.q05.sortinghashset.dto;

import java.util.List;

/**
 * Petición de ordenación: los enteros que se insertan en el {@code HashSet}.
 *
 * <p><strong>Ejemplo:</strong></p>
 * <pre>{@code
 * POST /api/q5/sort
 * {"values":[5,100,3,17,33,1]}
 * }</pre>
 *
 * @param values los enteros a insertar en el conjunto
 */
public record SortRequest(List<Integer> values) {
}
