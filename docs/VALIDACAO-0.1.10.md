# Validação 0.1.10 (128)

Base: UaiTeclado-v0.1.9-source.zip. SDK 36, minSdk 26, assinatura, workflow e dependências mantidos.

## Executado
- 51 testes Python (sete scripts executados individualmente), aprovados.
- 6 verificações Kotlin/JVM isoladas de limite do raio e altura do painel, aprovadas. Teste JUnit de raio adicionado; suíte Gradle não executada.
- Verificação dos metadados, comparação do workflow, leitura XML e integridade ZIP.

## Pendente
- CI: Gradle, lint, testes JVM e geração dos cinco APKs. SDK Android/Gradle indisponíveis neste ambiente.
- Aparelho: testar raio 0, 6 e 16 dp, restauração dos tamanhos, persistência após reiniciar, temas, números, símbolos, Enter, Shift, toque nas margens e prévia.
- Confirmar sugestões, ditado, Gemini, acessibilidade e campos protegidos. Medir memória e latência antes/depois; não há resultado quantitativo de desempenho.
- A otimização é pontual (prévia e faixa de sugestões), não uma revisão de inicialização ou do motor de dicionário.
