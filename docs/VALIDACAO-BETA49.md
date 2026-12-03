# Validação beta.49 (107)

Base: ZIP beta.48 (106), sem recriação do projeto.

## Escopo

- `ContextWords.kt`: 460 → 30 linhas. Os dados foram transferidos para `app/src/main/assets/lexicon/contextos.tsv` (444 chaves únicas e 1.330 candidatos).
- Comparação programática com o arquivo original do ZIP beta.48 confirmou igualdade exata de todas as linhas após conversão do separador, inclusive maiúsculas, acentos, duplicidade de candidatos se existente e ordem.
- `BundledLexicons` prepara o índice de contexto na carga obrigatória de assets, antes da publicação das bases. A tabela inválida impede a conclusão da carga; a digitação normal permanece disponível. `EditorialBigramIndex` não foi alterado. O snapshot inicial vazio não realiza I/O, e a tabela publicada é lida sem acesso a disco por tecla.
- O arquivo é editável no código-fonte, não no aplicativo instalado. Requer recompilação. Mínimo de 444 chaves, 1–3 palavras por chave e 1–8 candidatos por linha. Não há migração de preferências nem dependência adicional.

## Verificações locais

- 167 métodos Kotlin/JVM isolados aprovados, zero falhas, usando adaptador mínimo de asserções JUnit, incluindo os quatro novos métodos de ContextWordsAssetTest e regressões de edição, contexto, ortografia e carga de bases.
- 37 testes Python aprovados, versionamento validado por `scripts/verificar-versao.py`.
- SDK, identidade, assinatura, workflow e distribuição preservados. Não foram gerados APKs neste ambiente.

## Homologação pendente

Executar workflow GitHub Actions com testes Gradle e cinco variantes release; instalar no aparelho, conferir carga inicial, sugestões com contexto e acentos, ausência de bloqueios ao alternar editores e tempo de inicialização. Não há medição de desempenho ou memória real. Próxima etapa: beta.50, refatoração Gemini.
