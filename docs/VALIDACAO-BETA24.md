# Validação beta.24 — Toques e barra de ferramentas

## 0.1.0-beta.24 — Área de toque ampliada e barra mais alta

- Base beta.23 (81), beta.24 (82). As margens de 2 dp em cada lateral e 3 dp em cima/baixo deixam de ser lacunas de toque entre teclas adjacentes: são recuos internos do fundo visual em células clicáveis contíguas. A altura visual padrão de 50 dp passa a ter célula de 56 dp. Mantidos os pesos das teclas, as cores, o raio visual, a altura e fonte personalizadas, as ações nativas, os toques prolongados, os acentos e o apagar contínuo. Os espaços externos e células numéricas sem caracteres continuam inertes. A divisão nativa de eventos de múltiplos dedos foi explicitada na raiz e fileiras/colunas de teclas. Não há inferência de letras vizinhas nem alteração de autocorreção.
- Barra de ferramentas: retângulos de 34 dp em vez de 28 dp; com recuos superior/inferior, 36 dp em vez de 30 dp. Margens horizontais entre atalhos incluídas em seus alvos de toque. Prévia acompanha as dimensões compartilhadas. Altura nominal padrão de 295 dp com sugestões e atalhos (antes 289), sem insets e padding externos. Ordem IA, AJUSTES, EMOJI, ÁREA, COLAR preservada.
- Validação efetiva local: 24 testes Kotlin de geometria, layout, atalhos e paleta com adaptador JUnit local (dois testes de geometria novos); 21 testes Python. Não executados Gradle Android, lint, CI, APK, teste de eventos físicos, teste visual ou medição de latência. A melhoria de toques perdidos ainda precisa ser verificada no aparelho. Nenhuma dependência nova; workflow e dicionários preservados. Consulte `docs/VALIDACAO-BETA24.md`.

## Roteiro de teste em aparelho (pendente)

- Digitar rapidamente em texto comum, alternar dedos, tocar nas bordas e entre as faces de letras adjacentes.
- Verificar que um toque insere apenas uma tecla, cancelar um toque, usar Shift/Caps, segurar letras para acentos e apagar repetidamente.
- Conferir teclado numérico em campo inteiro, decimal, telefone e senha; células vazias não devem inserir símbolos.
- Conferir altura dos atalhos, ordem, colagem e prévia, incluindo fonte e altura personalizadas.
- Medir latência e erros de entrada em aparelho antes de atribuir a causa de todas as travadas à geometria.

Os testes locais validam regras puras, não o despacho de MotionEvent nem a renderização Android. O efeito de divisão de eventos e os fundos com recuo ainda precisam de homologação no dispositivo. Não há novo motor ortográfico ou pontuação nesta rodada.
