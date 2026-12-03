# Validação beta.38 — emojis e interface

Base: 0.1.0-beta.37/95. Entrega: 0.1.0-beta.38/96.

## Executado localmente

- 37 testes Python dos seis scripts `test-*.py`: todos aprovados (auditoria VERO, avaliação Hunspell, identidade, preparação APKs e municípios, versão).
- `python -B scripts/verificar-versao.py`: versão/notas/Gradle coerentes.
- Compilação isolada de `EmojiCatalog.kt` com `kotlinc` e programa de verificação: 13 verificações aprovadas. Catálogo base: 416 entradas sem duplicatas; busca com/sem acento, múltiplas palavras, termos vazios/desconhecidos; tons de pele, sequência ZWJ, gênero, validação, contexto e limite de recentes.
- `EmojiCatalogTest.kt` contém testes JUnit para próxima execução do workflow; não foi executado por Gradle neste ambiente.

## Homologação necessária em Android

1. Instalar sobre beta.37 assinada com a mesma chave. Conferir identidade, chave Gemini e configurações mantidas.
2. Em teclado real, abrir painel, navegar categorias, buscar `coracao`, `cafe`, `bicicleta`, testar ausência de resultado e voltar com ABC. Confirmar que pesquisa não escreve no campo externo.
3. Toque longo em 👍 e 🧑‍💻; escolher variação, fixar, consultar recentes/favoritos/frequentes, reiniciar serviço. Confirmar fonte e legibilidade em versões Android distintas.
4. Em Aparência, ligar linha rápida e sugestões contextuais; digitar parabéns; desativar e limpar histórico. Verificar campos privados e numéricos; não devem oferecer painel.
5. Confirmar boas-vindas em instalação limpa, modo escuro, fonte grande, orientação horizontal, telas pequenas e tablet. Começar deve ter prioridade; Pix e apoio continuam opcionais.
6. Verificar diálogo de atualização com notas longas, download, pausa, retomada, ocultar, cancelar (confirmação), erro, instalação. Cancelamento deve interromper escritor antes de excluir e desativar download automático. Não interromper verificação criptográfica. Validar fluxo no GitHub Actions e instalação em aparelho.

## Decisões e limites

Sem dependências novas. Catálogo curado, não promete cobertura integral Unicode. Variações selecionadas; desenho dos glifos depende da fonte do sistema. Busca possui teclado interno compacto (não alterna o editor externo). Botão emoji mantido na barra de ferramentas ao lado do histórico para preservar distribuição QWERTY; GIFs e menu de toque longo no atalho ficam para uma próxima rodada. Toque longo nos emojis já funciona no código. Diálogos largos centrais em vez de bottom sheet, compartilhando uma implementação. Sugestões contextuais dependem da linha rápida e sugestões de digitação habilitadas; regras locais por palavra, não IA semântica. Nenhuma homologação de tela, Android build, APK ou CI realizada localmente: SDK/Gradle indisponíveis.
