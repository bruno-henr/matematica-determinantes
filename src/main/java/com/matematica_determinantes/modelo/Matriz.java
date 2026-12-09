package com.matematica_determinantes.modelo;

import java.math.BigDecimal;
import java.util.Objects;

public final class Matriz {

	private final BigDecimal[][] valores;
	private final int ordem;

	public Matriz(BigDecimal[][] valores) {
		Objects.requireNonNull(valores, "valores");
		if (valores.length == 0) {
			throw new IllegalArgumentException("Matriz vazia");
		}
		int ordem = valores.length;
		for (BigDecimal[] linha : valores) {
			if (linha == null || linha.length != ordem) {
				throw new IllegalArgumentException("Matriz deve ser quadrada");
			}
		}
		this.ordem = ordem;
		this.valores = copiar(valores);
	}

	public int getOrdem() {
		return ordem;
	}

	public BigDecimal get(int linha, int coluna) {
		return valores[linha][coluna];
	}

	public BigDecimal[][] getValores() {
		return copiar(valores);
	}

	/**
	 * Menor da matriz obtido removendo a linha {@code linhaRemovida} e a coluna
	 * {@code colunaRemovida}.
	 */
	public Matriz menor(int linhaRemovida, int colunaRemovida) {
		if (ordem <= 1) {
			throw new IllegalArgumentException("Não há menor para matriz de ordem " + ordem);
		}
		if (linhaRemovida < 0 || linhaRemovida >= ordem || colunaRemovida < 0 || colunaRemovida >= ordem) {
			throw new IllegalArgumentException("Índice fora dos limites da matriz");
		}
		int novaOrdem = ordem - 1;
		BigDecimal[][] menor = new BigDecimal[novaOrdem][novaOrdem];
		int iMenor = 0;
		for (int i = 0; i < ordem; i++) {
			if (i == linhaRemovida) {
				continue;
			}
			int jMenor = 0;
			for (int j = 0; j < ordem; j++) {
				if (j == colunaRemovida) {
					continue;
				}
				menor[iMenor][jMenor] = valores[i][j];
				jMenor++;
			}
			iMenor++;
		}
		return new Matriz(menor);
	}

	private static BigDecimal[][] copiar(BigDecimal[][] origem) {
		BigDecimal[][] copia = new BigDecimal[origem.length][];
		for (int i = 0; i < origem.length; i++) {
			copia[i] = origem[i].clone();
		}
		return copia;
	}

}