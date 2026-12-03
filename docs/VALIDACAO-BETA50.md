# Validação beta.50 (108)

Base: beta.49 (107). Identidade: `alsistemas.uaiteclado` e `alsistemas.core`.

## Arquitetura

- `WritingRequestRunner`: execução de solicitações, controle do cache, contabilização de reutilização e timeout; dependências injetadas, sem API Android.
- `GeminiRequestTypes`: configuração com chave ocultada em toString e falha HTTP, sem dependência de Android.
- `WritingSession`: mantém o estado visual, autorização, validação de snapshot, mensagens, substituição e desfazer. O Job é registrado antes do callback visual e iniciado em modo lazy. A verificação do editor após a resposta continua obrigatória; apenas a sessão pode autorizar gravação no cache após validar os resultados.
- Sem alterações de modelo, prompts, transporte HTTP, formato da resposta, armazenamento criptografado ou política de tokens. Cache continua local, efêmero e limitado a 16 entradas, 120 segundos e 48.000 unidades UTF-16. Sem dependências novas.

## Testes locais

90 métodos Kotlin/JVM aprovados (dez novos, mais 80 regressões de economia, regras, estatísticas, alternativas, transações e painel). Compilação isolada via kotlinc, kotlinx-coroutines-core-jvm local e adaptador mínimo de JUnit, sem Gradle. Novos testes: reaproveitamento condicionado à confirmação, refazer, separação de respostas simples e alternativas, autorização revogada após leitura da configuração, limpeza durante resposta, reutilização desativada, mudança de configuração, configuração ausente, timeout e cancelamento. Transporte simulado; nenhum envio real à API.

37 testes Python aprovados nos seis scripts de teste executados individualmente. Verificação de versionamento aprovada.

## Homologação pendente

- Compilar SDK 36 com Gradle no GitHub Actions e instalar APK release.
- Validar correção rápida, tradução, alternativas, Refazer, cancelamento, troca de editor e revogação de autorização no aparelho.
- Confirmar que resultados atrasados nunca modificam outro campo; testar mensagens de falha de rede e estatísticas reais. O cancelamento não garante ausência de cobrança de uma chamada já recebida pelo Google.
- O cancelamento síncrono do callback visual foi revisado no código, mas não exercitado com a sessão Android real.

Próxima etapa: beta.51 — componentes visuais e configurações. RC adiada até homologação.
