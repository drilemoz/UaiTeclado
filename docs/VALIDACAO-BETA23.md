# Validação beta.23

- 20 testes Kotlin executados com kotlinc e adaptador JUnit local: KeyboardLayoutRulesTest (10), KeyboardToolbarStateTest (4), KeyboardGeometryTest (6). Cinco testes novos abrangem os 20 casos de tipo de campo/flags, todos os caracteres autorizados, alinhamento decimal, zero central, quatro linhas e ordem dos atalhos.
- 21 testes Python: scripts/test-auditar-vero.py (3), scripts/test-preparar-apks.py (13), scripts/test-preparar-municipios.py (5).
- Pendentes: compilação Android, lint, CI, inspeção visual em diferentes larguras, toque e repetição do Apagar, ação OK contextual, colagem e proteção de campos sensíveis em dispositivo real. Não houve execução Android neste ambiente.
- O numérico de campos inteiros não oferece vírgula/ponto se o editor não autoriza decimais. Mantidos os símbolos de telefone/data/hora; alguns são distribuídos em botões menores na coluna lateral.
