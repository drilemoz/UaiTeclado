# Validação 0.4.2 (149)

Base: UaiTeclado-v0.4.1-source.zip (148). A regra de auto-size das teclas reais agora é compartilhada com a prévia; antes, rótulos com mais de um caractere não passavam pela regra geral. Limites de 9 sp ao tamanho configurado, com máximo mínimo de 10 sp, e uma linha. Enter mantém seus limites específicos. Não altera geometria, pesos, margens nem área de toque.

Os popups de acentos, emoticons rápidos, pontuação e cursor usam um HorizontalScrollView e largura máxima da janela visível (menos 8 dp), com fallback à largura da tela. O conteúdo permanece acessível por rolagem quando excede a largura. A posição é centralizada em relação à tecla e o Android ajusta o popup à janela. A captura e a grade de emojis da 0.4.1 permanecem intactas.

Executados 60 testes Python (sete scripts, dois testes estáticos novos), 55 verificações Kotlin isoladas (sete novas regras de tamanho e 48 combinações de alinhamento numérico), análise de 37 XML e validação dos metadados. Dois testes JUnit adicionados, ainda não executados pelo Gradle. Sem SDK Android e Gradle no ambiente; sem novo log de CI. Não há medição de latência ou garantia de que todos os glifos cabem com escala extrema de fonte.

Homologar letras, ABC, 123, símbolos, espaço, Enter e acentos nos modos normal, uma mão, flutuante e paisagem. Testar toque prolongado em teclas nas bordas e rolagem dos popups estreitos, inserção do símbolo completo e cancelamento. Repetir testes de captura e emoticons de docs/VALIDACAO-0.4.1.md. Confirmar compilação, lint e cinco APKs. Próxima etapa: 0.4.3 — personalização avançada da barra, condicionada às correções de CI e homologação.
