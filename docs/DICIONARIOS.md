# Dicionários do Uai Teclado

Local: `app/src/main/assets/lexicon/`. Todos os arquivos editoriais estão versionados no código-fonte e são incorporados ao APK. Use UTF-8, um termo por linha nas listas simples e preserve a grafia. As tabelas TSV seguem os formatos indicados abaixo. Linhas vazias e comentários iniciados por `#` são ignorados. A ordem de cada arquivo afeta prioridade; acrescente palavras ao fim se não desejar mudar as prioridades existentes. O motor não lê esses arquivos a cada tecla.

## Bases editáveis

- `portugues-base.txt`: 11.224 entradas distintas da base editorial em minúsculas (11.223 na 0.7.1; 0.8.7 acrescenta `sem`, ausente da base principal).
- `municipios-iniciais.txt`: 290 municípios, preservados como na beta.21.
- `tecnologia.txt`, `futebol.txt`, `nomes.txt`, `siglas.txt`: nomes, marcas e siglas; proteção de nomes simples contra correção aproximada/aprendida, na ordem indicada.
- `complementar.txt`, `energia-ciclismo.txt`, `cotidiano.txt`, `regionalismos.txt`, `uso-geral.txt`: palavras comuns, na ordem indicada.
- `correcoes.tsv`: categoria, entrada e saída, separadas por TAB. Categorias originais `sugestao`, `acento`, `ortografia`, `abreviacao`; novas categorias `variante` (manual) e `ortografia_revisada` (automática condicionada). As regras gramaticais de autocorreção continuam no Kotlin; não misturar sugestão manual com correção automática.
- `contextos.tsv`: contexto de uma a três palavras em minúsculas, seguido de um a oito candidatos separados por TAB, em ordem de prioridade. Pelo menos um candidato individual; candidatos compostos de duas a três palavras têm prefixo `+` e são exclusivamente manuais. 5.135 contextos na versão 0.8.1 (2.850 preservados + 2.285 novos). Chaves únicas; candidatos mantêm caixa e acentuação. A carga inicial exige pelo menos 444 contextos válidos. Alterações passam a valer no próximo APK; os índices de previsão continuam no Kotlin.

O total de entradas complementares distintas por grafia, sem distinguir maiúsculas, é 915. A migração preserva todas as 920 linhas anteriores, incluindo duplicatas. Termos compostos mantêm o suporte anterior; números, URLs e pontuação especial não foram introduzidos nesta rodada.

## Expansão de correções 0.7.4

3.000 registros (429 originais intactos + 2.571 novos; 2.978 chaves distintas). 702 variantes de acentuação, 615 inversões adjacentes, 614 omissões internas e 613 duplicações foram geradas deterministicamente a partir da base existente, com seleção de palavras e filtragem de colisões entre grafias e concorrentes nas listas editoriais locais. Não são erros observados de usuários nem frequências medidas. Os 27 erros selecionados individualmente são a categoria `ortografia_revisada`, sujeita a verificações em tempo de execução: grafias conhecidas no índice atual, proteção de nomes e cidades, ambiguidade, capitalização, opções do usuário e segurança do contexto. As variantes manuais não fornecem nova evidência automática por aproximação, sem remover regras de acentuação existentes ou aprendizado explícito opcional. O corpus oficial do CI pode conter grafias concorrentes; nesse caso as novas regras cedem prioridade. As grafias originais e os mecanismos de desfazer permanecem disponíveis. As formas geradas não passaram por revisão linguística independente nem medição de precisão em corpus de digitação real.

## Expansão editorial 0.7.1

Expansão independente elaborada nesta rodada, sem importar corpora externos: 412 entradas de cotidiano/trabalho, 278 de tecnologia/ciência, 184 de regionalismos, 2.207 de adjetivos e formas relacionadas, 3.039 de conjugação regular. Contagens após deduplicação na base principal; há sobreposição legítima com listas complementares e pode haver sobreposição com o corpus CI. Inclui formas flexionadas, não 11.223 lemas. Seleção de paradigmas regulares em -ar com alternâncias c/qu, g/gu e ç/c antes de e; sem pretensão de cobertura completa. Regionalismos são grafias de uso informal, não correções normativas. Nenhuma frequência foi atribuída. A ordenação antiga é preservada e as novas entradas são anexadas. Não houve nova validação por léxico externo ou revisão linguística independente. A expansão pode alterar a competição entre sugestões e a interpretação de acentos e deslize. O limite do leitor continua 20 mil linhas; o corpus gerado continua separado e o carregador remove sobreposições e preserva contagens medidas.

## Expansão editorial 0.6.2

As 864 entradas originais permanecem na mesma ordem; foram acrescentadas 1.335 entradas de vocabulário cotidiano, plurais e adjetivos, 707 formas selecionadas de verbos e variantes válidas e 2.197 entradas de paradigmas regulares selecionados. São entradas distintas da base principal, não lemas nem necessariamente inéditas no corpus de frequência ou nas listas complementares. Não foram atribuídas frequências fictícias. O motor já utiliza a base no índice de prefixos, na busca de grafias e no deslize. A expansão pode alterar a classificação e o reconhecimento de palavras; não muda o algoritmo, os limites de apresentação ou as tabelas de correção. Foram mantidas variantes sem acento que são palavras válidas, como `diagnostico`, `analise`, `calculo` e `deposito`, e evitadas novas entradas coincidentes com chaves de correções automáticas existentes. A lista não é uma cobertura morfológica completa.

## Expansão contextual 0.6.4

Os novos contextos são editoriais, sem frequências de corpus: 110 de conversas e mensagens, 81 de rotina, casa e deslocamento, 63 de trabalho, estudo e serviços, 107 de tecnologia, digitação e projetos e 38 de alimentação, lazer e viagens. São 374 chaves de três palavras e 25 de duas. O motor de previsão existente prioriza a chave mais específica, com fallback e respeito a acentos. A expansão também pode alterar o fallback inferido; não garante melhora em todo contexto. A barra continua limitada a três posições.

## Arquivos gerados pelo CI

`pt_br.tsv` e `municipios.txt`: frequência em português e municípios do IBGE, conforme scripts existentes. Não substituir o corpus por uma lista sem frequências. Consulte `NOTICE.txt` para fontes e licenças.

## Carregamento

`BundledLexicons` prepara os índices no trabalhador `uai-lexicon` antes de publicar a base. O gate impede repetir uma carga bem-sucedida no mesmo processo. Os índices nacionais e de frequência são carregados posteriormente. Enquanto a base inicial não está pronta, sugestões, autocorreção e aprendizado de palavras ficam pausados; a digitação normal continua. Arquivos obrigatórios ausentes ou inválidos impedem a carga, com aviso no Logcat e nova tentativa quando o serviço for recriado. Não há atualização remota sem novo APK nesta versão.

O dicionário pessoal e o aprendizado continuam armazenados nas preferências privadas; não são parte dos arquivos editoriais. Os testes JVM carregam os mesmos assets editáveis e devem ser executados a partir do projeto.

## Ritmo e renovação (0.1.8)

Em Dicionário pessoal, habilite Aprender automaticamente e escolha 2, 3 ou 5 digitações completas. O padrão continua 3. Endereços têm consentimento próprio e duas observações. Renovação opcional libera espaço apenas substituindo a palavra automática cadastrada há mais tempo, nunca termos manuais nem endereços. Desativada por padrão. Os limites continuam 500 termos no total e 300 automáticos. A alteração de ritmo limpa observações temporárias; não altera termos salvos.

## Previsão de frases 0.7.6

São 1.964 contextos novos de três palavras, gerados com 131 infinitivos e 15 estruturas de sujeito/modal, a partir de complementos editoriais selecionados. Foram preservados todos os candidatos individuais anteriores na mesma ordem. 41 chaves anteriores receberam continuações adicionais. Há 5.956 associações contexto–continuação, com 312 continuações textuais distintas, em 2.005 chaves; não confundir associações com frases inéditas. Candidatos `+` ficam separados das palavras individuais no índice imutável e não participam das votações de fallback. Exemplo: `eu pretendo comprar\tuma\tum\tpão\t+uma bicicleta\t+um celular\t+pão fresco` (use TAB real). Sem frequência inventada; as estruturas podem alterar as previsões em contextos recém-cobertos, não constituem corpus medido e requerem revisão linguística e teste em aparelho. Até três continuações por consulta no menu expandido, sujeitas ao limite total de 13 opções.

## Previsão de frases 0.8.1

Meta quantitativa de 5 mil chaves atingida: 5.135 distintas, 2.285 novas chaves de três palavras, sem colisões novas na forma sem acento. As 2.850 linhas de 0.8.0 são preservadas byte a byte. A expansão usa 1.566 contextos de 12 estruturas adicionais sobre 131 infinitivos anteriores, 680 contextos de 71 verbos com complementos selecionados em até 10 estruturas e 39 contextos de cotidiano, mensagens, tempo e objetos. As combinações repetem complementos deliberadamente quando a regência é a mesma; não são frequências de corpus nem 2.285 frases semanticamente independentes. Agora há 497 continuações compostas distintas, 12.799 associações e 4.290 chaves com continuações. Todas as novas chaves têm três palavras: não acrescentam votos à inferência editorial de bigramas. Mantêm-se os limites de 20 mil linhas, 256 caracteres por linha, três sugestões principais e até 13 totais, incluindo até três continuações manuais no menu expandido. O corpus oficial do CI permanece separado. A qualidade das previsões em texto real e o impacto de memória e latência precisam de avaliação independente e em aparelho.

## Otimização 0.8.6

Candidatos editoriais idênticos compartilham objetos de texto durante a preparação e aliases são mantidos apenas quando únicos e utilizáveis. Arquivos e prioridades não mudam. O corpus ampliado é rejeitado ao ultrapassar 50 mil chaves distintas válidas, sem concluir a leitura do arquivo inválido. Consulte VALIDACAO-0.8.6.md.

## Grafias sem acento do corpus (0.8.48)

Uma grafia sem acento do `pt_br.tsv` deixa de ser oferecida como complemento quando a forma acentuada é pelo menos 20 vezes mais frequente (ex.: `numero` / `número`). Palavras da base revisada (`portugues-base.txt`) nunca são ocultadas. O texto digitado continua disponível.

## Reserva dos municípios (0.8.50)

Se o IBGE recusar ou não responder, `preparar-municipios.py` usa uma cópia pública fixada por commit e SHA-256. A mesma validação se aplica às duas fontes.
