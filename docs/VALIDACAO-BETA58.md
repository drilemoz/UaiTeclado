# Validação — 0.1.0-beta.58 (116)

## Escopo

- Base: beta.57, versionCode 115. Preservados todos os arquivos de código Kotlin, temas, preferências, motor IME, Gemini, SDK 36, assinatura e workflow.
- A beta.57 falhava na validação prévia porque `release-notes.txt` ainda indicava beta.56. O teste estático dos componentes visuais também esperava a estrutura de rádio anterior.
- `app/build.gradle.kts` contém valores literais de versionName e versionCode para permitir leitura por ferramentas estáticas. `version.properties` continua sendo a referência de distribuição; uma condição obrigatória no Gradle e o script de CI rejeitam divergências. Os dois arquivos devem ser sincronizados em cada entrega.
- Atualizados os testes de divergência, duplicação, ausência da proteção e seleção visual dos temas.

## Testes locais

- `scripts/verificar-versao.py`: versão validada.
- Sete scripts Python de teste: 48 métodos aprovados (3 + 5 + 5 + 13 + 5 + 6 + 11).
- Nenhuma dependência ou alteração de Kotlin de produção.

## Limitações

- Sem SDK/Gradle configurados localmente: compilação, lint e homologação em aparelho pendentes.
- A interface “Conferir envio” pertence a outro aplicativo. O código dela não integra o ZIP; a busca pelo repositório correspondente no conector GitHub não retornou acesso ao código. Nenhum repositório remoto foi alterado.
- A alteração torna os metadados do ZIP legíveis por analisadores que reconheçam literais Gradle, mas não comprova a compatibilidade com o analisador específico nem elimina o aviso de versão remota desconhecida. É necessário testar um envio real e, se persistir, revisar o gerenciador de envio.
- O inventário externo conta linhas físicas de texto (inclusive comentários e linhas vazias), informa bytes descompactados e marca arquivos binários sem contagem de linhas.
