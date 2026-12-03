# Validação — 0.1.0-beta.56 (114)

Base exclusiva: `UaiTeclado-v0.1.0-beta.55-source.zip` (113). Etapa 12 de 12 da rodada ampliada, encerrada por solicitação do usuário. O teclado foi considerado muito bom pelo usuário; isso não substitui homologação integral.

## Revisão arquitetural

- IME: `UaiImeService.kt` (562 linhas) coordena ciclo de vida, controladores de sugestões, clipboard e emojis; carregamento de dicionários e entrega assíncrona possuem componentes próprios. Manter a estrutura atual enquanto não houver defeito concreto.
- Digitação: `TypingController`, `TypingEditTransaction`, regras linguísticas e assets de léxico separados. Não modificar as heurísticas sem exemplos reproduzíveis de erros.
- Interface: Views nativas no IME e Compose nas configurações; temas próprios e componentes compartilhados. Preservar a aparência e o toque atuais.
- Gemini: `WritingSession`, `WritingRequestRunner`, cache, armazenamento e API separados. Não alterar modelo, prompts nem limites por iniciativa própria.
- Atualização: `UpdateTransfer`, `UpdateArtifactStore`, validação de APK e regras de ABI. Preservar assinatura permanente e publicação normal de cada versão. Não adicionar dependências.
- Inventário da base: 111 arquivos Kotlin de produção (incluindo Core) e 69 arquivos Kotlin de testes. Não se trata de medida de cobertura ou de desempenho.

## Alterações da entrega

- Guardas de documentação no verificador já executado pelo CI: título do README e primeira seção de versão em README, CHANGELOG e CONTINUIDADE. Falha em caso de arquivo ausente ou versão divergente. O histórico permanece intacto. O padrão de títulos deve ser mantido nas próximas entregas.
- Três novos métodos de teste Python para ausência, divergência e presença da versão somente em seção histórica.
- Atualização de metadados, notas de release, documentação e instruções para manutenção orientada a testes.
- Nenhuma alteração no código Kotlin, layout, regras linguísticas, preferências, Gradle, manifesto, workflow ou assinatura.

## Verificações executadas

- 45 testes Python (sete scripts), todos aprovados, incluindo os três novos métodos. `verificar-versao.py` confirmou beta.56.
- 23 testes Kotlin/JVM isolados recompilados do código beta.56: `SharedWordFormsTest`, `EmojiCatalogTest` e `KeyboardLayoutRulesTest`; todos passaram. Executados com kotlinc e adaptador local mínimo JUnit. Não equivalem à suíte Gradle.
- Comparação de conteúdo com o ZIP base e verificação de integridade do pacote.

## Lista de homologação em uso real

| Área | O que testar | Estado |
|---|---|---|
| CI | Compilação, testes JVM completos, lint, cinco APKs release assinados | Pendente |
| Instalação | Atualizar beta.55 para beta.56, preservando preferências e chave Gemini | Pendente |
| Digitação | Toque rápido, letras perdidas ou duplicadas, acentos, apagar contínuo | Pendente |
| Português | Correções inadequadas, pontuação, links, e-mails, desfazer | Pendente |
| Dicionário | Aprendizado e termos manuais, sem aprender erros conhecidos | Pendente |
| Privacidade | Senhas e troca de editor, clipboard e sugestões | Pendente |
| Interface | Temas, barra de navegação, emojis, rotação | Pendente |
| Gemini | Corrigir, melhorar, traduzir, substituir e desfazer | Pendente |
| Atualizador | Pausa, retomada, integridade, instalação real e falha de rede | Pendente |

Para reportar defeitos, registrar versão, aplicativo/campo, sequência para reproduzir, resultado atual, resultado esperado e captura ou log quando disponível. Não incluir chaves, senhas ou conteúdo privado no relatório.

## Limitações e continuidade

Android SDK/Gradle não configurados no ambiente local; nenhum APK produzido. Sem medições de RAM, latência ou homologação instrumentada. A correção do build 83 permanece presente, mas não foi confirmada neste CI. Próxima versão beta.57 (115) somente se houver ajuste concreto durante o teste. Não iniciar outra rodada extensa ou promover para RC/estável sem decisão posterior.
