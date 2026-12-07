# Dicionários do Uai Teclado

Local: `app/src/main/assets/lexicon/`. Todos os arquivos editoriais estão versionados no código-fonte e são incorporados ao APK. Use UTF-8, um termo por linha nas listas simples e preserve a grafia. As tabelas TSV seguem os formatos indicados abaixo. Linhas vazias e comentários iniciados por `#` são ignorados. A ordem de cada arquivo afeta prioridade; acrescente palavras ao fim se não desejar mudar as prioridades existentes. O motor não lê esses arquivos a cada tecla.

## Bases editáveis

- `portugues-base.txt`: 5.103 entradas distintas da base editorial em minúsculas (0.6.2; 864 anteriores + 4.239 novas).
- `municipios-iniciais.txt`: 290 municípios, preservados como na beta.21.
- `tecnologia.txt`, `futebol.txt`, `nomes.txt`, `siglas.txt`: nomes, marcas e siglas; proteção de nomes simples contra correção aproximada/aprendida, na ordem indicada.
- `complementar.txt`, `energia-ciclismo.txt`, `cotidiano.txt`, `regionalismos.txt`, `uso-geral.txt`: palavras comuns, na ordem indicada.
- `correcoes.tsv`: categoria, entrada e saída, separadas por TAB. Categorias `sugestao`, `acento`, `ortografia`, `abreviacao`. As regras gramaticais de autocorreção continuam no Kotlin; não misturar sugestão manual com correção automática.
- `contextos.tsv`: contexto de uma a três palavras em minúsculas, seguido de um a oito candidatos individuais separados por TAB, em ordem de prioridade. 886 contextos na versão 0.6.4 (487 preservados e 399 acrescentados, com 1.187 novas associações contexto–palavra). Chaves únicas; candidatos mantêm caixa e acentuação. A carga inicial exige pelo menos 444 contextos válidos. Alterações passam a valer no próximo APK; os índices de previsão continuam no Kotlin.

O total de entradas complementares distintas por grafia, sem distinguir maiúsculas, é 915. A migração preserva todas as 920 linhas anteriores, incluindo duplicatas. Termos compostos mantêm o suporte anterior; números, URLs e pontuação especial não foram introduzidos nesta rodada.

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
