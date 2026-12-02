# Uai Teclado — 0.1.0-beta.11

Teclado Android da AL Sistemas com foco em digitação em português, correção local, dicionário pessoal, área de transferência opcional e integração experimental com Gemini.

## 0.1.0-beta.11 — compactação de telas e controle de feedback

### Ajustes principais
- compactação das telas de **Dicionário pessoal**, **Privacidade**, **Sons e vibração** e **Sobre**;
- correção da duplicação do bloco **Memória de expressões** no Dicionário pessoal;
- inclusão de **controle de volume** do som das teclas;
- inclusão de **níveis de vibração**: leve, padrão e firme;
- inclusão do botão **Testar resposta** para validar som e vibração nas configurações;
- reforço do clique sonoro com carregamento explícito dos efeitos de som do sistema;
- pequenos ajustes de rótulos e organização da tela **Sobre**.

### Validação executada nesta entrega
- `python3 -B scripts/test-auditar-vero.py` → **3 testes OK**.
- `python3 -B scripts/test-preparar-apks.py` → **13 testes OK**.

### Não validado localmente nesta entrega
- compilação Android/Gradle;
- testes Kotlin/JVM;
- lint Android;
- geração de APK;
- GitHub Actions.

Consulte também `docs/VALIDACAO-BETA11.md` e `CONTINUIDADE.md`.
