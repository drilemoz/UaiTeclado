# Validação 0.2.2 (131)

Base: UaiTeclado-v0.2.1-source.zip (130).

- 51 testes Python aprovados; 12 verificações Kotlin isoladas de assinatura, decodificação, espaçamento, colisões e captura de letras.
- Metadados, XML e workflow validados. Testes JUnit adicionados; suíte Gradle e compilação Android não executadas.
- Deslizamento experimental desligado por padrão. Usa sequência exata dos centros de teclas e vocabulário editorial; palavras com letras repetidas ou acentos podem compartilhar trajetos. Colisões resolvidas pela ordem editorial, sem ranking contextual. Não há trilha visual nem aproximação de trajetos.
- Homologar no aparelho: ativar em Digitação e sugestões; testar casa, não, pássaro, trajetos desconhecidos, toques, acentos, troca de campo, cursor, senhas, multitoque e ditado. Desativar e confirmar comportamento anterior. A precisão de captura dos eventos de toque não foi medida.
- Sem logs de compilação recebidos; SDK/Gradle indisponíveis no ambiente. Build, lint, APKs e teste real pendentes.
