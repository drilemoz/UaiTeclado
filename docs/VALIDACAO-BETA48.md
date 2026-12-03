# Validação — 0.1.0-beta.48 (106)

Base beta.47 (105). Etapa 4 de 11.

## Arquitetura

- `TypingEditTransaction.kt`: extensão síncrona de EditorPort, sem tipos Android, com fechamento de lote em finally e quatro resultados explícitos. Recuperação tentada uma única vez quando indicada após rejeição explícita do commit; não repetir após exceção. A aceitação do editor não constitui prova de atomicidade.
- `TypingController.kt`: cinco caminhos usam a transação comum. Mantidos rastreamento do cursor, limites de leitura, aprendizado, regras de recuperação específicas, seleção e exclusão de campos privados. Colagem não passa pelo corretor. Nenhuma regra linguística ou preferência alterada.

## Validação local

- 147 métodos Kotlin/JVM isolados aprovados com kotlinc e adaptador mínimo de asserções JUnit (14 suites existentes e seis novos métodos em TypingEditTransactionTest). Inclui regressões de autocorreção, pontuação, seleção, desfazer, privacidade, aprendizado e recuperação após recusa.
- 37 testes Python aprovados; verificação de versão aprovada. Sem novas dependências. SDK 36, identidade, assinatura e workflow preservados.

## Homologação necessária

- Compilar no GitHub Actions, executar a suíte Gradle real e confirmar as cinco variantes release assinadas.
- Testar autocorreção, sugestões, pontuação, desfazer, colagem e editores que rejeitam operações. Medir latência e memória no aparelho.
- Não foi executada compilação integral Android nem teste instrumentado localmente.

Próxima etapa: beta.49, dados linguísticos.
