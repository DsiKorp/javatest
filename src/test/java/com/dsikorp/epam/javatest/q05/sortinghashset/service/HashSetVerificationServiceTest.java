package com.dsikorp.epam.javatest.q05.sortinghashset.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.dsikorp.epam.javatest.common.verification.VerificationReport;

/**
 * Tests de la autoverificación: comprueban que la batería de checks de la pregunta 5 se sostiene
 * sobre el JDK que la está ejecutando.
 */
@SpringBootTest
class HashSetVerificationServiceTest {

	@Autowired
	private HashSetVerificationService verificationService;

	@Test
	@DisplayName("todas las comprobaciones se superan")
	void allChecksPass() {
		VerificationReport report = verificationService.run();

		assertThat(report.failed()).as("comprobaciones fallidas: %s", failing(report)).isZero();
		assertThat(report.passed()).isEqualTo(report.total());
		assertThat(report.total()).isGreaterThan(0);
	}

	@Test
	@DisplayName("el informe viene en dos grupos: el HashSet y las soluciones")
	void theReportHasTwoGroups() {
		VerificationReport report = verificationService.run();

		assertThat(report.checks()).extracting(check -> check.implementation())
			.contains("HashSet", "TreeSet | LinkedHashSet | List");
	}

	private static String failing(VerificationReport report) {
		return report.checks().stream()
			.filter(check -> !check.passed())
			.map(check -> check.name() + ": " + check.message())
			.toList()
			.toString();
	}
}
