# Roteiro de homologação da escrita — 0.7.0

Estado: **pendente no Android**. A conclusão da série 0.6.x não substitui a compilação e a homologação no dispositivo. Registre modelo, versão do Android, campo, modo de teclado e configurações utilizadas; não use dados privados reais.

## Build e distribuição

- Executar o workflow Android APK Release com as chaves existentes. Conferir testes JVM com JUnit e SymSpellKt reais, lint, cinco APKs, assinatura permanente, versão 0.7.0 e versionCode 173.
- Instalar atualização sobre 0.6.9 sem limpar dados. Conferir dicionário pessoal, preferências, histórico, temas, atalhos e aprendizado, quando habilitado.

## Casos manuais de escrita

| Caso | Resultado esperado / critério |
|---|---|
| `nao` + espaço | `não ` com correção e acentuação habilitadas; Backspace restaura a grafia digitada e o próximo delimitador não repete a correção. |
| `Olá...tudo` e `Sério!?não` | Espaço antes da primeira letra após o conjunto de sinais, com pontuação inteligente ativa. |
| `3,14`, `github.com`, `v0.7.0` | Não inserir espaços nem aplicar correção indevida aos componentes protegidos. |
| `bomdia!` (cursor antes de `!`) | Selecionar `bom dia` na barra/menu mantém `!` sem espaço adicional antes do sinal. |
| `Nós recebe` + espaço | `Nós recebemos `, quando habilitada a concordância existente. |
| `ca` | Abrir alternativas; tocar em opção extra substitui apenas o prefixo e fecha a lista. |
| Menu aberto, digitar outra letra / mover cursor | Não inserir opção antiga; lista fecha ao atualizar a barra. |
| Menu aberto, trocar de aplicativo ou campo | Não transportar opções antigas para o novo campo. |
| Inicialização com dicionário carregando | Após disponibilidade de nova base, atualizar opções mesmo com prefixo igual; não aceitar candidatos obsoletos. |
| Desativar sugestões/autocorreção | Não confundir as opções independentes; nenhuma sugestão clicável após desativação. |
| Senha, endereço, pesquisa e número | Respeitar a política do tipo de campo, sem aprendizado indevido nem reescrita de dados sensíveis. |
| Aprendizado opcional | Aceitar/rejeitar grafia, conferir persistência após reiniciar e apagar dados pessoais pelo controle existente. |
| Ditado, emojis, clipboard e ferramentas de IA | Teste de fumaça das funcionalidades preservadas. |

Repetir em teclado normal, uma mão, flutuante, retrato e paisagem; conferir área de toque da seta, rolagem do menu, fechamento e ausência de sobreposição com aplicativos. Testar tanto campo comum quanto navegador e mensageiro.

## Medição de desempenho (a executar)

Comparar 0.6.9 e 0.7.0 no mesmo aparelho, com mesmo dicionário gerado e configurações. Separar carregamento a frio e digitação após aquecimento. Medir latência da atualização visual (p50/p95), heap, uso de CPU e comportamento em sequência de toques rápidos. Usar texto sintético idêntico e registrar os valores; os microbenchmarks JVM anteriores não são medições Android.

## Pendências de escopo

A série não implementou análise sintática geral, vírgulas gramaticais automáticas, recomposição genérica de palavras separadas por engano, adaptação a coordenadas de toque ou revisão linguística integral do dicionário. Metas iniciais de 10 mil palavras editoriais, 3 mil regras e 5 mil contextos permanecem propostas, não entregas concluídas.
