# Validação 0.8.23 (206) — fechamento após Buscar

Base: UaiTeclado-v0.8.22-20261208-175708-main.zip, commit ecd31ed131a447ac7e2b6dd6bf980d5115d1c91b. Relato no Moto G60 (Android 12): depois de digitar e pressionar Buscar, o teclado aparece no topo da tela de resultados do Mercado Livre. A imagem mostra a área do teclado acima do conteúdo, mas não comprova a causa da movimentação da janela.

## Alteração

Em UaiImeService.enterInternal, a ação explícita usa a conexão capturada antes do envio. Para IME_ACTION_SEARCH padrão, se performEditorAction retornar true, a sessão continuar visível e a conexão permanecer a mesma, solicita requestHideSelf(0). Não há timer, repetição de pesquisa, evento Enter adicional ou mudança manual de gravidade da janela. Ações personalizadas (mesmo com ID 3), ações recusadas, Enviar, Próximo, Anterior, Ir, OK e Enter multilinha continuam com o comportamento anterior. O retorno true indica que o editor aceitou a solicitação, não que a pesquisa terminou. ImeLifecycle expõe a sessão visível sem alterar a restrição de privacidade para captura do teclado.

A alteração é uma mitigação da permanência da janela durante a transição; a origem exata do deslocamento (incluindo possíveis interações com animações e insets do aplicativo hospedeiro) não foi reproduzida. Se persistir, coletar logcat do InputMethodManager, InputMethodService e WindowManager, sem conteúdo digitado, comparando com outro teclado.

## Testes efetivos

- Kotlin/JVM: 22 métodos das classes KeyboardLayoutRulesTest e ImeLifecycleTest executados com adaptador mínimo de JUnit e executor reflexivo; todos aprovados, incluindo as novas regressões. O teste local não executa o serviço Android.
- Sete scripts Python: 71 testes aprovados. Metadados sincronizados e verificados.
- Gradle/SDK Android não instalados neste ambiente; build APK, Lint, suíte JVM completa e teste físico pendentes. Workflow e assinatura existentes preservados.

## Homologação física

1. Atualizar pelo APK do workflow, preservando dados. Abrir Mercado Livre, tocar na busca, digitar, alternar ABC/123 e pressionar Buscar. Esperar resultados e fechamento do teclado sem salto para o topo. Repetir dez vezes.
2. Abrir novamente o campo de busca: teclado deve aparecer na parte inferior. Repetir em outros aplicativos de pesquisa.
3. Confirmar Enter multilinha, Enviar e Próximo, bem como busca recusada e ação personalizada. Verificar que a pesquisa não é duplicada. Testar modos completo, uma mão e flutuante.
4. Se o salto persistir, comparar com Gboard no mesmo aparelho e capturar logcat de janelas/insets para isolar a causa antes de modificar o posicionamento da janela IME.
