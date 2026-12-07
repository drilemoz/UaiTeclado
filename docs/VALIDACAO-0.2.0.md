# Validação 0.2.0 (129)

Base: UaiTeclado-v0.1.10-source.zip (128).

## Executado
- 51 testes Python existentes, aprovados.
- Metadados sincronizados e validados; XML analisados e workflow comparado byte a byte.
- Revisão estática das alterações no controlador e serviço de ditado. Não equivale a teste de integração.

## Pendente
- Compilação Android, lint, suíte JVM Gradle, cinco APKs assinados e teste real.
- Testar resultados parciais vazios/repetidos, troca de campo durante ditado/revisão Gemini, parar e cancelar, reinício entre frases, alteração de comandos, perda de permissão e encerramento do serviço.
- Conferir se o editor mantém a mesma instância de InputConnection durante uma sessão; a proteção é conservadora e pode encerrar o ditado em implementações que trocam a instância.
- Medir memória e latência; o filtro de intensidade de 3 pontos percentuais é uma decisão de implementação, não um ganho comprovado.
- Homologar as versões anteriores antes de declarar estabilidade de produção.
