# Validação — 0.1.0-beta.1 (candidata, código 59)

## Executado

- Base extraída de ZIP-fonte histórico da versão 0.1.0-alpha.58 (nome legado). Nenhum arquivo original removido; dois módulos/testes Kotlin novos e este documento.
- Compilação local das fontes Kotlin puras e testes com Kotlin 1.9.0/JVM target 17 e adaptador local de JUnit por reflexão: `PASS=277 FAIL=0`. Excluídos `CoreConfigParserTest` e `SymSpellKtAdapterTest` (nove métodos dependentes das bibliotecas reais). Não equivale a Gradle/Android/JUnit oficial. Quatro novos testes em `SuggestionPipelineTest`: preservação do caminho linguístico, prioridade de correção aprendida sem alterar evidência, endereços pessoais sem evidência linguística e prioridade do dicionário manual. Os quatro testes de paleta/toolbar da alpha.58 também foram incluídos.
- `python3 -B scripts/test-auditar-vero.py`: 3 aprovados. `python3 -B scripts/test-preparar-apks.py`: 13 aprovados. Fixtures sintéticos, não APKs reais.
- 20 XML, dois JSON e YAML do workflow analisados; nove etapas Bash verificadas com `bash -n`. Comparação de arquivos e integridade ZIP.
- Consulta GitHub: commit alpha.58 `253748375b8315e465342934cd0bf2542d16f4d7`, status combinado vazio, sem confirmação de CI. O workflow existente reconhece beta como pré-release e mantém cinco variantes e assinatura permanente; não foi executado nesta entrega.

## Homologação obrigatória (pendente)

| Área | Critério |
|---|---|
| CI | JVM com bibliotecas reais, lint, assembleRelease, verificação e cinco APKs assinados |
| Atualização | alpha.58 → beta.1, mesmo applicationId e certificado; preservar dados e impedir downgrade |
| Visual | Fundo/teclas brancos em temas claro e escuro, separadores, acentos, páginas restritas e painéis; atalhos sem globo e sem corte em tela estreita |
| Android | Testar navegação por gestos/três botões, rotação e acessibilidade; seletor do sistema pode continuar visível |
| Digitação | Autocorreção, desfazer, contexto, dicionário, pesquisa, campos protegidos e mudança de editor |
| Clipboard | Colar com histórico desligado, seleção, histórico, exclusão e confirmação legível, privacidade |
| Gemini | Substituição e desfazer no ChatGPT com/sem anexos e outros editores; cancelamento, consentimento e cópia |

Não houve SDK Android ou Gradle local, compilação Android, lint, instalação, renderização real, rede Gemini, medição de desempenho ou verificação do certificado. Não se declara homologação. Beta.2 apenas para correções comprovadas; nenhuma expansão funcional antes de estabilizar.
