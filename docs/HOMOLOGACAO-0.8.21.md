# Homologação comparativa — 0.8.21 (204)

**Estado:** roteiro preparado; execução em aparelho não realizada. Complementa HOMOLOGACAO-0.8.7.md e PLANEJAMENTO-OTIMIZACAO-0.8.15.md. O ciclo de implementação não equivale à aprovação do APK.

## 1. Build e atualização

- Rodar o workflow Android APK Release (Gerar APK) com SDK 36 e preparação de corpus; exigir testes oficiais, Lint e cinco APKs assinados. Verificar especificamente o NewApi da vibração corrigido em 0.8.18.
- Atualizar sem desinstalar, com mesma assinatura; conferir preferências, dicionário, atalhos, histórico, temas e aprendizado. Não limpar dados sem consentimento e backup adequado.
- Usar como linha de base um APK realmente disponível de 0.8.15, 0.8.8 ou 0.8.20. Registrar qual; comparar versões na mesma ABI, editor, Android, condições térmicas e configurações. Uma versão anterior não instalada não é linha de base medida. Não tentar downgrade destrutivo.

## 2. Teste de 1.000 toques

Usar editor de texto simples, texto sintético e desabilitar temporariamente autocorreção, capitalização, pontuação automática e aprendizado para isolar a entrada (restaurar configurações ao final). A sequência abaixo tem exatamente 100 caracteres ASCII, incluindo um espaço inicial e um espaço final; repetir dez vezes sem quebras de linha. Para comparação automatizada do texto, usar a expressão Python `expected = (' abcdefghijklmnopqrstuvwxyz abcdefghijklmnopqrstuvwxyz aabbccddeeffgghhiijjkkllmmnnooppqqrrssttuuvv ') * 10` e conferir `len(expected) == 1000`. Não inserir por colagem: registrar a digitação real ou executar uma instrumentação de toques, com evidência das 1.000 solturas válidas. Se o editor modificar espaços, escolher outro editor. Comparar a sequência inteira, incluindo espaços, e não apenas tamanho. A mesma contagem pode esconder substituições ou inversões.

Repetir com toques rápidos, alternando dedos, com sobreposição em teclas distintas, mesma tecla e controles. A ordem prevista é a de soltura, não a de pressionamento. Testar separadamente Apagar, Enter, acentos, gestos, modo numérico, mudança de editor e retorno ao mesmo campo. Reativar autocorreção e aprendizado e executar uma rodada de texto natural, registrando correções esperadas e indevidas. Não incluir credenciais reais ou dados privados.

## 3. Diagnóstico

Em configurações, abrir Diagnóstico e desempenho, zerar contadores, executar o cenário por 60 segundos, voltar e atualizar/compartilhar o relatório. Repetir pelo menos três vezes por configuração. Alterar uma opção por vez: sugestões, gesto, prévia, vibração, som, histórico experimental e aprendizado. Registrar também se houve travada perceptível, duplicação ou letra ausente. O relatório é local e agregado; não substitui o resultado do texto.

| Indicador | Critério proposto / interpretação |
|---|---|
| Texto resultante | Zero perdas, duplicações, substituições ou inversões não previstas em 1.000 toques válidos |
| P95 soltura → ação | <=16 ms; se faixa superior a 64 ms, meta não atingida; sem amostras não avaliado |
| commitText | Comparar recusas, exceções e durações; não repetir commit recusado automaticamente |
| Sugestões | Comparar fila, cálculo, entrega e render; sem resultados de contexto obsoleto |
| Aprendizado | Comparar serialização/publicação e checar limpar/importar/fechar sem recuperar dados apagados |
| RAM / GC / CPU / bateria | Comparação física nas mesmas condições; sem valores presumidos a partir da JVM |
| Toque → quadro visível | Requer vídeo de alta frequência ou instrumentação; P95 do diagnóstico não mede esse intervalo |

Usar Perfetto/Android Studio Profiler quando disponível para frames, GC e CPU; `adb shell dumpsys meminfo alsistemas.uaiteclado` para memória do processo. Comparar bateria durante intervalos equivalentes, temperatura, brilho e carga. Se houver pico de serialização, só então avaliar mover gravação para outra thread com protocolo de geração e descarte. Se houver pico de editor, comparar dois aplicativos e a duração do commit. Se idade da soltura for alta e commit baixo, investigar fila da UI, efeitos e renderização. Nenhum resultado deste roteiro foi observado nesta entrega.

## 4. Registro por rodada

Versão/ABI: ___; aparelho/Android: ___; editor: ___; hash APK: ___; cenário: ___; opções: ___; duração: ___; toques válidos: ___; texto esperado/observado conferido: ___; perdas/duplicações/substituições/inversões: ___; P95 soltura: ___; recusas/exceções: ___; heap/PSS/GC/CPU: ___; observações: ___; aprovado/reprovado/não avaliado: ___.

Portão final: não aprovar definitivamente se o build falhar, houver alteração de texto não prevista, falha de privacidade, perda de dados ou regressão de fluidez. Medições ausentes continuam pendentes; não declarar que as travadinhas foram eliminadas.
