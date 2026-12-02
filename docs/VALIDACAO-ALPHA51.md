# Validação — alpha.51 de transição para beta

Base: 0.1.0-alpha.50, versionCode 50. Entrega: 0.1.0-alpha.51, versionCode 51. Nenhuma beta foi publicada nesta rodada.

## CI conhecido e resultados desta entrega

- Alpha.50: [workflow nº 38](https://github.com/drilemoz/UaiTeclado/actions/runs/46803053700), commit `3855def`, 02/12/2026, status success, duração 3m05s. Consulta das etapas do job `143194085831` confirma testes de scripts, SDK, dicionário, testes JVM com dependências reais, assinatura, lint/assemble, validação e publicação. [Release alpha.50](https://github.com/drilemoz/UaiTeclado/releases/tag/v0.1.0-alpha.50). Não foram inspecionados os logs internos completos, nem os binários/certificados individualmente. Aviso de Gradle 8.13 desatualizado não é falha. Mantida a versão de Gradle do projeto.
- Alpha.51: nova compilação Kotlin 1.9.0 com alvo JVM 17, execução em OpenJDK 21.0.12, usando adaptador local de `org.junit.Test`/`Assert` e reflexão (não Gradle). 230 métodos aprovados, zero falhas na reexecução integral; 8 novos. Foram compilados os arquivos de produção independentes de Android, `CorePolicy` e `ReleaseVersion`; excluídos `CoreConfigParserTest` e `SymSpellKtAdapterTest` (9 métodos). O primeiro teste do comparador revelou grupos de captura ausentes, corrigidos. O adaptador não substitui JUnit/Gradle reais.
- 16 métodos Python aprovados: 3 auditoria VERO, 13 distribuição (incluindo três novos métodos). Fixtures ZIP sintéticos, não APKs instaláveis. Um erro inicial no helper do fixture foi corrigido antes do teste final.
- YAML, Bash de nove etapas, 8 casos de versão e 4 casos de classificação prerelease usando as expressões reais do workflow, XML/JSON e integridade ZIP verificados. Sem alteração de manifesto, dependências, assinatura ou SDK. Não foi testada a integração das classes Android modificadas. Não há SDK/Gradle neste ambiente, APK alpha.51, lint real desta versão, aparelho ou chamada Gemini. Não medido desempenho.

## Migração

Mesma base: alpha < beta < final; números crescem numericamente, não lexicograficamente. A base numérica prevalece sobre o estágio. Política de descoberta mantém consulta de pré-releases, inclusive alpha e beta; não há novo seletor de canal. Formato limitado a 1–4 dígitos por componente da base e 1–6 na sequência alpha/beta. A alpha.50 precisa atualizar primeiro para alpha.51 para reconhecer beta automaticamente. A versão beta.1 deve ter versionCode pelo menos 52, sempre maior que a última distribuição. A comparação semântica não substitui a validação do versionCode real do APK e assinatura. Cinco APKs, nomes anteriores e flags prerelease mantidos; versão final não recebe a flag. O ordinal do Core é interno e calculado do texto da versão, não um código Android.

## Critérios obrigatórios antes de promover beta

Use textos sintéticos, não dados confidenciais. Registre aparelho, Android, aplicativo hospedeiro, versão, resultado observado e evidência sem credenciais. Todos os itens abaixo permanecem pendentes para alpha.51.

| Cenário | Resultado esperado |
|---|---|
| CI alpha.51 | Testes Gradle com bibliotecas reais, lint, assembleRelease, cinco APKs verificados e publicação sem erro |
| Atualização alpha.50 → alpha.51 | Mantém configurações, pacote e certificado; versionCode 51 |
| Atualização alpha.51 → beta.1; beta.1 → beta.2 → final | Descoberta, notas corretas, ABI, digest, certificado e instalação; rejeitar versão/código inferior |
| ChatGPT sem anexo | Corrigir `Eu nao tenho duvida.`; tocar Substituir; verificar frase, cursor, retorno ao teclado, Desfazer |
| ChatGPT com anexo sintético | Revisar texto sem alterar anexo, posição ou outros elementos; confirmar no app real |
| Seleção manual, outro editor | Somente alvo escolhido é enviado e alterado; preservar conteúdo adjacente e desfazer |
| Editor com estado de seleção atrasado | Aceitar somente quando a segunda leitura é integralmente confirmada; nenhuma repetição de commit |
| Campo modificado durante revisão | Resultado anterior somente para cópia autorizada, nunca aplicar em novo alvo |
| Editor privado, consentimento revogado, IA desativada | Não enviar texto; bloquear cópia de resultado invalidado; motor offline independente |
| Gemini offline, 429, chave inválida, cancelar | Mensagens claras, sem envio/reaplicação automáticos |
| Autocorreção offline | Testar `nao`, `tambem`, `voce`, pontuação, ambiguidade, desfazer, dicionário e frequência |
| Clipboard | Histórico opcional, sensível, oculto/desconhecido, TTL, pins, 100 mil UTF-16 e exclusão/desfazer |
| Layout e Android 8–16 | QWERTY/números/emoji/Enter, temas, campos numéricos/senha, insets, acessibilidade, painel compacto |
| Atualizador | Pausar, retomar, interromper rede, reabrir, validar e instalar após confirmação |
| Desempenho | Medir no aparelho (RAM, abertura, latência), sem extrapolar JVM |

O marcador U+FFFC pode representar conteúdo não textual em alguns editores. O tratamento implementado preserva o marcador em simulações; não demonstra como ChatGPT representa anexos nem garante sua preservação em todas as implementações. Nenhuma proteção de snapshot foi removida. Se a substituição falhar, coletar evidência da etapa que falhou sem registrar conteúdo ou chaves; manter opção de cópia e investigar antes de beta.
