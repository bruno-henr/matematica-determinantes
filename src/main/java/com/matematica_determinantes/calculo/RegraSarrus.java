package com.matematica_determinantes.calculo;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import com.matematica_determinantes.modelo.Matriz;

@Component
public class RegraSarrus {

	public BigDecimal calcular(Matriz matriz) {
		if (matriz.getOrdem() != 3) {
			throw new IllegalArgumentException("Regra de Sarrus aplica-se somente a matrizes 3×3");
		}

		BigDecimal a = matriz.get(0, 0);
		BigDecimal b = matriz.get(0, 1);
		BigDecimal c = matriz.get(0, 2);
		BigDecimal d = matriz.get(1, 0);
		BigDecimal e = matriz.get(1, 1);
		BigDecimal f = matriz.get(1, 2);
		BigDecimal g = matriz.get(2, 0);
		BigDecimal h = matriz.get(2, 1);
		BigDecimal i = matriz.get(2, 2);

		BigDecimal positivos = a.multiply(e).multiply(i)
			.add(b.multiply(f).multiply(g))
			.add(c.multiply(d).multiply(h));
		BigDecimal negativos = c.multiply(e).multiply(g)
			.add(b.multiply(d).multiply(i))
			.add(a.multiply(f).multiply(h));

		return positivos.subtract(negativos);
	}

}