# Validação — alpha.52 (aprendizado adaptativo)

Base real: 0.1.0-alpha.51, código 51. Entrega: alpha.52, código 52. Beta.1 deverá usar código 53 ou maior.

## Testes efetivos

- Nova compilação de Kotlin puro com kotlinc local, alvo JVM 17, adaptador JUnit e runner por reflexão reutilizados da alpha.51. Resultado: 238 métodos aprovados, 0 falhas (8 novos: seis em LearnedCorrectionsTest, dois em TypingControllerTest). Não executado Gradle/JUnit real; nove métodos dependentes de JSON e SymSpellKt reais ficaram fora da execução local. Testes de lógica não validam Android ou Compose.
- 16 testes Python aprovados: 3 em test-auditar-vero.py, 13 em test-preparar-apks.py. A tentativa inicial de descoberta padrão por unittest não encontrou testes devido aos nomes dos arquivos; os scripts foram executados diretamente. Os fixtures de distribuição são sintéticos.
- XML, JSON e YAML analisados. Comparação integral com ZIP anterior: nenhum arquivo original removido. Workflow, manifesto, Core, Gemini, assinatura e scripts preservados byte a byte. Conferência de versão e integridade ZIP ao empacotar.
- Não há Gradle/SDK Android no ambiente. Nenhum APK alpha.52, lint, teste de aparelho, desempenho medido, chamada Gemini ou CI desta versão confirmado. A alpha.51 ainda requer confirmação de CI. A confirmação histórica da alpha.50 encontra-se em VALIDACAO-ALPHA51.md.

## Decisões e limites

- Aprendizado de pares depende de duas opções voluntárias: frequência e correções recorrentes. Nenhuma nova permissão, envio ou dependência. Não é treinamento de modelo neural. Modo seguro não usa pares. Somente origem minúscula, 4–20 letras ASCII, alvo conhecido, uma edição próxima e três escolhas explícitas; regras fixas e dicionário pessoal precedem os pares. O dicionário é consultado novamente antes de usar a correção, inclusive após eventual carregamento da base ampliada. Correções de termos válidos, maiúsculos ou com mais de um erro não são aprendidas nessa versão. O aplicativo não tem garantia de identificar um dado sensível se o editor não o sinalizar.
- Não aprende a partir de texto colado, seleção antiga, sugestão sem palavra digitada, substituição automática, nem de resposta Gemini. O fluxo depende da disponibilidade de sugestão elegível e da confirmação de commit do editor. A escolha conflitante reinicia evidência se for elegível. Desfazer bem-sucedido invalida o par, mas não impede correção por regra linguística independente. O limite de armazenamento foi revisado no código; não há teste novo específico de saturação para os pares.
- Interface de escrita compacta intacta; ajustes apenas no painel de aprendizado existente. O novo módulo independente de Android evita colocar o algoritmo no serviço IME.

## Próxima homologação obrigatória

1. Confirmar CI alpha.52, cinco APKs, lint, certificado e atualização alpha.51 → alpha.52. Não publicar beta até passar.
2. Habilitar frequência e correções recorrentes; usar palavra artificial elegível cuja alternativa conhecida apareça na faixa. Escolher alternativa três vezes, verificar contagem, fechar e abrir teclado, digitar novamente e finalizar com espaço. Verificar que não aplica após uma ou duas escolhas, se a regra fixa ou lexical não corrigir independentemente.
3. Desfazer com apagar, verificar a restauração original e remoção do par. Repetir em modo seguro e com grafia desativada. Testar escolha conflitante, limpeza, desligamento e reativação, palavras protegidas, textos colados, URLs, campos privados, NO_PERSONALIZED_LEARNING, e preservação de preferências após atualizar.
4. Testar `mehorias`, `implrmente`, `melhrar`, `corecao`, `aprendziado`, `inteligetne` e corpus de frases naturais; observar falsos positivos e omissões. Medir latência real e RAM antes de ampliar heurísticas. Não atribuir ganhos sem comparação.
5. Completar todos os cenários de docs/VALIDACAO-ALPHA51.md ainda aplicáveis (Gemini/ChatGPT com e sem anexo, privacidade, clipboard, layout e atualizador). Preservar SDK 36, minSdk 26, pacote, assinatura, cinco APKs e site institucional.
