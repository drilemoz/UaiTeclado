# Validação 0.5.7 (162)

Base: UaiTeclado-v0.5.6-source.zip (161). Diagnóstico agregado do ditado por sessão e aproveitamento de hipótese parcial no timeout de 60 s. Nenhum dado textual ou áudio entra no relatório.

Validação local: 70 testes Python; 9 métodos Kotlin e 39 asserções (KeyboardDiagnosticsTest e VoiceRetryPolicyTest, executados com substitutos mínimos do JUnit). Integração Android revisada estaticamente; SDK/Gradle indisponíveis neste ambiente. Sem log novo de CI.

Homologar no aparelho: abrir Ajustes → Diagnóstico, zerar, iniciar ditado, parar, testar falha de rede e alternância de reconhecedor local. Verificar contadores de sessão, erro, reconexão e fallback quando aplicável. Simular ausência de callback definitivo após resultado parcial por 60 s, verificar que o texto não duplica, que comandos não são executados e que o reconhecimento prossegue sem exceder cinco minutos; testar ausência de hipótese. Simular ausência de callback após Parar (5 s). Zerar durante sessão e confirmar que eventos restantes dessa sessão não entram no relatório; iniciar outra sessão e conferir contagem. Testar troca de editor, campos privados, captura, catálogo e aparência. Contadores agregados não distinguem causas específicas nem substituem os logs do Android; não medem tempo de fala ou precisão.
