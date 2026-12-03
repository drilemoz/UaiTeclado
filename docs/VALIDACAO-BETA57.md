# Validação — 0.1.0-beta.57 (115)

## Escopo

- Substituição das listas de seleção dos temas por componentes visuais mais amigáveis.
- Sem alterações no motor de digitação, no Gemini, no atualizador ou nos dados linguísticos.

## Alterações principais

- `SettingsScreens.kt`: tela de Aparência passa a usar seleção visual para tema do aplicativo e tema do teclado.
- `SettingsComponents.kt`: novos componentes compartilhados para chips de tema e cards com mini prévia do teclado.

## Verificações

- Versionamento sincronizado em `version.properties`: beta.57 / 115.
- Preferências anteriores preservadas.
- Nenhuma nova dependência adicionada.

## Pendências

- Compilação Android/Compose não executada neste ambiente.
- Testes visuais em aparelho pendentes.
- A tela `Conferir envio` com alerta vermelho não existe nesta base do teclado; portanto, não foi alterada nesta versão.
