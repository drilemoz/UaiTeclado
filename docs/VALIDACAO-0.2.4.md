# Validação 0.2.4 (133)

Base: UaiTeclado-v0.2.3-source.zip (132).

- 51 testes Python aprovados, 14 verificações Kotlin isoladas de geometria e preferências, 33 XML válidos. Teste JUnit acrescentado (Gradle pendente).
- Flutuante experimental limitado à área reservada pelo Android: largura 75–95%, padrão 85%, deslocamento vertical 64 dp, posição e largura persistentes. Alça centraliza ao toque; arraste altera posição; botões alteram largura e restauram teclado completo. Não é overlay sobre a tela e o espaço vazio continua reservado à IME.
- Painéis especiais e telas estreitas/baixas retornam ao tamanho completo. Homologar gesto, rotação, insets, campos de senha, teclado numérico, sugestões, deslizamento, troca de campo, configurações e cliques em todos os controles; conferir espaço vertical em aparelhos pequenos.
- Não há logs de compilação; SDK, Gradle, lint, APK e testes reais não executados neste ambiente. Nenhuma medição de desempenho.
