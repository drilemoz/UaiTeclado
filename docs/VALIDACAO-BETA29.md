# Validação beta.29 — Assistente Gemini reorganizado

Base beta.28, código 86; beta.29, código 87.

## Escopo
- Fileira de operações fixa antes da área rolável, com Corrigir, Melhorar e Traduzir, destaque e descrição da operação ativa, desativação durante solicitação e ações do resultado fixas embaixo.
- Rótulos específicos do resultado e fonte de 13 sp nos botões. O botão Substituir continua ausente para resultado anterior sem trecho válido ou texto idêntico. WritingSession continua responsável por autorizar e validar a substituição.
- Configurações, consentimento, escopo, idioma, API, cancelamento, desfazer, motor de teclado, assinatura e workflow preservados. O idioma continua nas preferências; múltiplas alternativas e tradutor independente não foram implementados nesta etapa.

## Testes executados
- 32 métodos Kotlin/JVM recompilados e executados com kotlinc e adaptador mínimo JUnit: WritingRulesTest (16), WritingTransactionTest (13), WritingPanelRulesTest (3). Todos aprovados.
- 26 testes Python: auditoria VERO (3), avaliação Hunspell (5), preparação APK (13) e municípios (5). Todos aprovados.
- Comparação de arquivos com beta.28: workflow, sessão, cliente Gemini, transação de edição e motor de digitação preservados byte a byte; versão e metadados atualizados.

## Pendências
Sem Gradle/SDK Android neste ambiente; não houve compilação do painel Android, lint, CI, APK, solicitação real ao Gemini ou teste em dispositivo. Homologar painel em altura mínima e máxima, escala de fontes, rolagem, destaque, cancelamento e substituição/desfazer em aplicativos reais. Próxima beta.30: alternativas de escrita.
