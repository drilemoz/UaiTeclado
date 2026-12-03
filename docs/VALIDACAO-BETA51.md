# Validação beta.51 — versionCode 109

Base: ZIP beta.50, versionCode 108. Refatoração limitada à interface Compose de configurações e navegação.

## Verificações executadas

- Todos os sete scripts `scripts/test-*.py`: 42 métodos aprovados. Cinco novos em `test-settings-components.py` conferem contrato estático de ações únicas, bloqueios, chaves, grupos, largura, insets e prévia. Executar manualmente com `python3 -B scripts/test-settings-components.py`; o workflow anterior permanece intacto.
- `python3 -B scripts/verificar-versao.py`: versão validada.
- Comparação binária com a beta.50: Gradle, workflow, Prefs, IME, UpdateTransfer e WritingSession inalterados. Implementação da prévia idêntica após extração.
- Nenhuma dependência, permissão ou funcionalidade nova. Sem remoção de arquivos originais.

## Decisões e limites

- Margens de 12 dp nas telas internas e máximo de 640 dp em telas largas. Os diálogos de boas-vindas e atualização não foram alterados nesta rodada. Rolagem reiniciada ao navegar, inclusive ao retornar; não preserva posição anterior por página.
- O interruptor mestre Gemini continua com seu cabeçalho e bloqueios específicos. Os controles comuns usam uma ação na linha e indicador interno sem callback próprio. Não foram alterados os estados de preferência nem os efeitos de persistência.
- O ambiente não possui Gradle/SDK Android; não houve compilação Kotlin/Compose, lint, teste instrumentado, benchmark ou validação visual. Os testes Python são verificações estáticas, não comprovam a acessibilidade real nem a correção de renderização.

## Checklist em aparelho

1. Confirmar build, lint e cinco APKs release no GitHub Actions.
2. Conferir tema claro/escuro, fonte ampliada, tela estreita e orientação horizontal; conteúdo não deve ficar atrás da barra de navegação ou do teclado.
3. Tocar no rótulo e no indicador de cada interruptor; verificar uma única alteração e persistência após reabrir. Conferir bloqueio de fluidez quando correção rápida estiver desligada e bloqueio mestre Gemini.
4. Selecionar tema, nível de autocorreção, escopo de tradução e modelo Gemini pela linha completa; verificar TalkBack e estado selecionado.
5. Navegar entre telas longas e confirmar início da rolagem; conferir prévia e ajustes de altura/fonte.
6. Conferir desativação de histórico e personalização de emojis, com os efeitos de limpeza anteriores.
7. Confirmar download automático, pausa, retomada, instalação e cancelamento, sem mudança de assinatura ou identidade.

Próxima etapa: beta.52 (110), revisão do sistema de atualização. RC permanece adiada até homologação.
