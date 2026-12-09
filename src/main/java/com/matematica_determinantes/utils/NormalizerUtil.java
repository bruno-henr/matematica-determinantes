package com.matematica_determinantes.utils;

import org.springframework.core.io.ClassPathResource;

import static com.matematica_determinantes.utils.ExceptionUtil.falhaEntrada;

public class NormalizerUtil {

    public static String normalizarCaminho(String caminhoRelativoResources) {
        if (caminhoRelativoResources == null || caminhoRelativoResources.isBlank()) {
            throw new IllegalArgumentException("Caminho do arquivo não informado");
        }
        return caminhoRelativoResources.replace('\\', '/').replaceAll("^/+", "");
    }

    public static ClassPathResource normalizarResource(String caminho) {
        ClassPathResource resource = new ClassPathResource(caminho);
        if (!resource.exists()) {
            falhaEntrada(caminho, null, "Arquivo não encontrado em classpath (src/main/resources): " + caminho);
        }
        return resource;
    }
}
