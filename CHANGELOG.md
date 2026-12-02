## 0.1.0-beta.11 — compactação de telas e controle de feedback

### Alterações
- compactadas e reorganizadas as telas de ajustes mais longas;
- corrigida a repetição de “Memória de expressões” no Dicionário pessoal;
- adicionados controle de volume do som das teclas e seletor de intensidade de vibração;
- adicionado botão de teste para som e vibração;
- melhorada a rotina de som do teclado com `loadSoundEffects()` e volume configurável;
- refinada a tela Sobre com blocos de contato mais compactos.

### Validação real executada
- `python3 -B scripts/test-auditar-vero.py` → 3 testes aprovados.
- `python3 -B scripts/test-preparar-apks.py` → 13 testes aprovados.

### Pendências
- validar compilação Android;
- validar comportamento real do som das teclas em aparelho;
- validar interface final no dispositivo e no CI.
