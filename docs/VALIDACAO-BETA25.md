# Validação beta.25 — Pontuação inteligente

Base: beta.24, código 82. Nova versão: beta.25, código 83.

## Comportamento
- Ajuste conservador de espaços antes de sinais de pontuação e após vírgula digitada, no fim de texto comum.
- Dois espaços manuais em até 700 ms depois de palavra simples produzem ponto e espaço; Apagar imediatamente restaura o primeiro espaço. Não registra rejeição ortográfica.
- Opções independentes em Digitação; padrão ativo. Campos especiais, seleção e texto à direita não são modificados pelas regras inteligentes.
- Sem inserção automática depois de ponto para preservar endereços, versões e abreviações. Palavras estruturadas, decimais, espaços longos e tokens de uma letra não são tratados pelas regras conservadoras.
- Nenhuma leitura adicional por letra comum. A edição inteligente revalida contexto e posição, usa lote, tenta restaurar trecho apagado em caso de recusa; editores reais podem rejeitar operações ou notificar cursor de forma diferente.

## Testes efetivamente executados
- 87 métodos Kotlin/JVM de SmartPunctuationTest, TypingControllerTest, AutoCorrectionTest, EditorTextRulesTest, EditorLanguagePolicyTest, ContextualCorrectionTest, PhraseCorrectionTest e AgreementCorrectionTest. Compilados com kotlinc local e adaptador mínimo de JUnit. 10 novos métodos (4 regras e 6 integração). Todos aprovados.
- 21 testes Python: test-auditar-vero.py (3), test-preparar-apks.py (13), test-preparar-municipios.py (5), todos aprovados.
- Sem compilação Android, lint, CI, APK, teste de toque ou medição real de latência. Validação em aparelho pendente, incluindo capitalização e desfazer após confirmação de seleção. O aprendizado de contexto é reiniciado em edições de pontuação.
