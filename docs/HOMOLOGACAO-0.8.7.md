# Homologação complementar — 0.8.7 (190)

Estado: preparação concluída; execução Android pendente. Este documento complementa HOMOLOGACAO-0.7.0.md e HOMOLOGACAO-0.8.0.md. Usar APKs assinados pelo workflow existente e dados sintéticos, nunca credenciais reais. Registrar resultados observados, não inferir aprovação a partir dos testes JVM.

## Portões de entrega

1. Rodar Gerar APK (Android APK Release) com SDK 36, corpus e municípios preparados pelo CI, `:app:testDebugUnitTest`, `:app:lintRelease`, `:app:assembleRelease`; verificar as cinco variantes, identidade, assinatura e versão 0.8.7/190. Guardar logs e hashes.
2. Atualizar por cima de 0.8.6 no aparelho (mesma assinatura). Conferir preferências, atalhos, clipboard, temas, dicionário, aprendizado e histórico; não limpar dados sem backup voluntário.
3. Rodar a matriz anterior e esta extensão. Não aprovar release para uso definitivo com falha de privacidade, edição incorreta, travamento ou perda de dados.

| Área | Procedimento | Resultado esperado (pendente) |
|---|---|---|
| Previsão | Sem internet, digitar `eu deveria comprar `, `não consigo viajar ` | Sugestões editoriais; até 3 na barra e 13 no total |
| Gramática | `eles não tem`, `quando eu poder sair`, `vou à pé`, frases válidas e crase facultativa | Escolhas manuais; não forçar correções ambíguas; Apagar desfaz edição |
| Memória | Treinar frases comuns três vezes, abrir menu expandido, escolher uma expressão pessoal | Reforçar escolha elegível, reduzir apenas alternativas da barra elegíveis; respeitar opt-in |
| Portabilidade | Exportar/importar arquivo sintético, arquivo vazio, inválido, duplicado, truncado e excedente; cancelar diálogo | Dados inválidos não substituem memória; backup antigo independente; importação não ativa aprendizagem |
| Privacidade | Testar senha sintética, campo numérico, busca e endereço; alternar opção de aprendizado | Respeitar políticas existentes; arquivo de expressão sem criptografia, não compartilhar indiscriminadamente |
| Toques | Ativar perfil, confirmar erros entre vizinhas, fechar/reabrir processo, alternar tamanho/orientação, desligar e limpar | Persistência opcional de pares; nenhuma troca automática de tecla; nova evidência física necessária |
| Ranking | Frases/palavras pessoais competem com sugestões editoriais; correção aproximada oculta | Opções equilibradas; alternativa oculta não vira correção automática |
| Sessão | Digitar rapidamente, trocar app/campo, voltar ao mesmo prefixo, abrir menu e cancelar | Nenhuma escolha/evidência da sessão cancelada; recomputação com contexto atual |
| Memória/CPU | Abrir teclado a frio/quente, repetir consulta, alternar apps 100 vezes | Sem regressão perceptível ou retenção anormal; medir e documentar |
| Fumaça | Voz, emojis, captura, clipboard, temas, tradução, IA, atualização, deslize, modo flutuante/uma mão | Sem regressões das funções anteriores |

## Registro comparável de desempenho

Comparar 0.8.0, 0.8.6 e 0.8.7 no mesmo aparelho, ABI, corpus, preferências, temperatura e carga comparáveis. Fazer pelo menos cinco rodadas por versão, separar carregamento frio/quente, aprendizagem habilitada/desabilitada; usar sequência sintética idêntica. Registrar mediana e dispersão, latência p50/p95 e condições. Coletar `adb shell dumpsys meminfo alsistemas.uaiteclado`, perfil de CPU/heap pelo Android Studio, contagem de GC e memória após alternar apps, consumo de bateria em janela controlada. Não confundir objetos String distintos ou microssegundos JVM com RAM/latência totais. Não afirmar ausência de vazamentos sem perfil de retenção.

Campos de registro: versão/ABI, aparelho/Android, hash APK, caso, configuração, resultado esperado/observado, passou/falhou, log ou captura sem informações privadas. Para precisão linguística, amostrar frases válidas e erros reais anonimizados; registrar falsos positivos, sugestões aceitas e correções indevidas. A meta de 5.135 contextos é quantitativa, não uma métrica de acurácia.
