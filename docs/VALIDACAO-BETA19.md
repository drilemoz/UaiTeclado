# Validação beta.19

## 0.1.0-beta.19 — Publicação corrigida e sugestões de municípios

- Base beta.18 (76), beta.19 (77). Logs reais do GitHub Actions nº 59: testes JVM, compilação, lint e geração dos cinco APKs aprovados; os cinco APKs tiveram assinaturas verificadas. Publicação falhou com HTTP 422 porque `CHANGELOG.md` excedia 125.000 caracteres. Workflow agora usa as notas curtas de `app/src/main/assets/alsistemas/release-notes.txt`, com verificação de versão e limite conservador de 120.000 bytes. Histórico integral preservado; não foi necessário alterar assinatura, ABI ou SDK.
- Índice separado de nomes de municípios: 290 nomes iniciais distintos, sugestões por prefixo a partir de três caracteres (palavras comuns curtas em minúsculas conservam prioridade), comparação sem acentos quando não explicitamente digitados, apresentação com capitalização oficial ou caixa alta se o prefixo estiver em caixa alta. Completamentos compostos podem ser aceitos a partir da primeira palavra. Dicionário pessoal e correções pessoais têm prioridade; os nomes não entram na lista de evidência da autocorreção, e a correção aproximada do corpus preserva nomes reconhecidos. Sem consulta de rede durante digitação, sem acesso à localização e sem Gemini.
- Novo script `scripts/preparar-municipios.py`: consulta a API pública de Localidades do IBGE durante o CI, verifica quantidade plausível, códigos distintos e cobertura das 27 UFs, normaliza e deduplica nomes, escreve `lexicon/municipios.txt` para incorporação no APK. O aplicativo carrega a base nacional fora da thread principal e conserva o índice inicial se o asset não estiver disponível. O build exige a geração da base; indisponibilidade persistente ou dados inválidos interrompem essa etapa. A consulta externa não funcionou neste ambiente (DNS/download), logo os dados nacionais reais ainda não foram obtidos nem validados. A fonte oficial não é fixada a uma revisão e pode mudar entre builds. As 290 entradas iniciais são uma lista editorial, não uma reprodução verificada integralmente da API.
- Validação local: 42 métodos Kotlin aprovados (CityLexiconTest, SuggestionPipelineTest, AutoCorrectionTest e KeyboardLogicTest), recompilados com adaptador mínimo JUnit; 21 testes Python aprovados, incluindo cinco testes novos com dados sintéticos. Sem Gradle/SDK Android local, execução de CI, lint, APK ou teste físico da beta.19. Os resultados de compilação relatados pertencem à beta.18. Consulte `docs/VALIDACAO-BETA19.md`.

Fonte oficial para importação: https://servicodados.ibge.gov.br/api/v1/localidades/municipios
Documentação: https://servicodados.ibge.gov.br/api/docs/localidades

## Testes de aparelho pendentes

- Digitar `uberlandia`, `uberaba`, `iguatama`, `bambui`, `uberl`, `belo` e tocar na alternativa. Conferir acentos, maiúsculas e completamento composto.
- Confirmar que palavras comuns continuam recebendo sugestões linguísticas e que campos privados respeitam os bloqueios já existentes.
- Verificar logs de preparação do IBGE e publicação efetiva da release beta.19.
