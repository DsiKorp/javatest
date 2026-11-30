package com.dsikorp.epam.javatest.q05.sortinghashset.web;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.dsikorp.epam.javatest.common.dto.ErrorResponse;
import com.dsikorp.epam.javatest.q05.sortinghashset.exception.InvalidValuesException;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Manejo de errores del módulo de la pregunta 5.
 *
 * <p>El advice cubre el módulo entero (y no sólo el subpaquete {@code web}) para que también
 * capture las excepciones del servicio.</p>
 */
@RestControllerAdvice(basePackages = "com.dsikorp.epam.javatest.q05.sortinghashset")
public class HashSetExceptionHandler {

	/**
	 * Crea el manejador de errores.
	 */
	public HashSetExceptionHandler() {
	}

	/**
	 * Traduce el error de dominio a una respuesta 400.
	 *
	 * @param error el error de dominio
	 * @param request la petición que lo provocó
	 * @return la respuesta de error
	 */
	@ExceptionHandler(InvalidValuesException.class)
	public ResponseEntity<ErrorResponse> handleInvalidValues(InvalidValuesException error,
			HttpServletRequest request) {
		ErrorResponse body = new ErrorResponse(Instant.now(), HttpStatus.BAD_REQUEST.value(),
				HttpStatus.BAD_REQUEST.getReasonPhrase(), error.getMessage(), request.getRequestURI(), List.of());
		return ResponseEntity.badRequest().body(body);
	}
}
