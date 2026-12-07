# Validação 0.8.19 (202) — renderização gráfica e prévia

Base exclusiva: UaiTeclado-v0.8.18-source.zip. Quinta etapa do programa PLANEJAMENTO-OTIMIZACAO-0.8.15.md.

## Alterações

- GlideTrailPoints mantém revisão monotônica enquanto a sequência visual muda; pontos duplicados, abaixo da distância mínima ou inválidos não avançam a revisão. Descarte de ponto antigo ao atingir capacidade e limpeza de sequência não vazia avançam a revisão. GlideTrail guarda as revisões da última invalidação solicitada e do Path desenhado; não invalida sem alteração dos pontos e só reconstrói o caminho quando necessário. Limpeza reinicia ambas. Overlay, amostragem, 96 pontos, desenho, decodificador, geometria e critérios de reconhecimento não mudam. Outras invalidações do Android continuam possíveis.
- Tecla Enter recebe diretamente o fundo final e o ajuste de texto final (24/13 SP máximos); não cria o fundo comum ou a configuração de ajuste intermediários. Insets em pixels são consultados uma vez por tecla e usados no fundo e padding, inclusive Enter. Dimensões das áreas de toque e cores preservadas no código; aparência precisa de conferência física. Prévia não cria fundo intermediário e evita redefinir texto idêntico; mantém PopupWindow, atraso de 50 ms, dimensões, cancelamento e regras de multitoque.
- Diagnóstico agrega duração de chamadas de abertura e fechamento da prévia efetivamente solicitadas; não mede a espera inicial, o frame renderizado ou tempo até apresentação. Campos privados não são amostrados; nenhum texto/posição/evento é armazenado nos contadores. Vibração de intensidade efetiva zero pode retornar antes de consultar a configuração do sistema, exceto diagnóstico explícito. Não muda modos, política de silêncio, efeitos, som, ordem da ação ou chamadas Android síncronas. Preserva isolamento API 33 da versão anterior.
- Não introduz cache de drawables compartilhados entre views (estado pressionado continua independente), novas animações, alterações de prioridades ou instrumentos de frame/GC sem medição em aparelho.

## Testes

Kotlin/JVM 1.9.0, executor isolado com adaptador mínimo JUnit: PASS=744 FAIL=0 ASSERTIONS=87130. Dois métodos e 2.019 asserções adicionais. O teste de revisão inclui 2.000 pontos redundantes simulados e verifica que não mudam a sequência; também cobre descarte do ponto antigo e limpeza. O teste de diagnóstico verifica durações independentes e reset. Um aviso preexistente de cast desnecessário. Excluídos CoreConfigParserTest, SymSpellKtAdapterTest, WritingRequestRunnerTest e fontes dependentes de Android/JSON/SymSpell/integrações externas.

Na primeira execução dos scripts Python, dois testes estáticos falharam por procurar expressões literais antigas de ajuste e insets; foram atualizados para exigir o caminho único de ajuste, inclusive tamanho específico de Enter, e o compartilhamento dos insets entre fundo e padding, preservando as verificações da geometria e preview de configurações. Os sete scripts passaram na segunda execução (71 testes). A primeira execução JVM do runner apontava inadvertidamente para a base 0.8.18; seu resultado não foi contabilizado nesta versão. Metadados sincronizados e verificados.

Sem Gradle/SDK Android neste ambiente: Lint, compilação, suíte oficial JUnit e teste de Android pendentes. Não há benchmark temporal, perfil de frames, heap, GC, bateria ou confirmação de melhoria física. Os novos testes JVM abrangem revisão da sequência visual e contadores agregados, não o Drawable/PopupWindow real.

## Homologação

Gerar APK, verificar Lint (inclusive correção API 33 anterior) e testar abertura/fechamento da prévia, letras maiúsculas/minúsculas, tecla Enter em ações de editor, insets, temas, gesto e multitoque. Comparar texto sintético com prévia e gesto ligados/desligados, som/vibração ligados/desligados, com diagnóstico zerado em cada rodada. Comparar contagens e tempos de abertura/fechamento e feedback, não somar métricas sobrepostas. Medir frames e GC com Profiler/Perfetto e confirmar ausência de perdas/duplicações. Próxima etapa 0.8.20 (203): memória e armazenamento, avaliar serialização e preservação de dados.
