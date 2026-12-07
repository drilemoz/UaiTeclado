# Validação 0.7.1 — Expansão do dicionário brasileiro

Base exclusiva: ZIP 0.7.0 (173). Versão atual 0.7.1 (174). Arquivos e histórico preservados; nenhuma modificação Kotlin de produção.

## Auditoria dos assets

- Base anterior: 5.103 entradas distintas; nova: 11.223 (6.120 adicionais, +119,93%). Prefixo da lista idêntico ao original; zero duplicatas, todas em NFC e no conjunto de caracteres aceito pelo leitor. Nenhuma entrada nova coincide com uma chave de `correcoes.tsv` ou termo protegido de tecnologia/futebol/nomes/siglas. Sobreposição legítima com listas complementares é permitida.
- 412 entradas cotidianas/profissionais, 278 técnicas/científicas, 184 regionalismos, 2.207 adjetivos/formas relacionadas e 3.039 conjugações; categorias de origem da edição, não classes morfológicas exatas. São formas distintas, não lemas. Paradigmas regulares selecionados com alternância ortográfica antes de e. Sem corpus externo, frequências fictícias ou revisão linguística independente. Não implica correção normativa de todos os regionalismos.
- `contextos.tsv` e `correcoes.tsv` idênticos ao ZIP original: 886 contextos e 429 regras. Limites de 12 candidatos internos, 13 opções totais e 3 posições visíveis mantidos. Base de 107.640 bytes (antes 45.877), abaixo do teto de 20.000 linhas do leitor.
- O gerador `preparar-dicionario.py` foi exercitado com fixture sintética (NFC, minúsculas, filtro de caracteres, deduplicação pela maior frequência e ordenação); o teste não baixou nem autenticou o corpus fixado. O Kotlin testou a mesclagem do corpus sintético com a lista real, preservando frequências, eliminando sobreposições e mantendo entradas sem frequência. Não foi alterado o gerador nem o workflow.

## Execuções locais

- Python: 71 testes, zero falhas, executados com `python -B` em todos os sete `scripts/test-*.py`; verificação de versão também aprovada. Teste adicional avulso da função `prepare` com fixture aprovado.
- Kotlin/JVM isolado: 638 métodos executados, zero falhas, 23.326 chamadas de asserção verificadas. Mesma seleção com assets originais, excluindo os três novos métodos: 635 métodos, 23.286 asserções, zero falhas. Seleção mais abrangente que o relatório histórico da 0.7.0 (280 métodos, 17.812 asserções), portanto os números históricos não são diretamente comparáveis. Foram usados kotlinc 1.9.0, JRE 21 e substitutos mínimos de JUnit com runner reflexivo, não Gradle/JUnit real. Excluídos `CoreConfigParserTest`, `SymSpellKtAdapterTest` e `WritingRequestRunnerTest` (dependências externas/runner). Fontes Kotlin sem imports Android/AndroidX/JSON/SymSpell; excluídos também os arquivos de produção `WritingRequestRunner` e `ToolbarIcons`. O primeiro ensaio de compilação local esgotou o heap padrão; o segundo apontou sobrecarga float ausente no substituto de JUnit; corrigidos no ambiente de testes (não no aplicativo), e a terceira compilação/execução passou. Não houve mudanças nos testes preexistentes.
- `EditorialExpansion071Test`: três novos métodos (reconhecimento offline e preservação de grafias; mesclagem de frequências; sugestões e deslize). Arquivo incluído na suíte Gradle existente.
- Metadados, identidade, SDK 36, dependências, assinatura e workflow conferidos; workflow e código Kotlin de produção idênticos ao ZIP anterior.

## Limitações e pendências

Gradle e SDK Android indisponíveis. Não foram executados compilação Android completa, lint, suíte Gradle real, SymSpellKt real, publicação/assinatura de APK ou homologação no aparelho. Corpus oficial do CI não foi baixado. A expansão pode alterar a competição entre candidatos, acentos, deslize e consumo de memória; latência/heap/precisão real não medidos. Necessária revisão linguística independente e teste em aparelho; seguir `docs/HOMOLOGACAO-0.7.0.md` e acrescentar digitação com regionalismos, plural, conjugação, comparação offline/com frequência e tempo de inicialização. Próxima etapa 0.7.2 (175): espaçamento, conforme `docs/PLANEJAMENTO-0.8.0.md`.
