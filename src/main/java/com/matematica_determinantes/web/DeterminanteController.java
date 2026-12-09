package com.matematica_determinantes.web;

import java.math.BigDecimal;
import java.util.List;

import com.matematica_determinantes.calculo.CalculadoraDeterminante;
import com.matematica_determinantes.calculo.CalculadoraDeterminante.ResultadoDeterminante;
import com.matematica_determinantes.leitor.ParserValor;
import com.matematica_determinantes.modelo.Matriz;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DeterminanteController {

	private final CalculadoraDeterminante calculadoraDeterminante;

	public DeterminanteController(CalculadoraDeterminante calculadoraDeterminante) {
		this.calculadoraDeterminante = calculadoraDeterminante;
	}

	@PostMapping("/api/determinantes")
	public ResultadoResponse calcular(@RequestBody RequisicaoMatriz requisicao) {
		List<List<String>> valores = requisicao == null ? null : requisicao.valores();
		if (valores == null || valores.isEmpty()) {
			throw new IllegalArgumentException("Matriz vazia");
		}
		int ordem = valores.size();
		if (ordem < ParserValor.ORDEM_MINIMA || ordem > ParserValor.ORDEM_MAXIMA) {
			throw new IllegalArgumentException("Ordem inválida: " + ordem + ". Ordens aceitas: "
					+ ParserValor.ORDEM_MINIMA + " a " + ParserValor.ORDEM_MAXIMA);
		}
		BigDecimal[][] matriz = new BigDecimal[ordem][ordem];
		for (int i = 0; i < ordem; i++) {
			List<String> linha = valores.get(i);
			if (linha == null || linha.size() != ordem) {
				int colunas = linha == null ? 0 : linha.size();
				throw new IllegalArgumentException("Matriz não quadrada: linha " + (i + 1) + " tem " + colunas
						+ " colunas, esperado " + ordem);
			}
			for (int j = 0; j < ordem; j++) {
				try {
					matriz[i][j] = ParserValor.parse(linha.get(j), j + 1);
				}
				catch (IllegalArgumentException ex) {
					throw new IllegalArgumentException("Linha " + (i + 1) + ": " + ex.getMessage(), ex);
				}
			}
		}
		ResultadoDeterminante resultado = calculadoraDeterminante.calcular(new Matriz(matriz));
		String determinante = resultado.determinante().stripTrailingZeros().toPlainString();
		return new ResultadoResponse(ordem, resultado.metodo(), determinante);
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ErroResponse> entradaInvalida(IllegalArgumentException ex) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErroResponse(ex.getMessage()));
	}

	public record RequisicaoMatriz(List<List<String>> valores) {
	}

	public record ResultadoResponse(int ordem, String metodo, String determinante) {
	}

	public record ErroResponse(String mensagem) {
	}

}
