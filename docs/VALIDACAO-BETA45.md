# Validação — 0.1.0-beta.45 (103)

Base: ZIP beta.44 (102). Esta etapa inicia a rodada ampliada de refatoração; a preparação para RC foi adiada.

## Arquitetura

- `ImeLifecycle`: estado de sessão mutável somente por transições explícitas, na thread principal. Seis propriedades com setters privados. Ocultar a janela mantém a sessão e a classificação de privacidade; terminar a entrada revoga a disponibilidade da View. Destruir revoga entrada, janela e disponibilidade e impede reativação posterior.
- `UaiImeService`: permanece responsável pelos callbacks Android e pelo descarte de Views e recursos. Privacidade passa a ser atualizada em conjunto com a disponibilidade da View, antes das operações subsequentes de invalidação, evitando indicadores inconsistentes. `ClipboardCaptureRules` e regras de campos privados mantidas.
- `ImeLexiconLoader`: sequência de etapas e tratamento de IOException separados do serviço. Sem base editorial válida, as etapas seguintes não executam. Municípios opcionais ausentes não impedem a carga de frequência. Notificações e invalidação do cache mantêm a ordem anterior. Thread de baixa prioridade e Handler continuam no serviço.

## Validação local

- 6 testes `ImeLifecycleTest`, 7 testes `ImeLexiconLoaderTest` e 7 testes `ImePreferencePolicyTest`: 20 métodos Kotlin/JVM isolados, com kotlinc e adaptador mínimo de asserções JUnit; não constitui compilação Android. 0 falhas.
- 37 testes Python dos scripts existentes; validação de metadados e identidade.
- Gradle, manifesto, workflow, dados linguísticos, interface e dependências inalterados. Nenhum arquivo base removido.

## Homologação necessária

1. Compilar, executar testes Gradle e lint no CI; verificar os cinco APKs assinados.
2. Alternar campos comuns, privados e desconhecidos, inclusive sem exibir a janela; conferir ausência de sugestões e captura de conteúdo privado.
3. Ocultar e reabrir o teclado, trocar de aplicativo, finalizar entrada duas vezes, alternar teclado padrão e reiniciar o serviço. Conferir histórico da área de transferência conforme autorização e restrições Android.
4. Simular dicionário obrigatório ausente e dicionários opcionais ausentes; conferir digitação e atualização de sugestões sem falha.
5. Verificar preservação de dados e atualização sobre beta.44 com a mesma assinatura. Retomar testes das betas 39–44.

Não há Android SDK/Gradle neste ambiente nem teste em aparelho; os testes isolados não confirmam integração do IME ou ganho de desempenho.

## Roteiro atual

beta.46 sugestões; beta.47 painéis; beta.48 digitação e autocorreção; beta.49 dados linguísticos; beta.50 Gemini; beta.51 componentes visuais; beta.52 atualização; beta.53 concorrência e memória; beta.54 código morto; beta.55 revisão e regressões. Escopo sujeito ao resultado dos testes; RC somente após homologação.
