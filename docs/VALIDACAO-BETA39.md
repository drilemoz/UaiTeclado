# Validação — 0.1.0-beta.39 (97)

Base: arquivo fonte beta.38. Identidade e assinatura de distribuição preservadas.

## Executado localmente

- 37 testes Python dos scripts de versão, identidade, APKs, municípios e Hunspell: aprovados.
- Verificador de versão: beta.39 (97), notas sincronizadas.
- `KeyTouchRulesTest`: seis métodos aprovados com kotlinc/JVM e adaptador mínimo das asserções JUnit, incluindo 1.000 ciclos simulados; não são eventos Android reais.
- Revisão das mudanças em `KeyboardPages`, `UaiImeService`, `TypingController`, `KeyboardViews` e `KeyboardFeedback`.

## Pendências para homologação

1. Executar GitHub Actions, testes Gradle e build das cinco variantes, confirmar assinatura.
2. Em aparelho, digitar rapidamente com dois polegares, alternar letras/maiúsculas/símbolos, testar toque longo de acentos e prévia, deslizar para fora e fechar o teclado durante toque.
3. Segurar Backspace, mover para fora da área e verificar interrupção; testar rotação, troca de editor e campos privados.
4. Testar sugestões ao digitar, mover cursor, mudar seleção e editar texto externamente; confirmar que resultados antigos não substituem texto errado. Verificar emojis rápidos ao variar contexto e uso de TalkBack.
5. Comparar beta.38 e beta.39 no mesmo aparelho e aplicativo: latência toque→texto e memória do processo IME. Não há números medidos de desempenho, nem APK compilado neste ambiente.

Próxima etapa planejada: beta.40, precisão da autocorreção e pontuação; corrigir regressões desta versão antes de ampliar regras.
