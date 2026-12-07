# Validação 0.2.1 (130)

Base: UaiTeclado-v0.2.0-source.zip (129).

- 51 testes Python aprovados (execução direta dos sete scripts de teste).
- Cinco métodos de VoiceTextRulesTest executados isoladamente com kotlinc e substituto mínimo de Assert/Test do JUnit; incluem quatro novos casos de pontuação.
- Metadados e XML validados; workflow comparado byte a byte.
- Revisão estática do encerramento do ditado; comportamento do controlador ainda não testado no Android.
- Sem logs de compilação fornecidos e sem SDK/Gradle disponível. Build, lint, suíte Gradle, APKs assinados e homologação no aparelho pendentes.
- Decisão: comando explícito substitui sinais imediatamente anteriores no mesmo segmento; não altera pontuação em segmentos já confirmados nem antes de quebras de linha.
