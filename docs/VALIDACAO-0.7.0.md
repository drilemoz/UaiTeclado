# Validação 0.7.0

Base: ZIP integral 0.6.9 (versionCode 172). Revisão estática da integração do controlador de sugestões, worker, pipeline, seleção de alternativas, regras de pontuação e aprendizado, além de metadados e workflow.

- Kotlin isolado: 280 métodos, 17.812 asserções, zero falhas; mesma seleção da 0.6.9, mais quatro casos de regressão (duas verificações de obsolescência/visibilidade, uma seleção de expressão com pontuação e uma seleção extra com editor alterado). Executados com kotlinc 1.9.0 e substitutos mínimos de JUnit; não são a suíte Gradle integral, não incluem SymSpellKt real nem UI Android.
- Python: 71 testes e 12 subtestes aprovados, incluindo distribuição, identidade e versão.
- Bases editoriais inalteradas: 5.103 palavras distintas; 886 contextos distintos; 429 registros de correção (407 grafias de origem distintas, com categorias que podem coexistir: 206 ortografia, 122 acento, 96 sugestão e 5 abreviação).
- O controlador associa resultados publicados à geração do cache e descarta escolha manual/evidência automática obsoleta, mesmo quando o prefixo é idêntico. Também não fornece evidência de uma barra já publicada quando o editor deixou de estar legível. Mantida a validação de contexto no editor antes de qualquer substituição explícita.
- Sem mudanças de formato de persistência, layout, SDK, dependências, assinatura ou workflow. Não há nova medição de desempenho.
- Gradle/SDK Android indisponíveis neste ambiente. APK, lint, suíte JVM integral, revisão do corpus de frequência gerado no CI e homologação Android pendentes. Roteiro em `docs/HOMOLOGACAO-0.7.0.md`.
