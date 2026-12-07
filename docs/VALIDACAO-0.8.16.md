# Validação 0.8.16 (199) — motor de toques

Base exclusiva: UaiTeclado-v0.8.15-source.zip. Segunda etapa do programa de otimização. Sem novo relatório de aparelho ou log de compilação enviado nesta rodada.

## Revisão e decisões

- Vírgula, ponto e células preenchidas do painel numérico restrito ainda usavam o clique padrão Android. Agora usam o mesmo listener de soltura explícita de Espaço/Enter/Apagar, com confirmação por ID, proteção contra cancelamento e ação antes do feedback. Os menus de toque longo de ponto/vírgula e ações acessíveis permanecem; células vazias continuam inertes. Teclas de navegação de páginas e outras ações não textuais continuam com o comportamento anterior.
- O toque longo de letras com acento anteriormente não participava do conjunto global de holds. Agora os callbacks de letras e controles são interrompidos juntos quando começa outro toque tratado. A sobreposição não consome o clique curto; um toque longo já consumido não gera uma letra adicional. Um toque simples que sai e retorna à área tolerada continua apto a inserir, mas não reabre o hold. Não aumenta o limiar do Android nem altera áreas físicas, geometria, critérios do deslize, escolha de vizinhos ou ordem de soltura. As margens visuais já são parte da célula; a área vazia da segunda linha permanece vazia. Não remapeia solturas entre teclas.
- A medição de idade de soltura existente cobre também as novas teclas explícitas, conforme a política de privacidade anterior; não mede até a exibição da letra. SDK 36, bases, dependências, assinatura e workflow preservados.

## Testes

Kotlin/JVM 1.9.0: executor isolado com adaptador mínimo JUnit, mesmas fontes da 0.8.15; PASS=735 FAIL=0 ASSERTIONS=85056 (3 novos métodos e 6030 novas asserções). Inclui 1000 sequências simuladas de dois toques com cancelamento de hold e ordens alternadas, retorno à área, cancelamento, limites e estados de controle. As simulações não exercitam a distribuição de MotionEvent no Android nem verificam texto real. Sete scripts Python: 71 testes aprovados. Excluídos CoreConfigParserTest, SymSpellKtAdapterTest, WritingRequestRunnerTest e fontes dependentes de Android/JSON/SymSpell/integrações externas. Gradle e SDK Android indisponíveis; build, lint, testes oficiais JUnit e homologação física pendentes. Nenhum benchmark temporal novo.

## Homologação física

Usar o protocolo em PLANEJAMENTO-OTIMIZACAO-0.8.15.md. Testar letras com acento e sem acento, alternar dedos, pressionar ponto/vírgula junto com letras, repetir números, tocar limites e retornar o dedo à célula, tocar longo sozinho, cancelar pelo sistema e trocar página durante um toque. Conferir a sequência de saída e ações acessíveis. Confirmar campos privados e restritos; comparar diagnóstico agregado com a versão anterior. A meta de zero perdas/duplicações em 1000 toques físicos permanece pendente.
