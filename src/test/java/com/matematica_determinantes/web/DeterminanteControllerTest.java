package com.matematica_determinantes.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class DeterminanteControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void calculaMatriz3ComSarrus() throws Exception {
		String corpo = """
				{"valores":[["1","2","3"],["0","4","5"],["1","0","1"]]}
				""";

		mockMvc.perform(post("/api/determinantes").contentType(MediaType.APPLICATION_JSON).content(corpo))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.ordem").value(3))
			.andExpect(jsonPath("$.metodo").value("REGRA_DE_SARRUS"))
			.andExpect(jsonPath("$.determinante").value("2"));
	}

	@Test
	void rejeitaOrdemInvalida() throws Exception {
		String corpo = """
				{"valores":[["1","2"],["3","4"]]}
				""";

		mockMvc.perform(post("/api/determinantes").contentType(MediaType.APPLICATION_JSON).content(corpo))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.mensagem").value("Ordem inválida: 2. Ordens aceitas: 3 a 5"));
	}

}
