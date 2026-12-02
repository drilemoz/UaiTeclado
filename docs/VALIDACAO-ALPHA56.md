# Validação — alpha.56

Base alpha.55, código 55; entrega alpha.56, código 56.

## Alterações e decisões

- Base real: alpha.55 (código 55), nova alpha.56 (código 56). Atalho Colar conteúdo atual imediatamente após Gemini, antes de Emojis. Reutiliza ícone `ic_clip_paste`, mantém a altura da barra e a opção de área de transferência existente; funciona sem histórico e sem configuração Gemini. Prévia dos ajustes atualizada. O atalho aparece em campos textuais não privados; a ação revalida editor ativo, janela, visibilidade, privacidade e configuração. O painel original permanece disponível.
- `TypingController.pasteCurrent` e `UaiImeService.pasteCurrent` compartilham uma única solicitação nativa `performContextMenuAction(android.R.id.paste)` entre painel e atalho. Sem leitura explícita do clipboard pelo atalho, sem fallback para histórico, sem envio Gemini, sem tentativas automáticas de repetição. Limpa estado de aprendizado, cursor e desfazer da autocorreção antes/depois; invalida sugestões antigas. Se houver painel Gemini ou clipboard aberto, fecha-o e retorna ao teclado; a revisão/desfazer Gemini pendente é descartada. O editor hospedeiro controla colagem, seleção, formatos e resultado; retorno true não comprova inserção. Em rejeição explícita ou exceção, exibe aviso; clipboard vazio pode não produzir alteração mesmo com true. O histórico opcional mantém sua política anterior e não é necessário para a ação. Não há mudança de permissões.
- Seis regras ortográficas explícitas: ortogarfia, dicionairo, trasnferencia, apredizado, sugestoess, confgiuração. Respeitam os níveis/opções e proteções existentes. Sem alegação de ganho de precisão ou desempenho, sem novo modelo de linguagem ou mudanças no ranking.
- Testes locais: 263 métodos Kotlin/JVM aprovados (4 novos; adaptador JUnit por reflexão), 16 testes Python aprovados; 9 métodos dependentes de bibliotecas reais não executados. Sem Gradle/SDK, build Android, lint, CI desta versão, teste no aparelho, Gemini real ou benchmark. Consulte `docs/VALIDACAO-ALPHA56.md`. Beta.1 requer homologação e versionCode >=57.

## Evidências locais

- `kotlinc` JVM 17 com adaptador JUnit local reutilizado da alpha.55: `PASS=263 FAIL=0`. Excluídos `CoreConfigParserTest` e `SymSpellKtAdapterTest` (9 métodos). Três novos testes `TypingControllerTest`: despacho único e descarte do aprendizado pendente; rejeição/exceção sem repetir; invalidação do desfazer anterior. Um novo método `PortugueseRegressionTest`: seis erros novos, capitalização, opções e preservação. Testes simulados não validam InputConnection real nem interface Android.
- `python scripts/test-auditar-vero.py`: 3 aprovados; `python scripts/test-preparar-apks.py`: 13 aprovados.
- Nenhuma alteração de dependências, SDK 36/minSdk 26, applicationId, workflow, assinatura, Secrets, cinco APKs ou endereço institucional.
- Refatoração: 66 arquivos Kotlin de produção, 5816 linhas (antes 5792); serviço IME 499 linhas (antes 484). A política de reset da colagem foi centralizada no controlador; não foi criada nova classe nem nova configuração.

## Homologação em aparelho e CI

1. Confirmar workflow e lint da alpha.56 e CI das versões anteriores ainda pendentes; conferir APKs assinados e atualização.
2. Copiar texto enquanto teclado fechado, abrir campo compatível e pressionar Colar. Repetir com histórico desabilitado, Gemini desabilitado, texto selecionado, texto longo e clipboard vazio. Confirmar comportamento do editor e ausência de duplicação.
3. Conferir atalho em temas claro/escuro, telas estreitas, páginas numéricas/símbolos, campos de pesquisa e privados; testar TalkBack e opções de barra. A largura original de cada atalho (48dp) foi mantida; a barra com seis ícones deve ser homologada em telas estreitas.
4. Testar cancelamento de revisão Gemini ao colar, ausência de aprendizado de texto colado e atualização de sugestões. Confirmar que o histórico e painel antigo permanecem funcionando.
5. Validar autocorreção nova, aprendizado e privacidade, Gemini no ChatGPT com/sem anexos. Sem ganhos de desempenho ou precisão declarados; beta somente após homologação, código >=57.
