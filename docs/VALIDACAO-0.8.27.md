# Validação 0.8.27 (build 210)

Base: UaiTeclado-v0.8.26-source.zip. Fila adaptativa 3/10 (30%).

## Implementação
- Expressões verificadas até 14 palavras, contexto aprendido até 8 e continuação até 8. Sugestão no começo pode apresentar as 14 palavras. Mantém o limite de 4.000 registros, contagem mínima 3, frequência, comprimento, recência e a seleção do contexto exato mais longo disponível. Não inventa a continuação juntando frases distintas. Mantém n-gramas curtos e somente o maior trecho adicional por fronteira. A janela de expressões cresce a 512 unidades UTF-16; a linguística permanece em 96. Não altera o modo de aprendizado de palavras desconhecidas, reservado à etapa 6.
- Preserva arquivo TSV existente, restauração de registros antigos e exportação portátil de expressões sem números ou marcadores sensíveis. Tamanho máximo de arquivo 8 MiB. Versões antigas não suportam registros longos. A memória local permanece opcional e sem criptografia adicional; não registra colagens e campos privados pelo fluxo existente. Os filtros de privacidade são heurísticos, não garantem que toda informação pessoal seja excluída.
- Menu de mais sugestões mostra as expressões da barra e opções adicionais em linhas múltiplas roláveis. Preserva os índices de escolha e a altura da barra. Inclui cem, juntos e canal no vocabulário complementar. Sem mudança de dependências, permissões, SDK, assinatura ou workflow.

## Executado
- 95 métodos Kotlin direcionados: compilados com kotlinc local e executados por runner JVM com asserções compatíveis com JUnit, sem Gradle/Android. Inclui quatro testes novos de frases longas, três expectativas atualizadas de continuação, testes anteriores de retenção, contexto, arquivo e pipeline. Todos aprovados. A primeira execução apontou três termos ausentes da base; inclusão dos termos corrigiu o cenário. 
- 71 testes Python dos scripts existentes: aprovados. Verificação dos metadados de versão: aprovada.

## Pendente
- Compilação Gradle/Android completa, suíte oficial integral, teste de interface e medição de latência no aparelho. A alteração de interface Android não foi compilada pelo runner Kotlin local. Confirmar a legibilidade e rolagem do menu em telas menores.
- Etapa 4: aprendizado por aplicativo.
