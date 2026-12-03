# Validação — 0.1.0-beta.42 (100)

Base: ZIP beta.41 (99). Identidade, SDK, assinatura, workflow, dependências e distribuição preservados.

## Executado localmente

- 61 métodos Kotlin/JVM aprovados, 0 falhas, com kotlinc e adaptador mínimo JUnit: economia, chave de cache, uso de tokens, regras Gemini, correção rápida, revisão e alternativas. Seis novos métodos verificam época, limite agregado, remoção/expiração, entrada excessiva, SHA-256 e concisão.
- 37 testes Python aprovados e versão validada com `scripts/verificar-versao.py`.
- Comparação com a base: workflow, Gradle, cliente HTTP, modelos e recursos existentes inalterados.

## Decisões e limites

- Cache conserva até 16 entradas por dois minutos, limitado a 48.000 unidades UTF-16 de texto agregado (inclui alternativas e saída principal, mesmo quando compartilhadas). Não equivale a uma medição de memória. Limpeza invalida inserções atrasadas. Reutilização depende de igualdade exata e autorização; Refazer ignora cache. Sem texto em disco.
- Prompts mais curtos não garantem economia percentual de tokens nem qualidade equivalente em produção. Limites de saída e configurações de thinking não alterados. Não há medição real de latência, custo ou tokens nesta rodada.

## Pendências

- Executar GitHub Actions (Gradle, lint, testes Android e cinco APKs); homologar no dispositivo.
- Com mesma amostra, comparar usageMetadata antes/depois; testar tradução nos seis idiomas, correção rápida, texto longo, alternativas e instruções personalizadas. Validar cache hit sem chamada, Refazer, limpeza durante geração, alternância da preferência, mudança de campo e cancelamento, sem substituição indevida.
- Próxima beta.43: refinar painel de emojis, sem GIFs ou dependências novas.
