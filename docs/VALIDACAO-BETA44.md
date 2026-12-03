# Validação — 0.1.0-beta.44 (102)

Base: ZIP beta.43 (101).

## Revisão de arquitetura

- `UaiImeService`: orquestra ciclo de vida, estado visual, callbacks Android, seleção e privacidade. Rotinas repetidas de descarte de painéis e invalidação de sugestões agora têm pontos únicos. A ordem anterior das chamadas foi conservada.
- `ImePreferencePolicy`: classificação pura de notificações; chaves persistidas de dicionário, frequência e frases centralizadas. Os stores mantêm seus nomes públicos internos e passam a apontar para essas constantes. Não há migração de valores, nem limpeza adicional de dados.
- `TypingController`, `KeyboardLogic`, `SuggestionPipeline` e `LatestSuggestionWorker`: controle de edição e sugestões já separados. Nenhuma alteração de algoritmo nesta versão.
- `KeyboardPages`, `EmojiPanel`, `ClipboardPanel`, `WritingSession` e `WritingPanel`: componentes de interface e escrita preservados. `Updates` e `UpdateTransfer` continuam responsáveis pelo fluxo de atualização.

## Executado localmente

- 7 métodos de `ImePreferencePolicyTest`, usando kotlinc e adaptador mínimo de asserções JUnit: compatibilidade das nove chaves, separação de dados/opções de frequência, frases/dicionário, rotas de toolbar/geometria, chaves desconhecidas e nulas. 0 falhas.
- 37 testes Python dos seis scripts de teste. Pré-validação de versão e auditoria de identidade aprovadas.
- Comparação com o ZIP base e teste de integridade do novo ZIP. Nenhum arquivo original removido; Gradle, manifesto, workflow, catálogo, Gemini e motor de digitação inalterados.

## Decisões e limites

Refatoração localizada, sem dividir o serviço inteiro ou introduzir arquitetura adicional. As verificações isoladas não compilam o serviço Android nem demonstram ausência de regressões de ciclo de vida. Não há medida de ganho de latência ou memória. Sem Gradle/SDK Android neste ambiente.

## Homologação necessária

1. Compilar e executar testes Gradle e lint no GitHub Actions; confirmar cinco APKs assinados e publicação normal.
2. Instalar sobre beta.43 de mesma assinatura; verificar preservação de configurações, dicionário, emojis e Gemini.
3. Alternar opções de aprendizado, alterar/remover palavras, limpar frequência e frases; confirmar que cada ação invalida as sugestões adequadamente, sem reset desnecessário durante gravação automática.
4. Alternar sugestões, toolbar, histórico e altura/tamanho; conferir re-renderização, painéis e toque rápido.
5. Trocar campos, abrir/fechar teclado, mudar de app, usar senha e destruir/recriar IME; confirmar ausência de conteúdo antigo e de falhas de interação.
6. Homologar atualização, download/pausa/retomada/cancelamento, instalação e diálogos responsivos. Retomar roteiro das betas 39–43.

Próxima etapa: beta.45, preparação para RC, sem afirmar estabilidade antes dos resultados reais de CI e aparelho.
