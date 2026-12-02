# Validação beta.3

## Testes executados
- `python3 -B scripts/test-auditar-vero.py`: 3 aprovados.
- `python3 -B scripts/test-preparar-apks.py`: 13 aprovados.
- Compilação das fontes Kotlin puras e testes JVM com `kotlinc`, alvo JVM 17, adaptador JUnit Java local temporário (asserções e anotação) e runner por reflexão: PASS=280 FAIL=0. Inclui os 3 novos métodos de KeyboardGeometryTest: altura sem sugestões, altura em pixels com sugestões e espaçamento compacto. Não executados CoreConfigParserTest e SymSpellKtAdapterTest (9 métodos, dependências reais não disponíveis). Não é execução Gradle/JUnit oficial nem build Android.
- Consulta do GitHub: commit da beta.2 `6470ccadbf5d924ac117323fc68ceebea287edfe`, status combinado sem registros. Não comprova compilação.
- Revisão estática: ordem da toolbar antes dos painéis e das teclas; cor e geometria compartilhadas; feedback sem chamada direta a Vibrator; altura calculada com margem em pixels; preferência de som/vibração preservada. XML e JSON verificados sintaticamente, ZIP comparado com a base e integridade conferida.

## Homologação pendente
- Build e lint Android, testes Gradle reais, assinatura e cinco APKs; atualização beta.2 → beta.3.
- Aparelho: conferir largura, margens, pressão, toque rápido, sugestões, toolbar e painéis, números, acentos, emojis, acessibilidade e orientação da tela. Nenhuma comparação visual renderizada em Android realizada.
- Haptics: testar vibração ligada/desligada, configuração global, longo toque, som opcional e intensidade percebida. Nenhuma duração, amplitude ou melhoria de latência foi medida.
- Gemini no ChatGPT, substituição com/sem anexos, clipboard, privacidade, aprendizado e desfazer. Sem chamada real Gemini ou teste Android.
- Não distribuir como estável enquanto as pendências essenciais não forem homologadas.
