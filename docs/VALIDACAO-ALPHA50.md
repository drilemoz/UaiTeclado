# Validação de encerramento da rodada — alpha.50

Base: 0.1.0-alpha.49. A alpha.50 encerra o escopo planejado de implementação, não a homologação Android. Não é uma versão estável e não é uma beta aprovada.

## Atualização de evidência em 02/12/2026 — registrada na alpha.51

O workflow [nº 38](https://github.com/drilemoz/UaiTeclado/actions/runs/46803053700), commit `3855def`, foi concluído com sucesso. As etapas do job `143194085831` confirmam testes, lint, geração, assinatura/validação e publicação. A [release alpha.50](https://github.com/drilemoz/UaiTeclado/releases/tag/v0.1.0-alpha.50) está disponível. As pendências de aparelho permanecem. As informações abaixo registram o estado original da entrega da alpha.50.

## Evidências locais

- 62 arquivos Kotlin de produção, 5.522 linhas físicas; IME com 487 linhas. Os 91 arquivos Kotlin de produção e testes permanecem byte a byte iguais à alpha.49.
- Reexecução do JAR local já compilado na alpha.49, com adaptador JUnit: 222 métodos aprovados, zero falhas. Nove métodos que dependem de JSON e SymSpellKt reais continuam sem execução local. Não houve nova compilação Kotlin ou Android nesta entrega.
- Python: três testes anteriores de auditoria VERO e dez novos testes de `preparar-apks.py`, com arquivos ZIP sintéticos. Verificam cinco variantes e nomes, bytes copiados, ausência e duplicidade de ABI, versão divergente (nome e código), pacote, dicionário, bibliotecas de ABI incompatível, arquivo faltante e filtro inválido. Não verificam binários Android reais nem assinatura. O workflow existente passa a executar os dois scripts de testes antes do build.
- O último log fornecido corresponde à alpha.47: compilação Kotlin, assembleRelease e testes Gradle passaram; lintRelease falhou. A correção foi feita na alpha.48, mas ainda não há log confirmando o CI dessa versão ou posteriores.

Reprodução dos testes Python na raiz:

```bash
python3 -B scripts/test-auditar-vero.py
python3 -B scripts/test-preparar-apks.py
```

## Checklist obrigatório no GitHub Actions e no aparelho

Marcar somente após execução real. Usar frases e chaves de teste, sem dados confidenciais. Registrar versão instalada, versão Android, aplicativo hospedeiro, comportamento esperado/observado e log sem credenciais.

| Estado | Cenário | Resultado esperado |
|---|---|---|
| Aprovado (workflow nº 38) | CI alpha.50 | Testes Python e Gradle com bibliotecas reais, lintRelease, assembleRelease, validação e assinatura dos cinco APKs sem erros |
| Pendente | Atualizar instalação anterior | Mesmo pacote, certificado e versionCode crescente; atualização sem perder preferências |
| Pendente | QWERTY / números / símbolos / emoji | Vírgula e ponto junto ao espaço, Enter contextual, único ABC e atalhos configuráveis |
| Pendente | Campos numéricos, senha e multilinha | Restrições do editor e ações Android respeitadas; revisão IA bloqueada em campos sensíveis |
| Pendente | Gemini em ChatGPT, sem anexo | Corrigir frase sintética, conferir resultado, Substituir retorna ao teclado sem modificar outros textos |
| Pendente | Gemini em ChatGPT, com anexo | Corrigir apenas texto, preservar o anexo e os demais elementos do campo |
| Pendente | Gemini em seleção manual e outro editor | Substituição apenas do trecho autorizado; testar Desfazer e cursor |
| Pendente | Mudança de texto, seleção ou editor durante revisão | Não sobrescrever conteúdo divergente nem aplicar resposta obsoleta; cópia disponível quando autorizada |
| Pendente | Gemini offline, chave inválida, limite, cancelamento | Mensagem clara; não aplicar resultado incerto, não reenviar automaticamente |
| Pendente | Clipboard em editor normal, oculto, desconhecido e sensível | Histórico respeita opção, TTL, limites e metadados de sensibilidade disponíveis |
| Pendente | Clipboard longo e fixados | Colagem de até 100 mil unidades UTF-16, fixar, gesto de excluir e desfazer |
| Pendente | Frequência pessoal | Desativada por padrão, habilitar e limpar sem alterar dicionário pessoal ou autocorreção |
| Pendente | Atualizador | Download, pausa, retomada, recuperação de rede, validação e confirmação de instalação |
| Pendente | Android 8–11 e 12–16 | Exercitar fallback de InputConnection e guardas de API; testar temas, altura, navegação e acessibilidade |
| Pendente | Desempenho real | Medir latência de sugestões, abertura fria/quente, RAM e estabilidade, não extrapolar benchmark JVM |

Se houver falha crítica de substituição, privacidade, instalação ou CI, corrigir antes de declarar beta. Não remover proteção contra sobrescrita apenas para contornar um editor incompatível.

## Próxima rodada: migração beta

A alpha.50 não reconhece `-beta.N` no atualizador. Uma primeira beta publicada diretamente não será descoberta automaticamente por esta alpha. Antes de publicar beta, escolher uma alpha de transição (recomendada, ex.: alpha.51, versionCode 51) que reconheça o formato e a precedência alpha < beta < final, ou documentar a instalação manual da primeira beta. O versionCode nunca deve voltar a 1.

Revisar `KeyboardLogic.isNewer`, `Updates.kt` (descoberta, validação e paths), `CorePolicy.kt` (comparação e notas), `scripts/preparar-apks.py`, `.github/workflows/android-release.yml` (validação e prerelease), notas embutidas e testes. Não alterar assinatura, applicationId ou desativar verificações. Testar atualização de alpha para beta, beta para beta e final; impedir downgrade. Definir opt-in de canais de teste se necessário. Nenhuma dessas mudanças foi implementada na alpha.50.
