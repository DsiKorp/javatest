package com.dsikorp.epam.javatest.q05.sortinghashset.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dsikorp.epam.javatest.common.verification.VerificationReport;
import com.dsikorp.epam.javatest.q05.sortinghashset.service.HashSetVerificationService;

/**
 * Endpoint de autoverificación de la pregunta 5: ejecuta la batería de comprobaciones y devuelve
 * el informe.
 *
 * <p><strong>Ejemplo de uso con {@code curl}:</strong></p>
 * <pre>{@code
 * # Resumen del informe
 * curl -s -X POST http://localhost:8080/api/q5/verify \
 * | jq '{total, passed, failed, durationMs}'
 *
 * # Sólo las comprobaciones fallidas
 * curl -s -X POST http://localhost:8080/api/q5/verify \
 * | jq '.checks[] | select(.passed == false)'
 * }</pre>
 */
@RestController
@RequestMapping("/q5/verify")
public class HashSetVerificationController {

	private final HashSetVerificationService verificationService;

	/**
	 * Crea el controlador.
	 *
	 * @param verificationService el servicio de autoverificación
	 */
	public HashSetVerificationController(HashSetVerificationService verificationService) {
		this.verificationService = verificationService;
	}

	/**
	 * Ejecuta las comprobaciones y devuelve el informe.
	 *
	 * @return el informe de la pregunta 5
	 */
	@GetMapping
	public ResponseEntity<VerificationReport> verify() {
		return ResponseEntity.ok(verificationService.run());
	}

	/**
	 * Igual que {@link #verify()}, pero como POST.
	 *
	 * @return el informe de la pregunta 5
	 */
	@PostMapping
	public ResponseEntity<VerificationReport> run() {
		return ResponseEntity.ok(verificationService.run());
	}
}
