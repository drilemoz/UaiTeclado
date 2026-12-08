# Validação 0.8.30 (build 213)

Base: ZIP 0.8.28 (build 211). Etapas 5 e 6 reunidas; não foi produzido um ZIP intermediário 0.8.29.

- 107 testes Kotlin direcionados executados no JVM local, incluindo seis novos casos em AdaptiveChoice0830Test; 107 aprovados, zero falhas. Runner local com interface JUnit mínima, não equivale à tarefa Gradle completa.
- 71 testes Python aprovados, 12 subtestes aprovados.
- Verificação de versão pelo script do projeto aprovada.
- Os testes cobrem reforço de escolhas, redução de alternativas de mesmo prefixo, isolamento de perfis, opção de aprendizado de siglas, confirmação de abreviações, restauração e prioridade de termos pessoais. As funções de correção automática preexistentes foram mantidas.
- Compilação Android, integração Compose/IME, execução completa da suíte Gradle e teste físico no Moto G60 não realizados neste ambiente.
- Preferência de siglas/abreviações desativada inicialmente. Ative em Dicionário pessoal > Aprender automaticamente. O histórico de usos de palavras começa em 1 para termos restaurados; contagens não incluem todas as digitações anteriores à adoção. O backup integrado fica para etapa 9.
