package com.dsikorp.epam.javatest.q05.sortinghashset.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.dsikorp.epam.javatest.common.verification.CheckResult;
import com.dsikorp.epam.javatest.common.verification.VerificationReport;
import com.dsikorp.epam.javatest.common.verification.VerificationRunner;
import com.dsikorp.epam.javatest.q05.sortinghashset.verification.HashSetChecks;

/**
 * Servicio de autoverificación de la pregunta 5: ejecuta la batería de comprobaciones y devuelve
 * el informe.
 *
 * <p>El informe nunca "falla": recoge el resultado de cada comprobación para que quien evalúa vea
 * exactamente qué pasa.</p>
 */
@Service
public class HashSetVerificationService {

	/**
	 * Crea el servicio de autoverificación.
	 */
	public HashSetVerificationService() {
	}

	/**
	 * Ejecuta las comprobaciones y devuelve el informe.
	 *
	 * @return el informe de la pregunta 5
	 */
	public VerificationReport run() {
		long startedAt = System.nanoTime();

		List<CheckResult> results = new ArrayList<>();
		results.addAll(VerificationRunner.run(HashSetChecks.HASH_SET, HashSetChecks.unorderedChecks()));
		results.addAll(VerificationRunner.run(HashSetChecks.SORTING_SOLUTIONS, HashSetChecks.sortingSolutionsChecks()));

		long durationMs = (System.nanoTime() - startedAt) / 1_000_000;
		return VerificationRunner.toReport(results, durationMs);
	}
}
