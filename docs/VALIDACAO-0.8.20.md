# Validação 0.8.20 (203) — memória e persistência

Base exclusiva: UaiTeclado-v0.8.19-source.zip. Sexta etapa de PLANEJAMENTO-OTIMIZACAO-0.8.15.md.

## Alterações e decisões

- Frequência, contexto e expressões preservam todos os registros e contagens na memória mutável e no formato persistido. Os índices de classificação passam a capturar apenas entradas com contagem >= 3. Uma observação que permanece abaixo desse limiar não invalida o índice, salvo se a capacidade exigir descarte de uma entrada confirmada. Cruzar o limiar, mudar pontuação relevante, descartar entrada confirmada, restaurar ou limpar invalida conforme necessário. Frequência e contexto conservam o critério de desempate lexical; expressões conservam a ordem de recência inclusive em saturação. Snapshots antigos continuam imutáveis e as quantidades máximas não mudam.
- Quatro encoders (frequência, pares, correções, expressões) escrevem campos diretamente no StringBuilder, evitando a string intermediária por registro. Mantêm TSV, ordem, separadores, acentuação e ausência de quebra final. O dicionário pessoal em JSON, perfil de toques, regras de exportação e validação de importações permanecem inalterados.
- LearningWriteBatch e LearningPersistence mantidos: janela fixa de 750 ms, publicação seletiva imediata, descarte antes de substituir/apagar, flush de ciclo de vida e ordem na thread principal. Não se introduziu escrita concorrente sem evidência de gargalo físico e validação Android. Serialização e publicação continuam na UI; não é garantia de redução de latência. Bases editoriais, permissões, workflow, assinatura e dependências inalterados.

## Testes executados

Kotlin/JVM 1.9.0 com executor isolado e adaptador mínimo JUnit: PASS=748 FAIL=0 ASSERTIONS=88261. Quatro métodos novos e 1.131 asserções adicionais. Verificam reuso de índice sob evidências fracas, confirmação, descarte de confirmado no limite, isolamento dos snapshots, permanência de contagens fracas e formato TSV compatível. O teste preexistente de contexto saturado foi ajustado para exigir reuso na segunda observação fraca e invalidação na terceira, sem alterar expectativas de ranking. Também passaram os testes anteriores do lote de gravações, descarte e flush de ciclo de vida. Aviso preexistente de cast desnecessário. Excluídos CoreConfigParserTest, SymSpellKtAdapterTest, WritingRequestRunnerTest e fontes Android/JSON/SymSpell/integrações externas.

Sete scripts Python: 71 testes aprovados. Metadados sincronizados e verificados. Nenhum benchmark temporal ou perfil de heap/GC foi realizado. Sem Gradle/SDK Android local: Lint, build, suíte oficial JUnit e homologação física pendentes. Não há medição de redução de RAM total ou pausas na thread principal.

## Homologação

Gerar APK, atualizar preservando os dados, testar aprendizado abaixo e acima do limiar, aceitação/rejeição, descarte no limite, limpeza, exportação/importação e retomada após fechar o teclado. Comparar diagnóstico de serialização/publicação e perfil de heap/GC em aparelho com a mesma carga e configurações. Não mover a serialização para outra thread sem testar geração, invalidação, descarte e encerramento e sem evidência do benefício. Próxima etapa 0.8.21 (204): consolidação e homologação comparativa.
