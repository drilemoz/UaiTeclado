# Validação 0.3.3 (143)

Base: UaiTeclado-v0.3.2-source.zip (142). O índice contextual filtra candidatos que conflitam com acentos explícitos antes de decidir se deve recorrer às sugestões inferidas. A comparação considera a forma canônica e minúscula, preservando a grafia de saída. A ordem editorial, a janela de três palavras e a separação das evidências de autocorreção permanecem inalteradas. Acrescentados 22 contextos de três palavras (465 → 487), sem novos serviços, dependências ou coleta de dados.

Validação local: 51 testes Python aprovados; 17 verificações Kotlin isoladas executadas com WordForms, EditorialBigramIndex e ContextWords reais, incluindo catálogo completo, prefixos acentuados, maiúsculas, Unicode decomposto e regressões de ordenação. Dois novos métodos de teste JUnit incluídos; suíte Gradle pendente. Nenhum novo log de CI recebido.

Homologar no Android: digitar “não estou conseguindo ”, “preciso comprar uma ” e “estou esperando a res”; conferir sugestões e acentos, preservação da palavra digitada, comportamento após pontuação, campos privados e distinção entre sugestão e autocorreção. Medir precisão e latência antes de ampliar o modelo. A compilação Android, a suíte Gradle completa e a avaliação no dispositivo não foram executadas neste ambiente.
