# Matemática — determinantes

Aplicação Spring Boot 4.2 (Java 21) que calcula o determinante de matrizes quadradas de ordem 3, 4 ou 5.

- Ordem 3: Regra de Sarrus.
- Ordens 4 e 5: Teorema de Laplace pela primeira linha. O menor 3×3 fecha com Sarrus.

Cada valor pode ser inteiro, decimal ou fração `a/b`. Os números são separados por espaço.

## Executar

É preciso o JDK 21. Na pasta do projeto:

```powershell
.\mvnw.cmd spring-boot:run
```

Abra [http://localhost:8080](http://localhost:8080). Escolha a ordem, preencha a grade e calcule. A página valida os campos e envia a matriz para `POST /api/determinantes`.

Para rodar os testes:

```powershell
.\mvnw.cmd test
```

## Como funciona

Há dois jeitos de usar o mesmo cálculo (`CalculadoraDeterminante`).

**Página.** O HTML em `src/main/resources/static/index.html` monta a grade conforme a ordem. O `DeterminanteController` converte os textos, monta a matriz e devolve ordem, método e determinante.

**Job.** O Spring Batch não dispara sozinho (`spring.batch.job.enabled=false`). Para processar um arquivo:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.batch.job.enabled=true arquivo=exemplos/matriz3.txt saida=saidas/resultado.txt"
```

`arquivo` e `saida` são caminhos relativos a `src/main/resources/`. O job `determinanteJob` lê a matriz, calcula e grava três linhas: `ordem`, `metodo` e `determinante`. Entrada inválida (ordem fora de 3 a 5, matriz não quadrada ou valor ilegível) falha o step e não grava esse arquivo. Exemplos prontos estão em `src/main/resources/exemplos/`.
