# Regressão ortográfica pt-BR — alpha.43

Fonte dos casos: `app/src/test/java/alsistemas/uaiteclado/PortugueseRegressionTest.kt`. Exemplos editoriais sintéticos, sem mensagens de usuários. `before` representa texto antes do cursor, `after` texto à direita, `separator` a tecla de fronteira. Resultado nulo significa preservar a palavra; não significa frase gramaticalmente perfeita. Sugestões são verificadas por presença do candidato esperado entre as três primeiras, preservando o token digitado na primeira posição quando aplicável.

| Grupo | Alpha.42 | Alpha.43 |
|---|---:|---:|
| Correção e controles positivos | 37/37 | 37/37 |
| Preservação de palavras | 20/32 | 32/32 |
| Guardas do editor e opções | 19/20 | 20/20 |
| Sugestões top 3 | 12/12 | 12/12 |
| Total | 88/101 | 101/101 |

Comparação local com o mesmo conjunto e dicionário editorial de contingência em ambas as versões. Os 13 erros eram substituições indesejadas: três casos de `ate`, dois de `agua`, dois de `experiencia`, cinco siglas maiúsculas e um caso de `agua` no modo forte. Foram corrigidos com regras conservadoras. Não houve amostragem aleatória nem corpus independente; os casos foram escolhidos para expor e evitar regressões. Não extrapolar para acurácia global. A perda de cobertura de formas isoladas ambíguas é intencional; o usuário pode selecionar a alternativa acentuada. Um editor ainda pode omitir contexto, e a correção em tempo de digitação não conhece as palavras futuras.

Para executar com as dependências reais no ambiente Android: `gradle :app:testDebugUnitTest --tests '*PortugueseRegressionTest'`. O workflow existente executa a suíte inteira. Para ampliar, acrescentar pares positivos/negativos no arquivo de testes e comparar os resultados antes de alterar regras; separar corpus de desenvolvimento de conjunto independente de avaliação. Medir precisão e cobertura de autocorreção, falsos positivos, top-3 de sugestões e latência com a base ampliada, sem coletar textos privados. Testar manualmente em editores reais, inclusive abreviações, nomes, cursor, seleção, desfazer, campos privados e modos seguro/equilibrado/forte.

### Alpha.57

`ContextGrammar57Test` acrescenta seis métodos de regressão: «a gente vamos», «você precisamos», «ela estao», «por que?»; preservação de «com a gente», «eu e a gente», «por que» antes de espaço, opções, truncamento, desfazer e digitação simulada. Regras fechadas e casos sintéticos, não avaliação estatística.

### 0.5.3

`ContextualCorrection053Test` acrescenta dois métodos: proteção de possíveis clíticos após sujeitos nominais ou indefinidos e concordância com advérbios e ambos/ambas. Casos sintéticos; não extrapolar para a precisão global.

### 0.7.1

Expansão editorial de 6.120 entradas sem mudanças no motor. `EditorialExpansion071Test` acrescenta três métodos de reconhecimento, preservação, mesclagem de frequências e integração de sugestões/deslize. Comparação isolada: 635 métodos aprovados com assets antigos e 638 aprovados com assets novos (três adicionais). Casos sintéticos; não representam precisão de digitação em uso real. Consulte `docs/VALIDACAO-0.7.1.md`.
