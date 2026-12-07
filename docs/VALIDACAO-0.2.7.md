# Validação 0.2.7 (136)

Base: UaiTeclado-v0.2.6-source.zip (135).

- 51 testes Python executados individualmente; 15 verificações Kotlin/JVM isoladas com GlideWords e WordForms reais; 33 XML analisados. Testes JUnit acrescentados, suíte Android não executada.
- Reconhecimento exato mantém a primeira grafia editorial. Aproximação aceita somente uma visita intermediária extra em trajetos de 5 a 32 caracteres, com assinatura candidata de pelo menos quatro letras e grafia única. Rejeita ambiguidades, preserva extremos. Não há tolerância geral a letras ausentes, substituições, trilha visual ou geometria avançada. Homologar falsos positivos e latência com vocabulário integral e gestos reais.
- Desativado por padrão; proteções de campos sensíveis e barra padrão da 0.2.6 preservadas. Workflow comparado byte a byte. SDK 36, minSdk 26 e assinatura preservados. Nenhum log novo; build Android e teste em aparelho pendentes.
