package com.matematica_determinantes.leitor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import com.matematica_determinantes.modelo.Matriz;

import static com.matematica_determinantes.utils.ExceptionUtil.falhaEntrada;
import static com.matematica_determinantes.utils.NormalizerUtil.normalizarCaminho;
import static com.matematica_determinantes.utils.NormalizerUtil.normalizarResource;

@Component
public class LeitorMatriz {

	private static final Logger log = LoggerFactory.getLogger(LeitorMatriz.class);

	private static final int ORDEM_MINIMA = ParserValor.ORDEM_MINIMA;

	private static final int ORDEM_MAXIMA = ParserValor.ORDEM_MAXIMA;

	public Matriz ler(String caminhoRelativoResources) {
		var caminho = normalizarCaminho(caminhoRelativoResources);
		var resource = normalizarResource(caminho);

		List<BigDecimal[]> linhas = new ArrayList<>();
		int numeroLinha = 0;
		try (InputStream in = resource.getInputStream();
				BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
			String linhaTexto;
			while ((linhaTexto = reader.readLine()) != null) {
				numeroLinha++;
				if (linhaTexto.isBlank()) {
					continue;
				}
				if (linhaTexto.contains(",")) {
					falhaEntrada(caminho, numeroLinha,
							"Vírgula não é separador permitido; use apenas espaço em branco entre valores");
				}
				String[] tokens = linhaTexto.trim().split("\\s+");
				BigDecimal[] linha = new BigDecimal[tokens.length];
				for (int col = 0; col < tokens.length; col++) {
					try {
						linha[col] = ParserValor.parse(tokens[col], col + 1);
					}
					catch (IllegalArgumentException ex) {
						falhaEntrada(caminho, numeroLinha, ex.getMessage());
						throw ex;
					}
				}
				linhas.add(linha);
			}
		} catch (IOException e) {
			falhaEntrada(caminho, null, "Erro ao ler arquivo: " + e.getMessage());
		}

		if (linhas.isEmpty()) {
			falhaEntrada(caminho, null, "Arquivo vazio ou sem linhas de matriz");
		}

		int ordem = linhas.size();
		for (int i = 0; i < linhas.size(); i++) {
			if (linhas.get(i).length != ordem) {
				falhaEntrada(caminho, i + 1,
						"Matriz não quadrada: linha " + (i + 1) + " tem " + linhas.get(i).length + " colunas, esperado " + ordem);
			}
		}

		if (ordem < ORDEM_MINIMA || ordem > ORDEM_MAXIMA) {
			falhaEntrada(caminho, null,
					"Ordem inválida: " + ordem + ". Ordens aceitas: " + ORDEM_MINIMA + " a " + ORDEM_MAXIMA);
		}

		BigDecimal[][] valores = linhas.toArray(BigDecimal[][]::new);
		return new Matriz(valores);
	}

}