# Validação 0.6.7

- 71 testes Python e 12 subtestes (`python -m pytest -q scripts/test-*.py`).
- 252 métodos Kotlin isolados e 2.431 asserções aprovados. Compilação via kotlinc com substitutos mínimos do JUnit; não inclui a integração Android/Compose.
- Novos testes: evidência compartilhada entre inicial maiúscula e minúsculas, exclusão de siglas e caixa mista, rejeição explícita e restauração, preservação das previsões de pontuação. Inclui também testes preexistentes de frequência, contexto e correções aprendidas.
- Metadados validados com scripts/verificar-versao.py. SDK 36, assinatura e workflow preservados.
- Sem execução do Gradle, APK, teste em aparelho ou log CI. Rejeitar a grafia aprendida não desabilita regras editoriais. Sem coleta adicional.
