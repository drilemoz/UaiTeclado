# Validação 0.5.5 (160)

Base: UaiTeclado-v0.5.4-source.zip. Recuperação da última hipótese parcial após resultado final vazio, ausência de correspondência, silêncio ou encerramento solicitado (erro ou timeout). Hipóteses não confirmadas usam fluxo literal, sem Gemini ou comandos. A geração é invalidada antes do processamento para rejeitar callbacks atrasados. O texto parcial pode não corresponder exatamente à fala; não há recuperação sem hipótese. O modo Natural mantém o mecanismo existente de composição. Sem mudanças no catálogo de emojis ou nas preferências.

Validação local: 68 testes Python (scripts/test-*.py executados individualmente); 15 métodos e 67 asserções Kotlin dos três testes de regras de voz, executados isoladamente com substitutos mínimos do JUnit. A integração Android foi revisada estaticamente, mas o controlador e o serviço não foram compilados/testados no Android. Nenhum novo log de CI.

Homologar: ditado Natural, Corrigido e Inteligente; finalizar frase normalmente, parar com hipótese, parar sem hipótese; silêncio, resultado vazio e erro; confirmar que não duplica composição e não executa comando parcial; trocar campo durante reconhecimento e revisão; alternar pontuação; cancelar; confirmar retomada entre frases e limite da sessão. Repetir verificações de catálogo, captura e navegação descritas em VALIDACAO-0.5.4.md.
