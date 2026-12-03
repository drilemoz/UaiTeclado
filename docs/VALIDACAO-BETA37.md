# Validação beta.37 — migração e Release 77

Base: `UaiTeclado-v0.1.0-beta.36-source.zip`, 94. Entrega: beta.37, 95.

## Diagnóstico do log fornecido

O log `UaiTeclado-Android-APK-Release-77-logs.zip`, arquivo `0_build.txt`, registra `java.lang.IllegalArgumentException: Versões divergentes entre app/build.gradle.kts e version.properties` durante a etapa Testes JVM. O Gradle tinha beta.35/93 e as propriedades beta.36/94. O verificador anterior checava somente propriedades e notas, por isso não detectou a divergência. O build parou antes da compilação e geração dos APKs.

## Correções

- Gradle passa a ler versão e código diretamente de `version.properties`. Verificador antecipado exige a leitura direta, rejeita propriedades duplicadas, código inválido e notas inconsistentes. Teste de regressão reproduz as atribuições literais do Release 77; outro teste avança a versão sem alterar Gradle.
- `alsistemas.uaiteclado` em applicationId, namespace, Kotlin, XML do IME, Core config, benchmark, testes e empacotador; `alsistemas.core` no Core e serviço JobScheduler. FileProvider e atualizador mantêm a identidade dinâmica.
- Histórico preservado e marcado; orientações atuais e caminhos atualizados. Veja `MIGRACAO-IDENTIDADE.md`.

## Testes realizados

| Script | Testes aprovados |
| --- | ---: |
| test-auditar-vero.py | 3 |
| test-avaliar-hunspell.py | 5 |
| test-identidade.py | 5 |
| test-preparar-apks.py | 13 |
| test-preparar-municipios.py | 5 |
| test-verificar-versao.py | 6 |
| Total | 37 |

`python3 -B scripts/verificar-versao.py` também aprovou a versão beta.37. Os testes de identidade verificam configuração Gradle, classes no manifesto, XML IME, pacotes/caminhos Kotlin, configuração Core e ausência de referências antigas em arquivos operacionais. Os testes de empacotamento usam APKs sintéticos, não instaláveis.

Compilação Kotlin/JVM isolada com kotlinc 1.9.0, alvo JVM 17, das classes reais `ReleaseVersion` e `ReleaseAssets`: quatro verificações aprovadas (avanço, downgrade, cinco nomes e fallback universal). Não equivale aos testes Gradle completos.

## Pendências

Gradle/Android SDK indisponíveis no ambiente local; não foram realizados build Android, lint, testes JVM completos, geração de APK, publicação, teste em aparelho ou chamada Gemini. Confirmar o workflow e, no aparelho, instalar manualmente beta.37, habilitar novo IME, testar escrita, clipboard, Gemini, Core e atualização futura sob a mesma identidade. Configurações antigas não são migradas, conforme autorização. Nenhum serviço externo foi alterado.
