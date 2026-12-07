# Validação 0.6.1 (164)

Base: UaiTeclado-v0.6.0-source.zip (163). Primeira etapa do plano de escrita, restrita à pontuação e integração com autocorreção.

## Validação local

- 71 testes Python aprovados, executando individualmente os sete scripts `scripts/test-*.py`.
- 61 métodos Kotlin e 323 asserções aprovados: `SmartPunctuationTest` e `TypingControllerTest`, com compilação JVM isolada dos componentes reais, assets lexicais originais e substitutos mínimos do JUnit. Não equivale a executar a suíte Gradle completa ou compilar o Android.
- Seis novos métodos: reticências, sinais expressivos, dois-pontos, desfazer remoção de espaços, autocorreção com reticências Unicode e rastreamento após correção que reduz comprimento (dois métodos puros e quatro de controlador).
- A verificação de versão passou. SDK e Gradle não disponíveis no ambiente; nenhum APK produzido e nenhum novo log CI.

## Homologação pendente

- Digitar `Olá...tudo`, `Olá…tudo`, `Olá!?tudo`, `Exemplo:teste`; conferir espaço antes da próxima letra. Confirmar que `github.com`, `https://`, `mailto:teste`, `3,14`, versões e sinais isolados continuam sem espaço indevido. A lista de dois-pontos é heurística e não reconhece toda sintaxe de texto livre.
- Digitar `corrigirir,t` e `nao…`; confirmar autocorreção com a preferência habilitada. Digitar `Olá  !` e apagar imediatamente: recuperar os espaços sem ensinar rejeição. Desfazer após inserção de espaço antes de letra não é uma transação separada: o Backspace normal apaga a letra.
- Confirmar seleção, edição no meio do texto, cursor móvel, campos sensíveis, pesquisa/endereço e preferências desativadas; simular editor que recusa exclusão/commit.
- Confirmar capitalização em editores reais; não alterada. Não há inserção automática de vírgulas gramaticais nem expansão lexical nesta entrega.
- Executar workflow Gerar APK, suíte Gradle, lint, assinatura e cinco variantes. Manter pendências de homologação do ditado e interface da 0.6.0.
