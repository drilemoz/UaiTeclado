# Validação beta.53 — versionCode 111

## Alterações
- `UpdateArtifactStore` separa streaming, arquivos e hash; mantém os caminhos existentes em `filesDir/updates` e os metadados `update_transfer`.
- Pausa durante a conexão ou a primeira leitura e falha antes de receber dados preservam o parcial anterior. Escrita sincronizada ao fechar inclusive em erro. Pausa cooperativa: não é interrupção instantânea da conexão.
- Resposta 206 exige intervalo exato; 200 reinicia quando chegam dados. `Content-Length`, quando presente, deve ser válido e exato; codificação deve ser ausente ou identity. O tamanho esperado limita a escrita.
- Remoção tenta os dois arquivos e informa falha. Exclusão dos metadados verificada; se o instalador falhar ao abrir após validação, mantém READY. SHA-256, verificação de assinatura, identidade, versão e autorização Android preservadas.

## Testes locais
- 15 métodos Kotlin/JVM em `TransferRulesTest` e `UpdateArtifactStoreTest`, compilados com kotlinc e executados com adaptador mínimo de JUnit: 5 anteriores e 10 novos. Incluem retomada, reinício, pausa antes e durante primeira leitura, erro de rede simulado, offset incorreto, limite de tamanho, SHA-256, exclusão incompleta e cabeçalhos.
- 42 testes Python dos sete scripts e verificação de versionamento.
- Sem Android SDK/Gradle local: não foi compilado o APK nem executado teste de rede real, assinatura Android, Compose ou instalação no dispositivo.

## Homologação necessária
1. Baixar release real; pausar durante conexão, durante leitura e perto de 100%; conferir retomada com HTTP 206 e 200.
2. Reiniciar o processo e conferir retomada; simular queda de conexão e pouco espaço.
3. Cancelar e conferir remoção; verificar mensagens de erro; testar falha de abertura do instalador e nova tentativa.
4. Confirmar SHA-256, identidade alsistemas.uaiteclado, assinatura permanente e versionCode crescente; conferir publicação dos cinco APKs release.
5. Testar no aparelho os temas da beta.52 e as regressões das versões anteriores.

Próxima etapa: beta.54 (112), concorrência e memória. RC permanece adiada até homologação.
