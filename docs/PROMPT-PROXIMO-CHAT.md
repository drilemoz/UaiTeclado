Regra de distribuição expressa do usuário: publicar TODAS as versões, inclusive alpha e beta, como Release normal, sem --prerelease. Não mudar workflow, assinatura, identificadores ou distribuição sem autorização, salvo correção indispensável explicada. Não converter releases antigas sem autorização. Leia docs/VALIDACAO-BETA20.md.

Continue exclusivamente do ZIP UaiTeclado-v0.8.14-source.zip (197). Leia CONTINUIDADE.md, README.md, CHANGELOG.md e docs/VALIDACAO-0.8.14.md até 0.8.8. O usuário relatou digitação dura, travadinhas e teclas aparentemente não registradas. Priorize fluidez e teste comparativo real; não amplie bases antes de estabilizar o toque. Próxima versão 0.8.15 (198): avaliar diagnóstico, reduzir custos remanescentes de IPC, processamento em segundo plano e feedback, priorizando evidência no aparelho e logs de compilação. Preservar descarte de escritas após limpeza/importação e ordem de publicação do aprendizado; não mover estado mutável para outra thread sem testes. Preserve bases editoriais (11.224 palavras, 5.135 contextos, 3.000 correções, 126 padrões), gramática reversível, aprendizado, precisão dos toques, ranking e otimizações; três posições visíveis, até 13 totais, SDK 36, minSdk 26, identidade, assinatura, cinco APKs e workflow intactos. Informe testes e pendências reais.

Rodada beta.38: painel de emojis local e diálogos responsivos. Leia docs/VALIDACAO-BETA38.md; priorize homologação real antes de acrescentar GIFs ou mais funções.

Rodada Gemini: beta.29 reorganizou o painel; beta.30 implementou alternativas; beta.31 acrescentou tradutor independente. Beta.32 acrescentou correção rápida opcional e posicionou IA à direita de Colar. Beta.33 separou os três atalhos, ampliou a barra e criou menu de estilo e tamanho. Beta.34: cache de respostas idênticas no mesmo campo, prompts compactos e limites de geração adaptativos. Beta.35: estatísticas locais de usageMetadata, tentativas e cache hits, reset e revisão de estabilidade. Beta.36: tradutor direto com escopo configurável e notas de versão corrigidas; homologar antes de ampliar. Leia docs/VALIDACAO-BETA36.md. Leia docs/VALIDACAO-BETA35.md. Não antecipar Hunspell. Leia docs/VALIDACAO-BETA34.md e docs/VALIDACAO-BETA33.md.

Homologar vibração nos modos Sistema e Ajustável; conferir bloqueio explícito do Android e ampliação de 50 ms, sem afirmar funcionamento físico a partir da solicitação.

Homologar capitalização inferida da beta.16 em editores reais, incluindo mudança de cursor, Shift manual, Caps Lock, pontuação e campos sensíveis. Antes de novas otimizações, medir IPC/latência e confirmar CI.


Antes de ampliar recursos, valide a beta.17 no GitHub Actions e no aparelho: consulta manual, intervalo automático, recuperação de 403/429, horário de desbloqueio, reabertura da Activity, abertura das releases e instalação verificada. Consulte docs/VALIDACAO-BETA17.md.

Homologar visual da beta.18: atalhos em retângulos de 28 dp, fontes maiores, 50 dp/24 sp por padrão, preservação de altura personalizada, restauração dos tamanhos, prévia, rótulos em tela estreita, escala de fonte, sugestão composta e conforto de toque. Não mexer nas cores ou no motor sem necessidade.

Validar a beta.19 no CI: preparação nacional do IBGE, testes JVM, lint, cinco APKs assinados e publicação com notas curtas (HTTP 422 corrigido no workflow). Confirmar sugestões de Uberlândia, Uberaba, Iguatama e nomes compostos no aparelho; a base nacional real ainda não foi baixada neste ambiente. Consulte docs/VALIDACAO-BETA19.md.

Homologar beta.21: digitar github, corinthians, chatgpt, mongodb e termos locais; escolher grafia correta e testar prefixos. Digitar palavra inédita em campo comum de outro app, tocar em + palavra, conferir termo manual e proteção no Dicionário pessoal; voltar a digitar prefixo e conferir sugestão. Validar ausência da ação em campos sensíveis, pesquisa/endereço, com dicionário desativado e em contexto desatualizado. Confirmar publicação como Release normal sem mudar workflow, SDK, assinatura ou identificadores.

Leia docs/DICIONARIOS.md e docs/VALIDACAO-BETA22.md. Edite vocabulário nos assets, preserve ordem e proteção, e valide a carga inicial em aparelho.

Homologar beta.23: numérico de quatro colunas com zero central, ações laterais e separadores por campo; testar colagem rápida em campos numéricos comuns, ausência em senhas e ordem dos atalhos. Não modificar layout QWERTY nem workflow sem autorização.

Homologar primeiro a beta.24: tocar nas antigas margens entre letras, toques rápidos alternados com dois dedos, acentos, Shift, apagar contínuo, números, barra de ferramentas e cancelamento. Conferir alinhamento em diferentes densidades e fontes. Próxima rodada prevista: pontuação inteligente, preservando campos especiais, URLs, e-mails e decimais. Não adicionar outro corretor sem avaliação e autorização.

Validar pontuação inteligente em aparelho, inclusive dois espaços e desfazer, texto com seleção, decimais, links, pesquisa e senhas. Próxima etapa: precisão da autocorreção existente; avaliar Hunspell antes de acrescentar dependência. Consulte docs/VALIDACAO-BETA25.md.

Validar beta.26 no CI e aparelho, especialmente candidatos aproximados concorrentes, correções explícitas e sugestões. Próxima etapa: avaliação do Hunspell (memória, precisão e latência), sem acrescentar dependência antes de justificar a necessidade. Consulte docs/VALIDACAO-BETA26.md.


Beta.27: ferramenta de avaliação Hunspell fora do APK; VERO real não obtido por DNS. Preserve toque (usuário confirmou melhora), regras da beta.26, workflow e distribuição. Leia docs/VALIDACAO-BETA27.md. Próxima etapa: previsão contextual, sem adicionar dependência ortográfica até comparação real.

Beta.28: previsão editorial com até três palavras anteriores, 100 novos contextos, sem novas dependências. Leia docs/VALIDACAO-BETA28.md. Próxima etapa: medir desempenho e precisão, preservar a melhora de toque confirmada e não adicionar Hunspell sem evidência real.

Beta.37: migração definitiva para `alsistemas.uaiteclado` (Core `alsistemas.core`), sem migração de dados. Para incrementar a versão, use `scripts/sincronizar-versao.py` para sincronizar `version.properties`, os valores explícitos do Gradle, as notas e a documentação. Instalação inicial manual da beta.37; o atualizador só aceita APKs da própria identidade.
