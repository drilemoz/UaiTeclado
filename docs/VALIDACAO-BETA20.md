# Validação beta.20

- Base beta.19 (77); beta.20 (78). Por solicitação expressa, todas as versões, inclusive alpha e beta, devem ser publicadas como Release normal. Removida somente a regra automática `--prerelease` da etapa de publicação; mantidos os cinco APKs, assinatura, secrets, SDK, validações, notas curtas e gatilhos existentes. Não converter releases antigas sem autorização.
- O atualizador já aceitava releases normais e pré-releases. Agora distingue versão mais nova publicada sem APK compatível e validável de ausência de atualização, indicando a versão encontrada. Se houver outra versão compatível, continua oferecendo-a. Preservados o limite de consultas, bloqueios HTTP, nomes de arquivos, digest obrigatório, verificação do APK e ordenação de versões. A causa exata da falha de descoberta da beta.19 no aparelho ainda não foi confirmada.
- Validação local: 11 testes Kotlin de UpdateCheckPolicy (incluindo três novos) com adaptador JUnit local; 21 testes Python. Execução simulada do bloco Bash de publicação com gh substituído por stub em três versões (alpha, beta, final), confirmando cinco nomes de APK sem --prerelease ou --draft. Sem compilação Android/Gradle, lint, teste de rede real ou publicação nesta sessão. Consulte docs/VALIDACAO-BETA20.md.

## Homologação pendente

1. Enviar o ZIP ao GitHub Manager e conferir workflow da branch main.
2. Confirmar release normal v0.1.0-beta.20 e os cinco APKs assinados.
3. Testar descoberta no GitHub Manager e no atualizador de uma versão anterior; instalar manualmente se necessário.
4. Caso persista falha, registrar mensagem, HTTP e versão instalada. A causa exata não foi reproduzida nesta sessão.
