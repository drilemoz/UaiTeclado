# Validação — 0.1.1 (119)

Base integral 0.1.0 (118), commit original 3361fe21c345a2d8e63d6355084f47d8cbbd07d7.

## Alterações

- Política de compatibilidade para os pacotes Chrome estável/beta/dev/Canary, Gemini (`com.google.android.apps.bard`) e aplicativo Google (`com.google.android.googlequicksearchbox`, host do Gemini). Campos comuns aceitam assistência apesar de NO_SUGGESTIONS/AUTO_COMPLETE. Outros aplicativos continuam respeitando esses flags.
- Barra de endereços do Chrome: permite sugestões locais para palavras simples, e sugestões pessoais de endereços estruturados quando habilitadas. Não ativa correção automática, pontuação inteligente ou IA; seleção não acrescenta espaço. Pesquisa com IME_ACTION_SEARCH continua limitada a sugestões manuais.
- NO_PERSONALIZED_LEARNING permanece bloqueado para aprendizado, dicionário pessoal, IA e captura de clipboard; permite sugestões públicas locais em campos de texto elegíveis. Variações sensíveis e não textuais permanecem bloqueadas.
- Sem alterações no layout, dicionários, dependências, identidade, assinatura ou workflow.

## Verificações executadas

- 51 testes Python dos sete scripts aprovados; validador de metadados aprovou 0.1.1.
- 135 verificações Kotlin/JVM isoladas aprovadas, compilando a política, controlador de digitação e dependências Kotlin reais (sem Android). Abrangem combinações de flags, seis pacotes compatíveis, bloqueio de senhas/não texto/variações desconhecidas, campos sem aprendizado e edição de sugestões no omnibox sem espaço adicional.
- Novos testes JUnit incluídos em EditorLanguagePolicyTest e TypingControllerTest para execução no CI; a suíte JUnit Android completa não foi executada localmente.

## Homologação pendente

Não há Gradle/SDK Android neste ambiente; nenhum APK foi gerado ou publicado. As capturas não identificam os flags efetivamente enviados pelos apps. Confirmar no aparelho:

1. Gemini: digitar texto e conferir faixa de sugestões, autocorreção local e botões de IA quando o editor permitir aprendizado personalizado e for campo comum.
2. Chrome: digitar palavras na barra de endereços, selecionar uma sugestão e conferir ausência de espaço extra. Digitar URL, e-mail, senha e PIN e verificar proteção adequada.
3. Chrome normal e anônimo: conferir que campos que sinalizam NO_PERSONALIZED_LEARNING não exibem dados pessoais nem permitem IA ou aprendizado.
4. ChatGPT e demais aplicativos: conferir ausência de regressões, preferências de sugestões/IA e funcionamento do sistema de atualização.

Próxima versão sugerida: 0.1.2 (120), apenas se houver ajuste concreto.
