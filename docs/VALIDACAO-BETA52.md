# Validação beta.52 — versionCode 110

Base: ZIP beta.51 (109). Alteração visual a pedido do usuário, antes da revisão do atualizador.

## Verificações executadas

- 178 métodos Kotlin/JVM isolados, zero falhas, com adaptador mínimo JUnit: regressões linguísticas, transações de edição, dicionário pessoal, sugestões, paletas fixas e geometria. O teste de contraste exige razão mínima de 4,5:1 entre texto e superfícies fixas, destaque e fundo, e texto de Enter e destaque. Testa escolha explícita, fallback automático e respeito ao modo do sistema. Teste de regressão de `opniao`, `opnião`, `OPNIAO` verifica correção, ausência de alternativa errada, ausência de adição rápida, classificação editorial e respeito à proteção manual.
- 42 testes Python dos sete scripts locais, todos aprovados. O teste estático de seleção exclusiva foi atualizado para incluir o novo grupo de temas. `scripts/verificar-versao.py` confirma a versão 0.1.0-beta.52.
- Dependências, configuração Gradle, assinatura, manifesto, workflow, identificador e distribuição de cinco APKs permanecem inalterados.

## Decisões e limites

- Tema inicial automático, independente do tema da Activity. Usa recursos de cores do Android 12+ quando disponíveis; fallback claro moderno/grafite para versões anteriores ou recursos ausentes. A aparência muda após reconstrução da View; não modifica a geometria das letras. Barra de atalhos passa de 50 para 48 dp; raio das teclas de 8 para 6 dp. Segunda sugestão em destaque não implica correção automática.
- A cor da barra de navegação é solicitada à janela do IME; o Android pode impor transparência ou outra aparência em edge-to-edge. O contraste das cores dinâmicas depende do sistema. A prévia não é uma captura de APK.
- Não foram executados build Android/Compose, testes instrumentados ou medições no dispositivo. O ambiente não possui SDK Android/Gradle. Confirmar no GitHub Actions e no aparelho: alternar todos os temas, trocar modo do sistema, usar emojis e área de transferência, abrir assistente Gemini, verificar barra de navegação em gestos e três botões, usar Enter contextual e testar a grafia com o dicionário de frequência completo.

## Continuidade

Beta.53: refatorar sistema de atualização. Beta.54: concorrência e memória. Beta.55: código morto e duplicações. Beta.56: revisão arquitetural final. RC somente após homologação.
