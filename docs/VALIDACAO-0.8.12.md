# Validação 0.8.12 (195) — resposta dos controles e cursor

Base exclusiva: UaiTeclado-v0.8.11-source.zip (194). Continuação das melhorias de fluidez, sem novo log ou medição do aparelho.

## Escopo e decisões

- Espaço, Enter e Apagar usam uma política compartilhada de soltura explícita, reaproveitando KeyPointerState e KeyPressState no ControlPressState. IDs independentes, confirmação da área tolerada e descarte de cancelamentos (incluindo FLAG_CANCELED). Cada soltura válida de toque curto executa uma vez, na ordem de soltura; não há reordenação pela chegada do dedo. Teclas auxiliares do painel numérico também usam a política. Acessibilidade via performClick/performLongClick preservada. Ação antes do feedback nas teclas modificadas.
- Toque longo de Espaço mantém as opções de cursor e o timeout Android. Apagar mantém início em 380 ms e intervalos de 55 ms após cada repetição. Sobreposição com outra letra ou controle tratado interrompe o hold dos controles e o traçado de gesto, sem invalidar os toques curtos; a repetição já realizada suprime o clique extra do ponteiro primário. Não reinicia hold durante a mesma sequência. Uma saída temporária da área interrompe o hold, mas permite toque curto se retornar antes da soltura e não tiver consumido ação longa. O cancelamento de página/sessão elimina as ações pendentes. As outras teclas, os toques longos das letras e as janelas de sugestão mantêm as regras existentes.
- Diagnóstico SELECTION_UPDATE mede duração do tratamento de onUpdateSelection após super, sem conteúdo ou amostras privadas; não mede atraso de entrega, nem distingue com certeza callbacks antigos de movimentos externos. Mantida a política de seleção existente para não perder alterações de contexto ou composição. cancelGlide evita trabalho quando não há traçado ativo. Nenhuma promessa de ganho de latência física ou eliminação de perdas no aparelho.
- Sem alteração dos dicionários, SDK 36, dependências, assinatura ou workflow.

## Homologação Android pendente

Comparar com 0.8.11 no mesmo aparelho e editor, com texto sintético. Testar sequências rápidas letra–espaço–letra, espaço duplo, toque simultâneo de Apagar com letra, repetição interrompida, dois dedos sobre Espaço/Apagar/Enter (ambas as ordens de soltura), deslizamento para fora e retorno, cancelamento de sessão e troca de campo durante hold, teclado numérico, ações de busca/envio e toque longo de Espaço com opções de cursor. Verificar acessibilidade, correção reversível e composição externa. As sequências em JVM não simulam o dispatch Android, a entrega dos MotionEvents nem o InputConnection real. Comparar contagem, média, máximo e amostras >=16 ms no diagnóstico de seleção e demais operações; medir latência e caracteres perdidos por instrumentação ou gravação externa. Sem novo benchmark temporal. 

## Testes realizados

Kotlin/JVM 1.9.0: executor isolado de reflexão e adaptador mínimo JUnit, mesmo escopo da 0.8.11. Resultado: PASS=721 FAIL=0 ASSERTIONS=56175. Quatro novos métodos testam sobreposição e duas ordens de soltura, repetição sem clique extra, cancelamento/limites e mil sequências simuladas letra–controle. Excluídos CoreConfigParserTest, SymSpellKtAdapterTest, WritingRequestRunnerTest e fontes dependentes de Android/JSON/SymSpell/integração externa. Sete scripts Python: 71 testes aprovados. Gradle, SDK Android e dispositivo indisponíveis; build, lint, JUnit oficial e testes físicos não executados. Metadados, integridade e preservação dos arquivos conferidos.
