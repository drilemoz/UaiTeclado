# Validação — 0.1.0-beta.43 (101)

Base: ZIP beta.42 (100).

## Executado localmente

- 9 métodos Kotlin/JVM de EmojiCatalogTest aprovados, 0 falhas, usando kotlinc e adaptador mínimo JUnit. Incluem os cinco métodos anteriores e quatro novos de ranking, aliases, variantes reversíveis e distinção de emoticons.
- 37 testes Python aprovados (seis scripts de teste executados individualmente); versão validada por scripts/verificar-versao.py.
- Comparação do pacote com beta.42: arquivos anteriores preservados; Gradle, workflow, manifesto, armazenamento, motor de digitação e integração Gemini inalterados.

## Decisões e limites

- Busca offline; catálogo de 416 entradas e variantes existentes, sem GIFs. Aliases editoriais não são um dicionário completo de sinônimos. Consulta direta por glifo testada no catálogo; o QWERTY local aceita letras e espaços.
- Os controles da pesquisa permanecem montados durante mudanças da consulta. A grade de resultados ainda é reconstruída; não há virtualização ou medição real de latência. Resultados de texto ficam depois dos emojis em linhas próprias. A posição da grade é preservada ao alternar favorito na medida em que o conteúdo permite.
- Variantes remetem à entrada-base e permitem escolher o glifo original ou outra opção disponível. Não adiciona todas as combinações Unicode de gênero e tom. A renderização depende da fonte do aparelho.
- Recentes e frequentes mantêm posições durante a inserção; são atualizados ao reabrir ou atualizar a grade. Não altera o mecanismo de apagar texto ou o comportamento do QWERTY principal.

## Pendências

- Compilação Gradle, lint e testes Android no GitHub Actions; cinco variantes de APK.
- Homologar no aparelho: pesquisa rápida, botão limpar, rolagem, categoria, seleção com toque longo, favoritos, fontes, TalkBack, dimensões mínimas e campos privados. Verificar que a consulta não é enviada ao editor e que cada toque insere apenas o glifo selecionado.
- Próxima beta.44: revisão geral e refatoração, sem expansão desnecessária das funcionalidades.
