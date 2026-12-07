# Validação 0.5.6 (161)

Base: UaiTeclado-v0.5.5-source.zip (160). Dois controles de espaçamento visual independentes, mantendo geometria dos alvos de toque e alturas totais. Padrões 4/6 dp entre faces, limites 0–8/0–10 dp, inclusive na prévia e no reset. Sem alterações de catálogo, ditado, tema de cores ou barra.

Validação local: 69 testes Python; 20 métodos Kotlin e 194 asserções (KeyboardGeometryTest e ImePreferencePolicyTest, executados com substitutos mínimos do JUnit). Integração Android revisada estaticamente; SDK/Gradle indisponíveis neste ambiente. Sem log novo de CI.

Homologar: ajustar cada slider para mínimo e máximo em Aparência; conferir prévia e teclado real, reiniciar, restaurar padrões. Verificar teclas pequenas e espaço, Enter, apagar, teclado numérico com ações que abrangem várias linhas, modo de uma mão e flutuante, gestos e toques entre faces; alternar tema e testar fonte grande. Confirmar que altura total e áreas de toque não mudam ao alterar apenas espaçamento. Repetir testes de captura, catálogo e ditado da versão anterior. Margens maiores podem reduzir espaço visual de rótulos em telas estreitas.
