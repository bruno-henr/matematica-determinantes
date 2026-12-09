package com.matematica_determinantes.leitor;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public final class ParserValor {

	public static final int ORDEM_MINIMA = 3;

	public static final int ORDEM_MAXIMA = 5;

	private static final MathContext CONTEXTO_FRACAO = new MathContext(34, RoundingMode.HALF_UP);

	private ParserValor() {
	}

	public static BigDecimal parse(String token, int coluna) {
		if (token == null || token.isBlank()) {
			throw new IllegalArgumentException("Token vazio na coluna " + coluna);
		}
		int primeiraBarra = token.indexOf('/');
		if (primeiraBarra >= 0) {
			if (token.indexOf('/', primeiraBarra + 1) >= 0) {
				throw new IllegalArgumentException(
						"Formato de fração inválido no token '" + token + "' (coluna " + coluna + ")");
			}
			String numeradorTexto = token.substring(0, primeiraBarra);
			String denominadorTexto = token.substring(primeiraBarra + 1);
			try {
				BigDecimal numerador = new BigDecimal(numeradorTexto);
				BigDecimal denominador = new BigDecimal(denominadorTexto);
				if (denominador.signum() == 0) {
					throw new IllegalArgumentException(
							"Denominador zero na fração '" + token + "' (coluna " + coluna + ")");
				}
				return numerador.divide(denominador, CONTEXTO_FRACAO);
			}
			catch (NumberFormatException e) {
				throw new IllegalArgumentException(
						"Fração inválida '" + token + "' na coluna " + coluna + ": " + e.getMessage());
			}
		}
		try {
			return new BigDecimal(token);
		}
		catch (NumberFormatException e) {
			throw new IllegalArgumentException(
					"Token inválido '" + token + "' na coluna " + coluna + ": " + e.getMessage());
		}
	}

}
