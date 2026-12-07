# Validação 0.6.9

- Python: 71 testes e 12 subtestes aprovados (`python -m pytest -q scripts/test-*.py`), inclusive após atualização dos metadados.
- Kotlin: 276 métodos isolados, 17.789 asserções, zero falhas, com kotlinc e substitutos mínimos do JUnit. Mesma seleção de 274 métodos da 0.6.8 acrescida de dois testes de equivalência. Comparação exaustiva de 15.004 pares sobre alfabeto pequeno (121 palavras de comprimento 0 a 4, mais três entradas inválidas para o primeiro termo); 288 comparações de normalização/caixa com a implementação anterior, incluindo Unicode e marcas combinantes.
- Microbenchmark sintético JVM: Kotlin 1.9.0, OpenJDK 21.0.12.1, heap máximo 256 MB, quatro rodadas de aquecimento e mediana de sete rodadas de 200 mil operações. Mesmo benchmark compilado contra o JAR da versão anterior e executado com cada JAR em processo separado. Resultados em ns/op:

| Operação | 0.6.8 | 0.6.9 | Checksum (ambas) |
|---|---:|---:|---:|
| Normalização e verificação de caixa | 310,69 | 248,56 | 1571519380 |
| Verificação de um erro | 122,43 | 32,61 | 100000 |

Os resultados variam conforme JIT e ambiente; não representam latência integral de digitação, heap, consumo energético ou Android. Não medimos alocações por profiler. Não alteramos tamanho/invalidação do cache, agendamento do worker ou prioridade de sugestões. Não houve compilação Gradle, lint, APK, teste de UI nem homologação no dispositivo.
