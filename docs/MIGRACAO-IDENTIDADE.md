# Migração de identidade Android — beta.37

| Item | Valor vigente |
| --- | --- |
| Nome público | Uai Teclado |
| applicationId e namespace | `alsistemas.uaiteclado` |
| Pacote do Core interno | `alsistemas.core` |
| Activity | `alsistemas.uaiteclado.MainActivity` |
| Serviço IME | `alsistemas.uaiteclado.UaiImeService` |
| Job do Core | `alsistemas.core.CoreRefreshJob` |
| Autoridade FileProvider | `alsistemas.uaiteclado.updates` |
| Versão / versionCode | `0.1.0-beta.37` / `95` |
| Repositório | `drilemoz/UaiTeclado` |

O identificador anterior, `com.alsistemas.uaiteclado`, é histórico. O Android considera a nova identidade outro aplicativo, mesmo quando a assinatura é a mesma. Não há compartilhamento nem migração de dados. O pacote Kotlin interno anterior do Core também foi substituído.

## Instalação

1. Baixar manualmente o APK beta.37 no GitHub Release após o workflow concluir. A versão universal é `UaiTeclado-v0.1.0-beta.37.apk`; existem ainda quatro variantes ABI.
2. Instalar, abrir, habilitar o novo teclado nos ajustes Android e selecioná-lo como método de entrada. Se as duas instalações estiverem presentes, poderão ter o mesmo nome público.
3. Configurar novamente temas, preferências, chave Gemini e demais opções. Consentimento e dados locais começam do zero. A instalação anterior pode ser removida quando o novo IME estiver funcionando; removê-la apaga seus dados locais.
4. Nas próximas versões com a mesma identidade e assinatura, o atualizador normal continua aplicável. Não desativar validação de pacote, versão ou assinatura para atravessar a migração.

## Publicação e integração

- Manter a chave de assinatura existente e os quatro Secrets; não recriar a assinatura.
- Alterar versão e código somente em `version.properties`, atualizar a primeira linha e conteúdo de `app/src/main/assets/alsistemas/release-notes.txt`, README, CHANGELOG e CONTINUIDADE. Não duplicar valores literais no Gradle.
- O empacotador verifica a identidade nos metadados AGP, versão, cinco variantes e dicionário. O workflow verifica as assinaturas antes de publicar um Release normal.
- Qualquer catálogo externo ou comunicado dirigido ao teclado deve usar `alsistemas.uaiteclado`. A configuração local do Core já usa o novo ID; sistemas externos não foram alterados nesta entrega.
- As fontes Kotlin estão em `app/src/main/java/alsistemas/`, os testes em `app/src/test/java/alsistemas/`; o manifesto usa o novo Core e as configurações do IME apontam para a nova Activity. `FileProvider` usa `${applicationId}.updates` e o atualizador usa o pacote efetivo do contexto.
