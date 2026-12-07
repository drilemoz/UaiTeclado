# Validação 0.8.17 (200) — comunicação com o editor

Base exclusiva: UaiTeclado-v0.8.16-source.zip. Terceira etapa de PLANEJAMENTO-OTIMIZACAO-0.8.15.md. Não foi fornecido novo log de build ou relatório do aparelho.

## Revisão e decisões

- A escolha de sugestões podia verificar seleção, janela anterior e posterior repetidamente para aprendizado de frequência e contexto. A validação preliminar agora usa EditorReadCache no escopo da escolha. A comparação de contexto anterior local ocorre antes de consultar a seleção; learningPrevious também compartilha as próprias consultas. A aceitação da sugestão continua com leitura independente pelo adaptador original; a confirmação posterior usa o mesmo adaptador sem o cache preliminar. Não retém texto entre operações nem relaxa as verificações de contexto, seleção ou edição reversível.
- correctBoundary retorna sem ler o lado direito quando o lado esquerdo termina sem letra ou marca combinante aceita por editablePrefix, ou está vazio. A palavra restaurada é desarmada nessa situação; a inserção normal do delimitador mantém seu caminho anterior. Não ignora a leitura à direita se há token potencialmente corrigível. Não altera regras linguísticas, janelas de leitura, intervalos, ordem de soltura ou fallback de edição.
- O adaptador Android mede chamadas de commitText (incluindo recusas e exceções), getSelectedText, getTextBeforeCursor e getTextAfterCursor, incluindo conversão dos resultados de leitura. Retorno nulo não provoca segunda chamada. As contagens e tempos de commit são publicados juntos sob o lock existente. O relatório usa contagem, média, máximo e operações >=16 ms, sem texto nem identificação do editor. O bloqueio existente de diagnóstico em campos privados permanece. Não cobre todos os caminhos de voz, escrita assistida ou edição; os tempos são internos, não tempo até quadro visível. As leituras e escritas continuam síncronas para manter a semântica e evitar duplicação.

## Testes executados

Kotlin/JVM 1.9.0, executor isolado com adaptador mínimo JUnit: PASS=738 FAIL=0 ASSERTIONS=85093. Três métodos novos e 37 asserções adicionais. Validação preliminar do aprendizado com duas verificações usa três leituras em vez de seis ou mais; em seguida, o teste altera o texto e confirma que uma nova leitura rejeita a sugestão antiga sem novo commit. Delimitador após texto vazio, espaço, pontuação e números usa duas leituras em vez de três; preserva o delimitador e mantém três leituras quando a palavra exige correção. Testes de tempo sintético cobrem retorno nulo, recusas, exceções e descarte após reset. A compilação JVM emitiu um aviso não impeditivo de cast desnecessário em teste.

Sete scripts Python: 71 testes aprovados. Metadados sincronizados e verificados. Excluídos CoreConfigParserTest, SymSpellKtAdapterTest, WritingRequestRunnerTest e fontes dependentes de Android/JSON/SymSpell/integrações externas. Sem Gradle/SDK Android: build, lint, testes oficiais JUnit e integração do adaptador Android pendentes. Nenhum benchmark temporal físico ou JVM novo; não se pode concluir redução de latência, CPU ou RAM no aparelho.

## Homologação

Comparar 0.8.16 e 0.8.17 no mesmo aplicativo, com configurações iguais. Digitar texto sintético com sugestões pessoais ligadas/desligadas, aceitar palavras e expressões, editar o cursor e selecionar trechos, repetir espaços e pontuação, testar acentos e campos restritos/privados. Zerar e compartilhar o diagnóstico depois de cada rodada; comparar contagem e tempo de commitText e das três leituras, além de idade de soltura e tempo total da operação. Não somar métricas aninhadas como se fossem etapas independentes. A meta de zero perdas/duplicações em 1000 toques e p95 físico permanece pendente.

Próxima etapa: 0.8.18 (201), motor de sugestões, orçamento do executor, fila e entrega visual.
