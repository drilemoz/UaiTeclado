# Validação 0.5.4 (159)

Base: UaiTeclado-v0.5.3-source.zip. Print 9144.png: Recentes com 1 item, fundo individual branco e faixa de categorias cortada. A abertura em Recentes e a faixa horizontal foram identificadas no código. Carinhas agora é a categoria inicial; Todos inclui as 452 entradas base, filtradas pela disponibilidade de glifo. Duas linhas de categorias e fundo transparente nas células. A reciclagem utiliza ListView/BaseAdapter com tipos separados de linhas de texto, emoji e mensagem vazia. Nenhuma alteração no catálogo, preferências pessoais, captura ou autocorreção.

Validação: 67 testes Python; 20 métodos Kotlin isolados do catálogo, layout e sugestões rápidas, 1078 asserções, substitutos mínimos do JUnit. Não executada a compilação Gradle/Android, nem a medição de RAM. Testes isolados não cobrem a interação Android com as células recicladas.

Homologar: abrir emojis com histórico vazio e com um único recente; conferir todas as categorias, incluindo Bandeiras e Emoticons; percorrer Todos até o fim; buscar e voltar; tocar e segurar itens antes e após rolagem, fixar/remover favoritos, verificar variantes; conferir visibilidade em tela estreita, fonte ampliada e paisagem; confirmar captura sem fechar o painel e sem incluir conversa; validar campos privados e navegação geral. Próxima etapa: ditado contínuo.
