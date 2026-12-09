package com.matematica_determinantes.utils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ExceptionUtil {

    public static void falhaEntrada(String caminho, Integer linha, String motivo) {
        String detalheLinha = linha == null ? "n/a" : String.valueOf(linha);
        String mensagem = String.format("Entrada inválida [arquivo=%s, linha=%s]: %s", caminho, detalheLinha, motivo);
        log.error(mensagem);
        throw new IllegalArgumentException(mensagem);
    }
}
