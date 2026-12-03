package com.alsistemas.uaiteclado

/** Editorial Brazilian Portuguese combinations; not derived from typed history. */
internal object ContextWords {
    private val rules = """
        bom|dia|trabalho|demais
        boa|tarde|noite|sorte
        como|você|assim|está
        como você|está|sabe|conseguiu
        você|está|pode|quer
        eu|estou|quero|preciso|vou|posso|tenho
        eu preciso|de|fazer|comprar
        preciso|de|fazer|comprar
        muito|obrigado|bem|tempo
        tudo|bem|certo|pronto
        por|favor|isso|que
        com|certeza|você|isso
        até|amanhã|logo|mais
        não|sei|quero|consigo
        não sei|se|como|onde
        estou|bem|aqui|indo
        vou|fazer|ver|lá
        vamos|lá|fazer|continuar
        quero|saber|fazer|comprar
        a gente|vai|pode|precisa
        já|estou|sei|fiz
        me|ajuda|avise|diga
        de|novo|acordo|manhã
        um|pouco|dia|exemplo
        uma|vez|coisa|ideia
        obrigado|pela|por|mesmo
        muito obrigado|pela|por|mesmo
        boa noite|para|amigo|pessoal
        bom dia|para|pessoal|amigo
        por favor|me|envie|confirme
        tudo bem|com|por|aqui
        pode|ser|fazer|enviar
        tem|que|como|certeza
        qual|é|seria|o
        onde|fica|está|você
        quando|você|chegar|for
        se|você|for|puder
        isso|é|mesmo|funciona
        o que|é|você|aconteceu
        que|bom|tal|isso
        vou fazer|isso|agora|amanhã
        está|bem|certo|funcionando
        mais|uma|tarde|tempo
        agora|vou|sim|não
        enviar|a|o|uma
        atualizar|o|a|agora
        baixar|o|a|arquivo
        funciona|bem|assim|normalmente
        olá|tudo|como|pessoal
        oi|tudo|como|amigo
        até amanhã|então|cedo|amigo
        boa tarde|pessoal|para|amigo
        bom trabalho|hoje|para|aí
        como vai|você|indo|isso
        como está|você|indo|tudo
        como foi|seu|a|o
        como faço|para|isso|agora
        como posso|ajudar|fazer|saber
        como vamos|fazer|chegar|resolver
        você está|bem|aqui|certo
        você pode|me|fazer|enviar
        você quer|que|ir|comer
        você sabe|como|onde|que
        você tem|certeza|tempo|alguma
        você vai|fazer|conseguir|voltar
        eu estou|bem|aqui|tentando
        eu quero|saber|fazer|ver
        eu vou|fazer|tentar|ver
        eu tenho|certeza|que|uma
        eu acho|que|isso|melhor
        eu sei|que|como|disso
        eu gosto|de|muito|disso
        eu não|sei|quero|consigo
        eu posso|fazer|ir|ajudar
        eu ainda|não|estou|tenho
        eu também|quero|acho|gosto
        eu já|sei|fiz|tenho
        nós|vamos|temos|podemos
        nós vamos|fazer|conseguir|ver
        eles|estão|foram|têm
        elas|estão|foram|têm
        você não|precisa|sabe|quer
        não quero|mais|isso|ir
        não consigo|fazer|entender|encontrar
        não tenho|certeza|tempo|dinheiro
        não está|funcionando|certo|disponível
        não precisa|de|fazer|se
        não pode|ser|fazer|ficar
        não foi|possível|isso|assim
        não deu|certo|tempo|para
        não é|assim|isso|verdade
        não tem|problema|como|nada
        sem|problema|dúvida|pressa
        sem dúvida|alguma|é|foi
        com certeza|vou|sim|isso
        por isso|que|não|eu
        por enquanto|não|está|sim
        por causa|de|do|da
        por que|você|não|isso
        porque|eu|não|você
        mas|não|eu|você
        então|vamos|eu|tá
        se você|quiser|puder|precisar
        se for|possível|assim|necessário
        se precisar|de|me|posso
        quando você|chegar|puder|quiser
        quando chegar|me|em|lá
        assim|que|mesmo|como
        assim que|chegar|possível|terminar
        antes|de|disso|que
        antes de|sair|fazer|dormir
        depois|de|eu|ainda
        depois de|amanhã|fazer|comer
        até mais|tarde|amigo|pessoal
        agora mesmo|eu|vou|aqui
        hoje|eu|vou|tem
        amanhã|eu|vou|cedo
        ontem|eu|foi|à
        hoje eu|vou|estou|tenho
        amanhã eu|vou|tenho|posso
        mais tarde|eu|vou|ainda
        mais uma|vez|coisa|pergunta
        mais um|dia|pouco|exemplo
        um pouco|de|mais|melhor
        uma vez|que|por|só
        alguma|coisa|dúvida|ideia
        algum|dia|tempo|problema
        outra|vez|coisa|pessoa
        outro|dia|lado|lugar
        mesma|coisa|forma|hora
        mesmo|assim|tempo|dia
        mesmo assim|eu|não|vou
        cada|vez|dia|um
        cada vez|mais|menos|que
        todo|dia|mundo|ano
        toda|vez|hora|semana
        todo mundo|sabe|tem|quer
        toda vez|que|eu|você
        queria|saber|fazer|ver
        gostaria|de|que|muito
        gostaria de|saber|pedir|fazer
        preciso de|ajuda|tempo|dinheiro
        precisa|de|ser|fazer
        precisa de|ajuda|mais|uma
        quero saber|se|como|qual
        quer saber|como|se|mais
        quero fazer|isso|uma|um
        quero ver|se|como|o
        vou tentar|fazer|novamente|resolver
        vou ver|se|isso|agora
        vou ter|que|uma|tempo
        vou sair|agora|mais|daqui
        vou comprar|um|uma|o
        vou mandar|uma|o|a
        vamos ver|se|como|isso
        vamos fazer|isso|uma|um
        vamos continuar|com|amanhã|agora
        vamos lá|então|agora|pessoal
        pode me|ajudar|enviar|dizer
        pode ser|agora|amanhã|assim
        pode fazer|isso|agora|assim
        poderia|me|ser|fazer
        poderia me|ajudar|dizer|enviar
        posso|fazer|ajudar|ir
        posso te|ajudar|ligar|mandar
        me ajuda|a|com|por
        me avise|quando|se|assim
        me manda|uma|o|a
        me envie|o|a|uma
        me diga|se|como|qual
        me fala|como|se|o
        me desculpe|por|pela|se
        comigo|hoje|amanhã|aqui
        obrigada|pela|por|mesmo
        muito obrigada|pela|por|mesmo
        obrigado pela|ajuda|atenção|resposta
        obrigada pela|ajuda|atenção|resposta
        obrigado por|tudo|avisar|ajudar
        muito bem|feito|mesmo|assim
        muito bom|mesmo|isso|dia
        muito boa|ideia|mesmo|essa
        que bom|que|saber|isso
        que tal|a|um|uma
        qual é|o|a|seu
        qual seria|o|a|melhor
        onde fica|o|a|isso
        onde está|o|a|você
        que você|acha|quer|precisa
        que é|isso|necessário|melhor
        isso é|bom|verdade|importante
        isso não|é|funciona|faz
        está tudo|bem|certo|pronto
        estou bem|obrigado|obrigada|sim
        estou aqui|esperando|para|agora
        estou tentando|fazer|entender|resolver
        estou com|fome|sono|dúvida
        estou indo|para|agora|lá
        está funcionando|bem|normalmente|agora
        já está|pronto|funcionando|disponível
        já estou|indo|aqui|pronto
        já fiz|isso|tudo|uma
        já tenho|uma|um|o
        tem que|fazer|ser|ter
        tenho que|fazer|ir|trabalhar
        tenho|certeza|que|uma
        tenho certeza|de|que|disso
        tinha|que|uma|um
        ter|que|certeza|tempo
        fazer|isso|uma|um
        fez|isso|um|uma
        fiz|isso|uma|um
        saber|se|como|mais
        ver|se|como|o
        ver se|funciona|consigo|tem
        achar|que|uma|um
        acho|que|isso|melhor
        acho que|sim|não|vou
        espero|que|isso|você
        espero que|sim|esteja|funcione
        acabei|de|fazendo|agora
        acabei de|chegar|ver|fazer
        acabou|de|agora|o
        começar|a|com|agora
        terminar|de|o|a
        trabalhar|amanhã|hoje|com
        falar|com|sobre|isso
        falar com|você|ele|ela
        conversar|com|sobre|mais
        ligar|para|o|a
        mandar|uma|o|a
        receber|o|uma|a
        uma mensagem|para|de|no
        a mensagem|foi|está|que
        o arquivo|está|foi|não
        arquivo|pdf|zip|original
        nova versão|do|está|foi
        novo aplicativo|de|para|está
        o aplicativo|está|não|funciona
        a atualização|está|foi|do
        atualização|do|de|disponível
        atualizar o|aplicativo|sistema|arquivo
        baixar o|aplicativo|arquivo|vídeo
        instalar|o|a|uma
        instalar o|aplicativo|teclado|sistema
        corrigir|o|a|os
        corrigir o|erro|problema|texto
        melhorar|o|a|as
        melhorar a|qualidade|digitação|conexão
        o teclado|está|não|funciona
        sem internet|não|aqui|hoje
        energia|solar|elétrica|renovável
        painel|solar|de|principal
        energia solar|é|para|em
        carregar|a|o|uma
        bateria|do|de|está
        de manhã|cedo|eu|vou
        à noite|eu|vou|hoje
        à tarde|eu|vou|hoje
        em casa|agora|hoje|com
        para casa|agora|mais|hoje
        para mim|é|também|não
        para você|é|também|ver
        ir para|casa|lá|o
        na rua|agora|hoje|com
        na cidade|de|tem|hoje
        no trabalho|hoje|agora|amanhã
        na escola|hoje|amanhã|agora
        no final|de|do|da
        no começo|de|do|da
        final de|semana|ano|mês
        fim de|semana|ano|mês
        segunda|feira|vez|parte
        sexta|feira|à|de
        sábado|de|à|eu
        domingo|de|à|eu
        semana que|vem|passou|começa
        ano que|vem|passou|começa
        mês que|vem|passou|começa
        copo de|água|leite|suco
        xícara de|café|chá|leite
        café da|manhã|tarde|padaria
        bom apetite|pessoal|amigo|então
        com licença|posso|por|senhor
        boa sorte|com|na|no
        feliz|aniversário|natal|ano
        feliz aniversário|para|amigo|querida
        parabéns|pelo|pela|para
        saudade|de|da|do
        saudades|de|da|do
        sinto|muito|que|falta
        sinto muito|por|mesmo|isso
        fica|bem|aqui|lá
        fique|bem|tranquilo|atento
        cuide|de|bem|da
        até logo|amigo|pessoal|então
        abraço|para|forte|amigo
        beijos|para|amigo|querida
        você consegue|fazer|enviar|resolver
        você precisa|de|fazer|saber
        nós precisamos|de|fazer|resolver
        preciso verificar|o|a|se
        preciso corrigir|o|a|os
        quero aprender|a|mais|sobre
        quero continuar|com|amanhã|agora
        vou precisar|de|fazer|comprar
        vou conseguir|fazer|resolver|terminar
        vamos tentar|resolver|fazer|novamente
        pode deixar|comigo|assim|aqui
        pode ajudar|com|a|na
        está disponível|para|agora|no
        deu certo|aqui|agora|sim
        deu errado|aqui|de|novamente
        ficou|bom|melhor|pronto
        ficou pronto|agora|hoje|ontem
        na verdade|eu|não|isso
        além disso|eu|também|é
        por exemplo|o|a|se
        de acordo|com|sobre|entre
        de qualquer|forma|jeito|maneira
        em relação|a|ao|à
        em vez|de|disso|daquilo
        no momento|não|estou|está
        tenho uma|dúvida|ideia|pergunta
        tenho um|problema|exemplo|tempo
        uma boa|ideia|notícia|opção
        um novo|projeto|aplicativo|arquivo
        o próximo|passo|dia|teste
        a próxima|versão|vez|etapa
        os arquivos|estão|foram|do
        as configurações|estão|foram|do
        fazer uma|pergunta|alteração|revisão
        fazer um|teste|pedido|backup
        salvar o|arquivo|texto|projeto
        abrir o|arquivo|aplicativo|link
        fechar o|aplicativo|teclado|painel
        testar a|conexão|versão|chave
        corrigir a|frase|ortografia|pontuação
        área de|transferência|trabalho|edição
        barra de|espaço|ferramentas|navegação
        chave da|api|conta|aplicação
        motor de|busca|correção|previsão
        previsão de|tempo|palavras|chuva
        o agente|chegou|informou|responsável
        agente de|saúde|trânsito|segurança
        eu não sei|se|como|onde
        eu não consigo|fazer|entender|encontrar
        eu não quero|mais|isso|ir
        eu acho que|sim|não|precisa
        eu preciso de|ajuda|tempo|dinheiro
        eu preciso fazer|isso|um|uma
        eu quero saber|como|se|mais
        eu quero fazer|isso|um|uma
        eu vou fazer|isso|agora|amanhã
        eu vou tentar|novamente|resolver|fazer
        eu estou com|fome|sono|dúvida
        eu estou tentando|resolver|fazer|entender
        eu tenho uma|dúvida|ideia|pergunta
        eu tenho que|fazer|ir|resolver
        eu gostaria de|saber|fazer|comprar
        você pode me|ajudar|enviar|explicar
        você pode fazer|isso|agora|uma
        você sabe como|fazer|funciona|resolver
        você tem que|fazer|ver|esperar
        você quer que|eu|isso|a
        como eu faço|para|isso|agora
        como posso fazer|isso|um|uma
        não sei se|vou|é|tem
        não sei como|fazer|resolver|funciona
        não tem como|fazer|resolver|saber
        não precisa de|mais|ajuda|nada
        não está funcionando|direito|bem|aqui
        não deu para|fazer|ver|resolver
        a gente vai|fazer|ver|tentar
        a gente pode|fazer|tentar|resolver
        vamos fazer um|teste|backup|projeto
        vamos fazer uma|alteração|análise|revisão
        vamos continuar com|o|a|isso
        vamos tentar resolver|isso|o|agora
        pode ser que|sim|não|funcione
        o que você|acha|quer|precisa
        o que eu|faço|quero|preciso
        o que aconteceu|com|aqui|ontem
        qual é o|valor|nome|problema
        qual é a|versão|diferença|melhor
        quanto tempo demora|para|isso|até
        gostaria de saber|como|se|qual
        mais uma vez|obrigado|vou|isso
        de vez em|quando
        a partir de|agora|hoje|amanhã
        por meio de|um|uma
        no final de|semana|ano|mês
        durante o dia|todo|inteiro|de
        até o momento|não|está|foi
        antes de continuar|preciso|vamos|quero
        depois de instalar|o|a|teste
        atualizar o aplicativo|para|agora|novamente
        baixar a versão|mais|atual|nova
        gerar o arquivo|APK|final|de
        gerar um novo|APK|arquivo|relatório
        corrigir o erro|de|no|da
        corrigir a ortografia|do|da|automaticamente
        melhorar a correção|ortográfica|automática|de
        melhorar a precisão|dos|da|das
        melhorar a velocidade|de|do|da
        aumentar a altura|da|das|do
        na barra de|ferramentas|espaço|sugestões
        na área de|transferência|trabalho|edição
        tocar na tecla|de|espaço|Enter
        pressionar a tecla|de|Enter|espaço
        no campo de|texto|pesquisa|senha
        o sistema de|atualização|correção|notificações
        o motor de|correção|previsão|busca
        o código do|projeto|aplicativo|teclado
        o código fonte|do|da|está
        a nova versão|do|da|está
        a versão atual|do|da|é
        o botão de|colar|atualizar|configuração
        o botão da|área|barra|tela
        a tela de|configurações|atualização|teste
        a chave da|API|conta|aplicação
        a api do|Gemini|GitHub|Google
        usar a api|do|da|para
        no repositório do|GitHub|projeto|aplicativo
        o banco de|dados
        conexão com o|servidor|banco|MongoDB
        no servidor de|produção|teste|aplicação
        o arquivo de|configuração|log|texto
        o painel de|controle|administração|configuração
        o consumo de|energia|memória|bateria
        a duração da|bateria|viagem|carga
        a corrente de|carga|descarga|carregamento
        a potência do|painel|motor|carregador
        o painel solar|está|carrega|gera
        a energia solar|é|pode|funciona
        a carga da|bateria|bicicleta|mochila
        a bateria do|celular|aparelho|telefone
        a rota de|bicicleta|viagem|ônibus
        o pneu da|bicicleta|frente|traseira
        o preço do|produto|celular|combustível
        o valor da|compra|conta|assinatura
        o resultado do|teste|jogo|trabalho
        o jogo do|Corinthians|Cruzeiro|Flamengo
        o time do|Corinthians|Cruzeiro|Flamengo
        a próxima etapa|é|será|do
    """.trimIndent().lineSequence().associate { line ->
        val parts = line.split('|')
        parts.first() to parts.drop(1)
    }

    private val model = EditorialBigramIndex(rules)
    internal val count: Int get() = rules.size
    internal val inferredCount: Int get() = model.inferredCount

    fun predict(previous: List<String>, prefix: String): List<String> = model.predict(previous, prefix)
}
