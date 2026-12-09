package com.matematica_determinantes.calculo;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import com.matematica_determinantes.modelo.Matriz;

@Component
public class TeoremaLaplace {

	private final RegraSarrus regraSarrus;

	public TeoremaLaplace(RegraSarrus regraSarrus) {
		this.regraSarrus = regraSarrus;
	}

	public BigDecimal calcular(Matriz matriz) {
		int ordem = matriz.getOrdem();
		if (ordem < 2) {
			throw new IllegalArgumentException("Teorema de Laplace requer matriz de ordem no mínimo 2");
		}
		if (ordem == 2) {
			return matriz.get(0, 0).multiply(matriz.get(1, 1)).subtract(matriz.get(0, 1).multiply(matriz.get(1, 0)));
		}

		BigDecimal determinante = BigDecimal.ZERO;
		for (int coluna = 0; coluna < ordem; coluna++) {
			BigDecimal elemento = matriz.get(0, coluna);
			if (elemento.signum() == 0) {
				continue;
			}
			BigDecimal sinal = sinalColuna(coluna);
			BigDecimal detMenor = determinanteMenor(matriz.menor(0, coluna));
			determinante = determinante.add(sinal.multiply(elemento).multiply(detMenor));
		}
		return determinante;
	}

	private BigDecimal determinanteMenor(Matriz menor) {
		if (menor.getOrdem() == 3) {
			return regraSarrus.calcular(menor);
		}
		return calcular(menor);
	}

	private static BigDecimal sinalColuna(int indiceColunaZeroBased) {
		// (-1)î+j
		return indiceColunaZeroBased % 2 == 0 ? BigDecimal.ONE : BigDecimal.ONE.negate();
	}

}