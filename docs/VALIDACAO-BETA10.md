# Validação beta.10 — Correção do CI nº 50

## Evidência do log fornecido

Arquivo `UaiTeclado-Android-APK-Release-50-logs.zip`, etapa `build/8_Testes JVM (inclui SymSpellKt real).txt`, 02/12/2026 às 12:38:48 UTC. Compilação Debug Kotlin e Java concluídas, 298 testes executados, um reprovado: `ClipboardSwipeRulesTest.horizontalBothDirectionsAndThreshold`, linha 18. O teste antigo esperava exclusão em ambas as direções. Lint, assinatura e APKs não foram executados nessa rodada.

## Correção

- Ações explícitas: TOGGLE_PIN à direita, DELETE à esquerda, NONE em gestos insuficientes ou verticais. Seis testes cobrem a política, em substituição aos quatro anteriores. Não foram ignoradas as falhas nem desabilitado o teste no workflow.
- Revalidado o estado do painel antes de fixar/desafixar; texto escuro no fundo claro da indicação de fixação. Prévia de Ajustes alinhada à posição superior da barra no IME.
- Restaurado histórico de documentação da beta.7, com entradas beta.8 e beta.9; ZIP com projeto na raiz.

## Resultados locais desta entrega

- Kotlin/JVM: 291 aprovados, zero falhas, compilados com kotlinc e adaptador JUnit local; nove métodos dependentes de JSON/SymSpellKt reais não executados.
- Python: 3 testes de auditoria de versão e 13 de empacotamento aprovados.
- Esperados 300 métodos no próximo CI completo (não executado nesta sessão).
- Sem Gradle/SDK local, lint, APK, teste em aparelho ou validação do novo workflow remoto. Priorizar a execução real do CI e os gestos no aparelho.
