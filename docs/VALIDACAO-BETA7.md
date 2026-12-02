# Validação beta.7 — Memória de expressões

Base: beta.6. VersionCode 65.

## Testes executados

- Kotlin 1.9.0, JVM target 17, adaptador local JUnit, runner por reflexão: PASS=289 FAIL=0. Nove novos métodos: cinco em PhraseMemoryTest e quatro em TypingControllerTest. Inclui treino realista em editor simulado da frase de 300 caracteres, sugestões numéricas e compostas, revalidação, exclusão, persistência lógica, correção de acento, seleção, colagem e bloqueio por configuração. Excluídos os nove métodos dependentes de JSON/SymSpellKt reais.
- Python: 3 testes de auditoria VERO e 13 testes de empacotamento aprovados.

## Homologação ainda necessária

1. Ativar Aprender frases recorrentes em Ajustes > Dicionário pessoal > Memória de expressões. A opção é independente e desligada por padrão.
2. Em outro aplicativo, digitar três vezes a frase “Uma descrição de 300 caracteres pro GitHub sem falar tecnologia”, finalizando com espaço ou Enter. Verificar sugestão de “300 caracteres pro” e de “sem falar tecnologia”. Se a autocorreção mudar a grafia, a memória pode aprender o texto confirmado em vez do original. Não há importação retrospectiva.
3. Testar digitação rápida, seleção, retrocesso, troca de campo, app, teclado e painel, teclas numéricas, acentuação e sugestões compostas em tela estreita. A barra mantém altura; pode truncar texto comprido. Não há barra na página numérica.
4. Testar exclusão individual, limpeza, pausa, persistência após reinício, campos bloqueados e clipboard. Os registros locais incluem texto real; filtros não detectam todos os segredos.
5. Confirmar CI, build Android, lint, assinatura e cinco APKs. Testar atualização e Gemini separadamente.

Sem compilação Android, lint, teste real de IME, Gemini, persistência Android, assinatura, APK ou medição de desempenho.
