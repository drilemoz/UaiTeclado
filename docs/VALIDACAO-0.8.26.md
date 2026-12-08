# Validação 0.8.26 (build 209)

Base: UaiTeclado-v0.8.25-source.zip. Fila adaptativa 2/10 (20%).

## Implementação
- Retenção compartilhada: examina a metade mais antiga em lotação, removendo a menor contagem (mais antigo em empate). A metade recente é protegida para permitir aprendizado de novos hábitos. Não usa relógio nem grava datas; pode remover registros confirmados se a janela antiga estiver toda confirmada.
- Palavra e contexto: prioridade por frequência, depois último uso. Mantém limiares e preserva sugestões linguísticas protegidas; alteração de recência confirmada invalida o snapshot. Expressões preservam seus critérios anteriores de ordenação.
- Persistência mantém TSV anterior, limites e regras de privacidade. Não altera permissões ou armazenamento Android.

## Executado
- 80 métodos de teste Kotlin direcionados, compilados com kotlinc local e executados por runner JVM de asserções JUnit compatíveis, sem Gradle/Android. Inclui cinco novos testes de retenção e atualização dos testes que antes exigiam descarte estritamente FIFO. Todos passaram.
- 71 testes Python dos scripts existentes: aprovados.
- scripts/verificar-versao.py: aprovado. SDK 36, identidade, assinatura e workflow preservados.

## Pendente
- Build Gradle completo no GitHub, toda a suíte Android/JVM oficial, instalação e teste de digitação no Moto G60. Medir latência quando a memória está cheia: a seleção de descarte percorre no máximo metade da estrutura e termina cedo ao encontrar contagem 1; desempenho físico ainda não medido.
- Etapa 3: previsão avançada de frases e contexto.
