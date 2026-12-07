# Programa de otimização — a partir de 0.8.15

Objetivo: resolver o relato de digitação dura, pausas e toques aparentemente perdidos. A ordem das próximas versões é uma proposta de trabalho; não é garantia de ganho nem compromisso de prazo. Priorizar evidência em aparelho antes de alterações invasivas. Preservar SDK 36, workflow, dados, privacidade e semântica de edição.

| Versão proposta | Escopo | Critério de avanço |
|---|---|---|
| 0.8.15 (198) | Diagnóstico da idade de soltura, retornos do editor e cancelamentos; leituras de geração sem lock e menos consultas de feedback | Testes isolados; build e comparação no aparelho pendentes |
| 0.8.16 (199) | Homologar entrada e ordem de soltura; examinar toques perdidos, cancelamentos e bordas | Sequências conhecidas de letras, espaços e apagar; comparar resultado esperado com texto real; nenhuma perda/duplicação nos casos de teste |
| 0.8.17 (200) | IPC e thread principal: ler diagnóstico de inserção, snapshot, cursor e capitalização; investigar recusas | Reduzir operações lentas sem reaplicar commit recusado ou alterar campos privados |
| 0.8.18 (201) | Sugestões: carga, cancelamentos, entrega visual, orçamento do executor | Manter equivalência dos candidatos e nenhuma entrega obsoleta; medir tempo de fila e resultado |
| 0.8.19 (202) | Renderização, prévia, som e vibração, quadros e GC | Comparar efeitos ligados/desligados; analisar frames e GC antes de introduzir cache ou assincronia |
| 0.8.20 (203) | Aprendizado, heap e persistência; avaliar serialização fora da UI se medições justificarem | Testar concorrência, geração, descarte, limpeza/importação e encerramento; nunca ressuscitar dados apagados |
| 0.8.21 (204) | Consolidação e homologação comparativa | Build/CI, regressões e perfil físico documentados; não declarar concluído se não houver teste real |

## Protocolo de avaliação

No Moto G60 (ou aparelho de homologação), comparar APKs 0.8.14 e 0.8.15, depois cada mudança, no mesmo editor e mesmas configurações. Usar texto sintético sem informações privadas. Zerar diagnóstico, digitar texto conhecido por 60 s em velocidade normal e rápida, repetir três vezes, incluindo duas ordens de soltura de dedos, repetição de letras, espaço/apagar, acentos, números e edição no meio da frase. Conferir texto resultante, registrar a configuração de sugestões, histórico, gesto, som e vibração; alterar uma opção por vez. Comparar também com outro editor. Compartilhar diagnóstico sem texto digitado. Medir latência de soltura até ação, contagens de recusas, durações de commit e demais operações; essas medições não são confirmação de que uma letra apareceu. Para toque até quadro visível, usar instrumentação ou vídeo de alta taxa de quadros. Usar Android Studio Profiler/Perfetto quando disponível para heap, GC, CPU, frames e fila principal. Registrar temperatura e condições de bateria; não comparar números de execuções incompatíveis.

Metas propostas (a confirmar conforme linha de base): zero perdas ou duplicações em 1.000 toques controlados; reduzir proporção de operações >=16 ms e idade de soltura; buscar p95 de soltura até ação <=16 ms em cenário controlado (o diagnóstico atual não fornece p95; requer instrumentação adicional). Não aumentar uso de RAM/CPU ou consumo de bateria de modo relevante comparado à base. Não confundir tempos JVM com desempenho Android. Sem novas funções/dicionários até obter resultados de estabilidade. Se houver logs de falha de build, corrigir antes da rodada seguinte.
