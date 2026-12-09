package com.matematica_determinantes.batch;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import com.matematica_determinantes.calculo.CalculadoraDeterminante;
import com.matematica_determinantes.calculo.CalculadoraDeterminante.ResultadoDeterminante;
import com.matematica_determinantes.leitor.LeitorMatriz;
import com.matematica_determinantes.modelo.Matriz;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.stereotype.Component;

@Component
public class CalcularDeterminanteTasklet implements Tasklet {

	private static final Logger log = LoggerFactory.getLogger(CalcularDeterminanteTasklet.class);

	private final LeitorMatriz leitorMatriz;

	private final CalculadoraDeterminante calculadoraDeterminante;

	public CalcularDeterminanteTasklet(LeitorMatriz leitorMatriz, CalculadoraDeterminante calculadoraDeterminante) {
		this.leitorMatriz = leitorMatriz;
		this.calculadoraDeterminante = calculadoraDeterminante;
	}

	@Override
	public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
		JobParameters parametros = chunkContext.getStepContext()
			.getStepExecution()
			.getJobParameters();
		String arquivo = parametros.getString("arquivo");
		String saida = parametros.getString("saida");
		validarParametroObrigatorio("arquivo", arquivo);
		validarParametroObrigatorio("saida", saida);

		try {
			Matriz matriz = leitorMatriz.ler(arquivo);
			ResultadoDeterminante resultado = calculadoraDeterminante.calcular(matriz);
			gravarSaida(saida, matriz.getOrdem(), resultado);
		}
		catch (IllegalArgumentException ex) {
			log.error("Falha de validação no batch [arquivo={}, saida={}]: {}", arquivo, saida, ex.getMessage());
			throw ex;
		}
		return RepeatStatus.FINISHED;
	}

	private void validarParametroObrigatorio(String nome, String valor) {
		if (valor == null || valor.isBlank()) {
			String mensagem = "Parâmetro de job obrigatório ausente: " + nome;
			log.error(mensagem);
			throw new IllegalArgumentException(mensagem);
		}
	}

	private void gravarSaida(String caminhoRelativoSaida, int ordem, ResultadoDeterminante resultado) throws Exception {
		Path arquivoSaida = caminhoEmResources(caminhoRelativoSaida);
		Path diretorio = arquivoSaida.getParent();
		if (diretorio != null) {
			Files.createDirectories(diretorio);
		}
		String valorDeterminante = resultado.determinante().stripTrailingZeros().toPlainString();
		String conteudo = "ordem=" + ordem + System.lineSeparator()
				+ "metodo=" + resultado.metodo() + System.lineSeparator()
				+ "determinante=" + valorDeterminante + System.lineSeparator();
		Files.writeString(arquivoSaida, conteudo, StandardCharsets.UTF_8, StandardOpenOption.CREATE,
				StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
	}

	static Path caminhoEmResources(String relativo) {
		String normalizado = relativo.replace('\\', '/').replaceAll("^/+", "");
		return Path.of("src", "main", "resources").resolve(normalizado);
	}

}