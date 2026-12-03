# Validação beta.36 — tradutor direto e publicação

Base: beta.35. Versão 0.1.0-beta.36, versionCode 94.

## Evidência do log anterior
Android APK Release 76, beta.34: dois BUILD SUCCESSFUL (JVM e lint/assemble). Validação dos cinco APKs passou; etapa Publicar APKs diretamente no Release encerrou com AssertionError: Notas de versão divergentes, código 1. A base beta.35 ainda trazia cabeçalho beta.33 em release-notes.txt. A versão atual corrige o cabeçalho e verifica os metadados antes de preparar SDK/compilar, mantendo a checagem final.

## Executado
- 84 métodos Kotlin/JVM das regras de escrita, transação, toolbar, geometria, economia e estatísticas via kotlinc e adaptador mínimo JUnit. Inclui testes de início automático, preferência de escopo, parágrafo completo e prioridade de seleção.
- 28 testes Python dos scripts, incluindo validação de metadados atuais, divergência e limite de notas.
- Script verificar-versao.py confirma beta.36.

## Pendente
Não executados build/lint Android, workflow remoto, assinatura real, API Gemini ou teste no aparelho. Conferir primeiro uso e consentimento, tradução automática, mudança de idioma, cache, frase/parágrafo, seleção explícita, editor incompatível, erro/cancelamento, substituição e desfazer; validar publicação dos cinco APKs. Parágrafo padrão é decisão desta versão, com limite existente de 4.000 caracteres e delimitação por quebra de linha/objeto do editor. Nenhuma nova dependência.
