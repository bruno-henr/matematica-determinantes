package com.matematica_determinantes.batch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

@SpringBootTest
@SpringBatchTest
@ExtendWith(OutputCaptureExtension.class)
class DeterminanteJobTest {

	private static final String ARQUIVO_MATRIZ3 = "exemplos/matriz3.txt";

	private static final String SAIDA_US1 = "saidas/resultado-us1.txt";

	private static final String ARQUIVO_MATRIZ4 = "exemplos/matriz4.txt";

	private static final String ARQUIVO_MATRIZ5 = "exemplos/matriz5.txt";

	private static final String SAIDA_US2_MATRIZ4 = "saidas/resultado-us2-matriz4.txt";

	private static final String SAIDA_US2_MATRIZ5 = "saidas/resultado-us2-matriz5.txt";

	private static final String ARQUIVO_ORDEM_INVALIDA = "exemplos/matriz-ordem-invalida.txt";

	private static final String SAIDA_US3_INVALIDA = "saidas/resultado-us3-ordem-invalida.txt";

	@Autowired
	private JobLauncherTestUtils jobLauncherTestUtils;

//	@BeforeEach
//	void limparArquivoSaida() throws Exception {
//		Files.deleteIfExists(caminhoEmResources(SAIDA_US1));
//	}

	@Test
	void deveProcessarMatriz3ComSarrus() throws Exception {
		JobParameters parametros = new JobParametersBuilder()
			.addString("arquivo", ARQUIVO_MATRIZ3)
			.addString("saida", SAIDA_US1)
			.addLong("run.id", System.currentTimeMillis())
			.toJobParameters();

		JobExecution execucao = jobLauncherTestUtils.launchJob(parametros);

		assertEquals(BatchStatus.COMPLETED, execucao.getStatus());

		Path arquivoSaida = caminhoEmResources(SAIDA_US1);
		assertThat(Files.exists(arquivoSaida)).isTrue();
		List<String> linhas = Files.readAllLines(arquivoSaida);
		assertThat(linhas).containsExactly("ordem=3", "metodo=REGRA_DE_SARRUS", "determinante=2");
	}

	@Test
	void deveProcessarMatriz4ComLaplace() throws Exception {
		Files.deleteIfExists(caminhoEmResources(SAIDA_US2_MATRIZ4));
		JobParameters parametros = new JobParametersBuilder()
			.addString("arquivo", ARQUIVO_MATRIZ4)
			.addString("saida", SAIDA_US2_MATRIZ4)
			.addLong("run.id", System.currentTimeMillis())
			.toJobParameters();

		JobExecution execucao = jobLauncherTestUtils.launchJob(parametros);

		assertEquals(BatchStatus.COMPLETED, execucao.getStatus());

		Path arquivoSaida = caminhoEmResources(SAIDA_US2_MATRIZ4);
		assertThat(Files.exists(arquivoSaida)).isTrue();
		List<String> linhas = Files.readAllLines(arquivoSaida);
		assertThat(linhas).containsExactly("ordem=4", "metodo=TEOREMA_DE_LAPLACE", "determinante=36");
	}

	@Test
	void deveProcessarMatriz5ComLaplace() throws Exception {
		Files.deleteIfExists(caminhoEmResources(SAIDA_US2_MATRIZ5));
		JobParameters parametros = new JobParametersBuilder()
			.addString("arquivo", ARQUIVO_MATRIZ5)
			.addString("saida", SAIDA_US2_MATRIZ5)
			.addLong("run.id", System.currentTimeMillis())
			.toJobParameters();

		JobExecution execucao = jobLauncherTestUtils.launchJob(parametros);

		assertEquals(BatchStatus.COMPLETED, execucao.getStatus());

		Path arquivoSaida = caminhoEmResources(SAIDA_US2_MATRIZ5);
		assertThat(Files.exists(arquivoSaida)).isTrue();
		List<String> linhas = Files.readAllLines(arquivoSaida);
		assertThat(linhas).containsExactly("ordem=5", "metodo=TEOREMA_DE_LAPLACE", "determinante=120");
	}

	@Test
	void deveFalharComOrdemInvalidaSemGravarSaida(CapturedOutput logCapturado) throws Exception {
		Files.deleteIfExists(caminhoEmResources(SAIDA_US3_INVALIDA));
		JobParameters parametros = new JobParametersBuilder()
			.addString("arquivo", ARQUIVO_ORDEM_INVALIDA)
			.addString("saida", SAIDA_US3_INVALIDA)
			.addLong("run.id", System.currentTimeMillis())
			.toJobParameters();

		JobExecution execucao = jobLauncherTestUtils.launchJob(parametros);

		assertEquals(BatchStatus.FAILED, execucao.getStatus());
		String logCompleto = logCapturado.getOut() + logCapturado.getErr();
		assertThat(logCompleto).contains("ERROR")
			.contains("exemplos/matriz-ordem-invalida.txt")
			.contains("Ordens aceitas: 3 a 5");
		assertThat(Files.exists(caminhoEmResources(SAIDA_US3_INVALIDA))).isFalse();
	}

	private static Path caminhoEmResources(String relativo) {
		return Path.of("src", "main", "resources").resolve(relativo.replace('\\', '/'));
	}

}