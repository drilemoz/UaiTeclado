# Beta.27 — avaliação experimental do Hunspell

O usuário confirmou melhora perceptível dos toques após as mudanças de área sensível. Preservar a implementação da beta.24 e posteriores. Esta rodada não altera o motor, os assets de produção ou o workflow.

## Ferramenta de avaliação

`scripts/avaliar-hunspell.py` usa a API C da biblioteca nativa local (ctypes, sem dependência Python adicional), mede carga, RSS máximo do processo, mediana/p95/máximo das consultas de palavra e sugestões, contabiliza top-1/top-3, palavras válidas rejeitadas e nomes protegidos rejeitados. Registra hashes dos arquivos e origem. A lista de 67 casos em `benchmarks/hunspell-ptbr.tsv` é editorial, não amostra estatística: 37 erros (27 já cobertos por regras explícitas da beta.26, 10 exemplos adicionais), 20 palavras válidas e 10 termos protegidos. Não usa dados pessoais do aparelho. O resultado de rejeição de termos protegidos serve para lembrar que a proteção do Uai deve prevalecer sobre o dicionário auxiliar.

Fonte oficial a consultar: https://github.com/LibreOffice/dictionaries/tree/master/pt_BR (VERO, arquivos pt_BR.aff e pt_BR.dic; documentação de licenças no repositório). Hunspell: https://github.com/hunspell/hunspell . Antes de incorporar qualquer dado derivado, verificar revisão e obrigações de licença. Não distribuir o VERO nesta versão.

Execução em Linux ou macOS de desenvolvimento com biblioteca nativa instalada e arquivos UTF-8 locais:

```sh
python3 scripts/avaliar-hunspell.py --vero /caminho/pt_BR --repeats 5
python3 -B scripts/test-avaliar-hunspell.py
```

Opcionalmente passar `--library` e `--cases`. O script não baixa nada e não grava assets. RSS é pico do processo Python, não heap do Android nem memória exclusiva do Hunspell. Medidas incluem a ponte ctypes; não são comparáveis diretamente a um IME.

## Execução real local

Download do VERO oficial falhou por DNS (raw.githubusercontent.com); não existe pt_BR.aff/dic oficial disponível neste ambiente. A biblioteca `libhunspell-1.7.so.0` estava instalada. Teste de integração nativo usou fixture sintética de dois verbetes com regra de plural S. Uma segunda execução usou 59 verbetes sintéticos gerados a partir dos alvos esperados dos 67 casos (casa/S em vez de casa e casas; todos os demais alvos distintos em linhas próprias, aff UTF-8 e regra SFX S 0 s .). **Não se trata de VERO, não é um resultado comparativo de precisão e não autoriza inferência de qualidade.**

Resultado ilustrativo da execução com 5 repetições: 335 consultas, 185 sugestões, 37/37 alvos em primeira posição, nenhum dos 20 válidos ou 10 protegidos rejeitado (todos os alvos já constam da fixture ou são gerados pelo afixo). Carga 3,280 ms; mediana de consulta 0,0008 ms; p95 0,0017 ms; mediana de sugestão 0,1545 ms; p95 0,2988 ms; RSS máximo do processo 96144 → 96656 KiB. Esses tempos não representam o corpus nacional nem um celular. O resultado de 37/37 apenas verifica que a ferramenta é capaz de executar e classificar a saída da biblioteca real.

Testes: cinco novos testes Python passaram, inclusive integração nativa; 21 testes Python anteriores passaram; 161 testes Kotlin da beta.26 reexecutados com o JAR e adaptador JUnit local existentes, sem recompilar o motor inalterado. A primeira invocação do runner falhou por falta do classpath JUnit local; corrigida, a reexecução passou. Sem Gradle, APK, lint, CI ou teste Android nesta rodada.

## Decisão

Manter SymSpellKt e as regras locais. Não adicionar biblioteca nativa nem VERO ao APK antes da comparação com arquivos reais e teste de custo e proteção de nomes no aparelho. Uma estratégia futura possível é consultar Hunspell apenas como auxiliar no worker em palavras desconhecidas, sem aplicar sugestões automaticamente nem duplicar pesquisas no toque. A próxima rodada planejada é previsão contextual, mantendo o trabalho experimental separado.
