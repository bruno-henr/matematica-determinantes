package com.matematica_determinantes.calculo;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import com.matematica_determinantes.modelo.Matriz;

@Component
public class CalculadoraDeterminante {

	private final RegraSarrus regraSarrus;

	private final TeoremaLaplace teoremaLaplace;

	public CalculadoraDeterminante(RegraSarrus regraSarrus, TeoremaLaplace teoremaLaplace) {
		this.regraSarrus = regraSarrus;
		this.teoremaLaplace = teoremaLaplace;
	}

	public ResultadoDeterminante calcular(Matriz matriz) {
		return switch (matriz.getOrdem()) {
			case 3 -> new ResultadoDeterminante("REGRA_DE_SARRUS", regraSarrus.calcular(matriz));
			case 4, 5 -> new ResultadoDeterminante("TEOREMA_DE_LAPLACE", teoremaLaplace.calcular(matriz));
			default -> throw new IllegalArgumentException("Ordem não suportada: " + matriz.getOrdem());
		};
	}

	public record ResultadoDeterminante(String metodo, BigDecimal determinante) {
	}

}