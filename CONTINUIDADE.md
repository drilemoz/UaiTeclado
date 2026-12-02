## 0.1.0-beta.11 — compactação de telas e controle de feedback

### O que foi feito
- telas de configurações ficaram mais enxutas, principalmente **Privacidade**, **Sobre** e **Dicionário pessoal**;
- removida a duplicação do painel **Memória de expressões**;
- adicionados:
  - volume do som das teclas;
  - intensidade da vibração;
  - botão para testar o retorno tátil/sonoro;
- o clique do teclado agora tenta carregar os efeitos sonoros do sistema antes de tocar;
- a tela **Sobre** recebeu organização mais compacta para contato e links.

### Arquivos mais relevantes
- `app/src/main/java/com/alsistemas/uaiteclado/SettingsScreens.kt`
- `app/src/main/java/com/alsistemas/uaiteclado/KeyboardFeedback.kt`
- `app/src/main/java/com/alsistemas/uaiteclado/PersonalDictionarySettings.kt`
- `app/src/main/java/com/alsistemas/uaiteclado/PersonalFrequencySettings.kt`
- `app/src/main/java/com/alsistemas/uaiteclado/PhraseMemorySettings.kt`
- `app/src/main/java/com/alsistemas/core/CoreUi.kt`

### Validação executada nesta continuidade
- `python3 -B scripts/test-auditar-vero.py` → OK.
- `python3 -B scripts/test-preparar-apks.py` → OK.

### Pontos para a próxima versão
1. validar em aparelho se o **som das teclas** passou a funcionar melhor;
2. se necessário, criar um controle ainda mais fino de vibração por duração/intensidade, respeitando os limites do Android;
3. testar visualmente se a compactação ficou confortável em telas pequenas;
4. rodar CI/Gradle real antes de avançar muito mais.

### Base atual
- **Versão:** `0.1.0-beta.11`
- **versionCode:** `69`
- **applicationId / namespace:** `com.alsistemas.uaiteclado`

Continue a partir deste ZIP, sem recriar o projeto.
