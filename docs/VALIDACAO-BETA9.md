# Validação beta.9 — Polimento da beta.8

## Implementado nesta rodada
- Ajustes visuais e estruturais nas telas internas de configuração.
- Correção de helper Compose em `SettingsScreens.kt` para reduzir risco de erro de compilação.
- Texto ampliado em Digitação explicando ausência de sugestões em alguns formulários.
- Script `preparar-dicionario.py` com mensagem controlada quando não há rede.

## Testes realizados
- `python3 -B scripts/test-auditar-vero.py` → OK.
- `python3 -B scripts/test-preparar-apks.py` → OK.
- `python3 -B scripts/preparar-dicionario.py` → sem rede neste ambiente; erro tratado e documentado.

## Pendente de homologação manual
1. Visual da tela Ajustes no aparelho.
2. Barra de atalhos acima das teclas.
3. Gestos da área de transferência.
4. Captura de tela liberada na tela Gemini.
5. Comportamento das sugestões em formulários reais.
