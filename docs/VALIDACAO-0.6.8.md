# Validação 0.6.8

- 71 testes Python e 12 subtestes (`python -m pytest -q scripts/test-*.py`).
- 274 métodos Kotlin isolados e 2.497 asserções aprovados, via kotlinc com substitutos mínimos do JUnit. Inclui testes de expansão, preservação de resultados visíveis e evidência automática, acentos, campos pessoais, seleção e invalidação do controlador e do worker. O teste de expansão considera a prioridade preexistente do vocabulário editorial Canva/CapCut para o prefixo ca.
- Metadados validados com scripts/verificar-versao.py. SDK 36, assinatura, workflow e ativos lexicais preservados.
- Sem compilação Gradle/Android, APK, teste de interface, medição de latência/memória ou log CI. O posicionamento, toque e fechamento do popup em diferentes layouts e editores precisam de homologação no aparelho.
