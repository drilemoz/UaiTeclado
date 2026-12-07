# Validação 0.8.6 (189)

Base: ZIP 0.8.5 (188). Cinco fontes Kotlin puras modificadas, sem novas dependências ou permissões. O carregamento continua fora da UI, com publicação dos índices existentes, e não muda a política de cache, o limite de 128 entradas, a ordem editorial ou o aprendizado. Os aliases dispensáveis são removidos apenas quando a consulta anterior nunca os usaria. O pool temporário de strings é exclusivamente editorial, local à preparação; não usa String.intern nem armazena texto do usuário. A rejeição antecipada do corpus é equivalente ao limite anterior de 50.000 chaves distintas válidas, pois a quantidade nunca diminui durante a leitura.

## Resultados reais

Kotlin 1.9.0, JVM local, cinco fontes compiladas contra os JARs JVM isolados da 0.8.5 e 0.8.3, com a versão candidata primeiro no classpath. Benchmark `benchmarks/LexiconPerformance086.kt` executado nas duas versões com `-Xmx512m`, mesmos assets, uma execução por versão, mediana de cinco rodadas após três aquecimentos. Resultado da rodada final:

| Indicador | 0.8.5 | 0.8.6 |
|---|---:|---:|
| Referências a strings nas tabelas | 25965 | 25965 |
| Objetos String distintos por identidade | 25965 | 1176 |
| Aliases armazenados | 5135 | 2390 |
| Preparação de contextos (ms/op) | 13.8974 | 10.4588 |
| Sugestões auxiliares (µs/op) | 2.4961 | 1.8542 |
| Checksum de equivalência | 1740491840 | 1740491840 |

Checksum percorre 5.135 contextos, formas com/sem acentos, seis prefixos, previsões compostas e expandidas, 7.459 prefixos auxiliares com e sem palavra conhecida, e corpus sintético com duplicatas. Verificações executáveis de colisão de aliases, alias ambíguo não inferido, prioridade de chave explícita, ordem por frequência e rejeição de 50.001 chaves passaram. 21 verificações do benchmark de classificação da 0.8.5 e 71 testes Python em sete scripts passaram. Quatro novos métodos JUnit adicionados para CI (não executados como JUnit neste ambiente). Uma rodada preliminar, antes da otimização de shortlist, apresentou consultas auxiliares mais lentas; a tabela acima corresponde à implementação final. Não há intervalo de confiança, nem garantia de ganho de CPU no Android. As contagens de identidade não medem bytes de heap, memória total, pressão de GC ou consumo de bateria. Corpus de frequência e cidades nacional gerados pelo CI não presentes; dados sintéticos não os substituem.

## Homologação pendente

Executar workflow Gerar APK, testes JUnit completos, lint, cinco variantes assinadas e roteiro de dispositivo. Medir tempo de abertura frio/quente, RAM/heap, GC, CPU, bateria, latência e retenção após alternar aplicativos/teclados; comparar com 0.8.5 no mesmo aparelho. Não foi possível confirmar ou descartar vazamentos de memória sem perfil do Android. Nenhuma alteração de ciclo de vida ou persistência nesta etapa. Gradle/SDK Android indisponíveis. Próxima etapa: 0.8.7 (190).
