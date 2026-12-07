# Microbenchmark de frequência pessoal

Execute `PersonalFrequencyBenchmark.kt` no mesmo módulo Kotlin/JVM das regras puras (ou com o JAR de testes e `-Xfriend-paths=<jar>` no kotlinc). Para comparar versões, compile uma vez contra a alpha.45 e execute com o JAR de testes de cada versão no classpath, usando `kotlin -J-Xmx512m -classpath <testes.jar>:<benchmark.jar> alsistemas.uaiteclado.PersonalFrequencyBenchmarkKt`. Use o mesmo ambiente, parâmetros e dados. Não execute em sessão de produção; todos os dados são sintéticos.

Ambiente local: Kotlin 1.9.0, target JVM 17, OpenJDK 21.0.12.1, x86_64 AMD EPYC 9V74. Medianas de 7 rodadas após aquecimento. O teste de restauração inclui parsing dos 300 registros e cinco consultas, não I/O. Os tempos podem variar, não há intervalos de confiança. O hash é uma verificação indicativa, não prova de equivalência para todas as entradas.

| Medida | alpha.45 | alpha.46 |
|---|---:|---:|
| ns/consulta com snapshot reutilizado | 38252,23 | 3156,02 |
| ns/restauração + snapshot + 5 consultas | 419155,78 | 189243,98 |
| Hash de 90 resultados | 516835249 | 516835249 |
| Solicitações de persistência em 100 observações saturadas | 100 | 0 |

Não foram medidos heap, tempo de abertura, InputConnection, renderização, I/O físico, bateria ou latência do teclado Android. A estrutura adicional pode aumentar o heap por snapshot. Não extrapole os números para o teclado completo.

## Avaliação Hunspell (opcional)

Corpus editorial `hunspell-ptbr.tsv`: 67 casos. Execute `python3 scripts/avaliar-hunspell.py --vero /caminho/pt_BR --repeats 5` a partir do projeto. Requer biblioteca nativa e dicionário UTF-8 local; não integra dados ao APK. Consulte `docs/VALIDACAO-BETA27.md` para interpretação e limitações.

Para comparar com versões anteriores à beta.37, use o nome de classe/pacote correspondente a cada ZIP histórico. O comando acima é o atual.

## Primitivas de escrita (0.6.9)

Compile `TypingPrimitivesBenchmark.kt` com `kotlinc -cp <jar-de-testes> -Xfriend-paths=<jar-de-testes> benchmarks/TypingPrimitivesBenchmark.kt -d <jar-benchmark>` e execute `java -Xmx256m -cp <jar-de-testes>:<jar-benchmark> alsistemas.uaiteclado.TypingPrimitivesBenchmarkKt`. Use o mesmo benchmark com os JARs de 0.6.8 e 0.6.9. Consulte `docs/VALIDACAO-0.6.9.md` para resultados e limites.

## Motor de sugestões (0.7.9)

Compile `SuggestionPerformance079.kt` com `kotlinc -cp <jar-0.7.8> -Xfriend-paths=<jar-0.7.8> benchmarks/SuggestionPerformance079.kt -d <jar-benchmark>`. Execute a partir da raiz de cada projeto com `java -Xmx512m -cp <jar-da-versão>:<jar-benchmark>:<kotlin-stdlib.jar> alsistemas.uaiteclado.SuggestionPerformance079Kt`. Use as mesmas bases e consultas, sem compilações concorrentes. Consulte docs/VALIDACAO-0.7.9.md para medições, checksums e limitações. Não é benchmark de dispositivo Android.

## Índices linguísticos (0.8.6)

Compile LexiconPerformance086.kt no módulo JVM (ou com friend paths) e execute a partir da raiz do projeto, com os JARs de cada versão no classpath antes do JAR do benchmark e -Xmx512m. Mesmos assets e consultas; veja docs/VALIDACAO-0.8.6.md. Contagens de identidade não equivalem a RAM.
