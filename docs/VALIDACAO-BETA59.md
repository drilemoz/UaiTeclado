# Validação — 0.1.0-beta.59 (117)

## Correção do build 86

O log Android APK Release 86 falhou no passo `Validar versão e notas antes da compilação`: `ValueError: Notas de versão divergentes: atualize release-notes.txt para 0.1.0-beta.57`. Não alcançou o Gradle. A base beta.58 já corrigia essa divergência. A beta.59 mantém a correção e sincroniza Gradle, propriedades, notas e documentação.

## Prevenção

O novo script `scripts/sincronizar-versao.py` recebe versão, código, título e um arquivo UTF-8 com o corpo das notas. Valida uma cópia dos seis arquivos antes de gravá-los e preserva o histórico dos documentos. Exige incremento do código e mudança da versão. Não roda automaticamente no CI, não mascara divergências, não publica releases e não atualiza o roteiro de continuidade automaticamente. Atualize o roteiro manualmente em cada entrega. O CI continua rejeitando inconsistências.

Para preparar a próxima versão, depois da homologação, crie um arquivo `notas.txt` com as novidades, sem cabeçalho de versão, e execute:

```sh
python3 scripts/sincronizar-versao.py 0.1.0 118 --titulo 'Primeira versão fora da beta' --notas notas.txt
python3 scripts/verificar-versao.py
```

## Validação local

- 51 testes Python aprovados (3 + 5 + 5 + 13 + 5 + 6 + 14).
- Três novos testes: reprodução do build 86, sincronização de versão final com preservação de histórico e rejeição de preparação inválida sem gravação.
- Código Kotlin, preferências, dependências e workflow inalterados. Identidade, SDK 36, assinatura e cinco variantes preservados.
- Nenhuma compilação Android, instalação ou teste de aparelho realizado aqui. O próximo build deve confirmar a correção e revelar eventuais falhas posteriores.
