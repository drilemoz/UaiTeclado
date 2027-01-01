# Uai Teclado — 0.8.61

## 0.8.61 — Correção automática e desfazer colagem

Correção automática mais forte e Desfazer para colagens.
- O teclado procura no dicionário inteiro a correção claramente dominante, mostra-a na barra e a aplica no espaço; trocas só no final da palavra são preservadas.
- Em teste sintético, as correções certas passaram de 19–39% para 40–73%; palavras raras alteradas indevidamente subiram de 71 para 105 em 3.816.
- Desfazer remove a última colagem e restaura o texto que estava selecionado; cobre também colagens pelo menu do app com 12 ou mais caracteres, se ainda estiverem antes do cursor.
- Build Gradle completo, lint e teste no aparelho pendentes.

## 0.8.60 — Lista pessoal incluída

Lista pessoal incluída no teclado.
- A lista de palavras e nomes vem no APK e entra no dicionário pessoal na primeira abertura, sem duplicar. Termos excluídos depois não voltam, salvo se os dados do app forem apagados.
- Frases aprendidas continuam aparecendo na barra quando há termos pessoais com o mesmo começo.
- A lista fica legível no código e no APK.
- Build Gradle completo, lint e teste no aparelho pendentes.

## 0.8.59 — Importar lista no dicionário

Importação de lista no dicionário pessoal.
- Novo “Importar lista TXT”: um item por linha, grafia mantida, sem duplicar, com resumo de adicionados, ignorados e recusados.
- Nomes e expressões com espaço, ponto, hífen ou número passam a ser aceitos por escolha manual; não são aprendidos sozinhos.
- Limite do dicionário pessoal: 1.500 termos (antes 500).
- Tela em Compose não compilada; build Gradle completo, lint e teste no aparelho pendentes.

## 0.8.58 — Voz online e novos comandos

Ditado: voz online opcional, dicionário pessoal e novos comandos.
- Nova opção “Preferir voz online” (desligada por padrão).
- No Android 13 ou superior, com reconhecimento no aparelho, até 50 palavras do dicionário pessoal são indicadas ao serviço de voz; o suporte varia.
- Novos comandos: apagar frase, desfazer (último trecho ditado) e enviar (só em campos com ação Enviar). Exigem “Comandos de voz” ligado.
- Build Gradle completo, lint e teste no aparelho pendentes.

## 0.8.57 — Melhorias no ditado

Ditado por voz: pausas, pontuação e painel.
- O reconhecimento reinicia mais rápido (0,1 s em vez de 0,35 s) e pede 2,5 s de silêncio antes de encerrar uma frase; o serviço de voz pode ignorar esse pedido.
- Com a pontuação ligada, no Android 13 ou superior o app pede pontuação automática ao serviço de voz.
- Painel maior, com duas linhas mostrando o fim do que foi falado; o botão “P: sim/não” virou “.,?”.
- Build Gradle completo, lint e teste no aparelho pendentes.

## 0.8.56 — Visual no estilo iOS

Novo visual inspirado no teclado do iPhone.
- Cores claras e escuras no estilo iOS, teclas com sombra inferior e letras em peso regular. “Automático” usa essas cores; as cores do Android viraram a opção “Cores do Android”.
- Todos os ícones da barra foram redesenhados em linha fina; Shift, apagar e Enter passam a usar ícones próprios.
- Nomes abaixo dos ícones desligados por padrão (Aparência → Nomes dos atalhos). Quem já escolheu mantém a escolha.
- Enter de nova linha em cinza; ações como Ir e Buscar em azul.
- Build Gradle completo, lint e teste no aparelho pendentes.

## 0.8.55 — Barra completa em mais campos

Ferramentas de escrita e voz em mais campos.
- Traduzir, Melhorar, Corrigir e Voz passam a aparecer em campos de busca, barra de endereço e campos que dispensam sugestões, como no Chrome.
- Continuam ocultas em senhas, navegação anônima e campos numéricos.
- Nada é enviado sem toque e autorização. Alguns apps podem não permitir substituir o texto.
- Build Gradle completo, lint e teste no aparelho pendentes.

## 0.8.54 — Ajudas de digitação por padrão

Ajudas de digitação ativadas por padrão.
- Passam a vir ligadas: frases recorrentes, aprendizado por aplicativo, atalhos de texto, renovação de palavras aprendidas e aprendizado de siglas e abreviações.
- A memória de frases guarda trechos digitados no aparelho, sem criptografia adicional. Campos de senha e privados continuam de fora.
- Quem já ligou ou desligou uma opção mantém a escolha; “restaurar recursos recomendados” liga as novas.
- Seguem desligados: deslize (experimental), histórico de edição, área de transferência, endereços, comandos de voz e som.
- Build Gradle completo, lint e teste no aparelho pendentes.

## 0.8.53 — Memória de frases

Frases repetidas passam a ser lembradas.
- Tocar numa sugestão não interrompe mais a frase que está sendo aprendida.
- Uma palavra fora do dicionário (como “hashtags”) não descarta mais a frase. Erros ortográficos já catalogados continuam de fora.
- A opção “Aprender frases recorrentes” continua desligada por padrão; a sugestão surge após três repetições.
- Build Gradle completo, lint e teste no aparelho pendentes.

## 0.8.52 — Correção com Gemini mais completa

Correção com Gemini mais completa.
- Corrigir passa a revisar o parágrafo atual inteiro, e não só a frase do cursor. Uma seleção continua tendo prioridade; parágrafos acima de 4.000 caracteres usam a frase.
- Instrução de correção mais detalhada, sem o incentivo a manter o texto como está.
- Na correção, os modelos Flash-Lite compatíveis usam raciocínio leve (antes mínimo ou nenhum), o que pode consumir mais tokens e tempo.
- Como o trecho enviado mudou, a autorização de envio é pedida novamente.
- Qualidade com a API real não testada; build Gradle completo, lint e teste no aparelho pendentes.

## 0.8.51 — Lista única, emoticons e atalhos

Área de transferência em lista única, emoticons compactos e um atalho a mais.
- Área de transferência: removidos os filtros Todos, Fixados e Recentes e os títulos entre os grupos. Fixados (marcados com 📌) ficam acima; os demais continuam expirando em até 1 hora.
- Emoticons de texto curtos passam a dividir a linha em até 6 colunas; os longos seguem em linha própria. A ordem por uso não muda.
- A barra aceita até 6 atalhos além do Menu (antes 5). Escolha o novo em Aparência → Barra de ferramentas.
- Build Gradle completo, lint e teste no aparelho pendentes.

## 0.8.50 — Reserva para a lista de municípios

Build não falha mais quando o IBGE recusa o download.
- A lista de municípios passa a usar uma cópia pública fixada (commit e SHA-256) quando a API do IBGE não responde, como no HTTP 403 do build 148.
- A lista nacional continua incorporada ao APK, com a mesma validação de antes.
- Primeira publicação prevista das mudanças de 0.8.47 a 0.8.49. Build Gradle completo, lint e teste no aparelho pendentes.

## 0.8.49 — Correção da compilação

Correção da compilação Android.
- Chave de fechamento fora do lugar em UaiImeService.kt impedia a compilação (compileDebugKotlin). O erro já existia na 0.8.46.
- Esta é a primeira compilação prevista com as mudanças de 0.8.47 (emojis em lista única, “‹ Voltar”, toque nas letras) e 0.8.48 (previsão de palavras).
- Código de produção sem Compose conferido com android.jar 36 e substitutos das bibliotecas externas. Build Gradle completo, lint e teste no aparelho pendentes.

## 0.8.48 — Previsão de palavras e acentos

Previsão de palavras melhor para quem digita sem acento.
- Falta de acento deixa de rebaixar a sugestão: “musi” oferece “música”, “prox” oferece “próximo”.
- Grafias sem acento muito raras do corpus, como “numero” e “musica”, deixam de ocupar a barra quando a forma acentuada é ao menos 20 vezes mais frequente.
- No meio da frase, sem contexto conhecido, a barra oferece “que, de, e” em vez de “Eu, Olá, Tudo”.
- Medição em 3000 palavras frequentes, sem contexto: palavras com acento visíveis até a 4ª letra passaram de 86,2% para 91,8%.
- Compilação Android, lint e teste no aparelho pendentes.

## 0.8.47 — Emojis por uso e toque nas letras

Emojis em lista única e toque mais tolerante nas letras.
- Removidos os filtros do painel de emojis (Recentes, Favoritos, Usados, Todos e categorias). Todos os emojis e emoticons aparecem juntos, dos mais usados para os demais, na ordem definida ao abrir o painel. A busca continua disponível. Favoritos continuam alimentando a linha rápida.
- Botão de saída do painel renomeado para “‹ Voltar”.
- Letras A e L passam a responder ao toque no recuo lateral da segunda linha, antes sem resposta. O desenho das teclas não muda.
- Com digitação por deslize ativa, um escorregão entre apenas duas teclas insere a letra tocada em vez de descartar o toque.
- Compilação Android, testes JUnit e teste no aparelho pendentes.

## 0.8.46 — Painel de emojis compacto e retorno às letras

Reorganização do painel de emojis e emoticons.
- Botão “‹ Letras” destacado com descrição de acessibilidade explícita e saída independente da autorização de inserir emojis; callbacks antigos continuam bloqueados pela geração do painel. O retorno usa a navegação normal para ABC.
- Remove a barra geral apenas enquanto o painel de emojis está aberto, reaproveitando sua altura para a lista. Busca, apagar e captura continuam disponíveis no cabeçalho. O botão × fecha a busca e restaura as categorias; apagar durante a busca continua atuando apenas sobre a consulta.
- Categorias compactas em grade responsiva, até seis colunas; emojis em até dez colunas, células de 44 dp de altura, emoticons com linhas próprias e reflow pela largura medida. Mantém favoritos, recentes, frequentes e seleção de vários emojis sem fechamento automático.
- Preserva o restante do teclado, configurações, dicionários, aprendizado, SDK 36, identidade, assinatura e workflow. Compilação Android completa e teste físico pendentes.

## 0.8.45 — Ajudas de escrita ativadas por padrão

Ativa por padrão as ajudas de escrita offline da versão anterior e amplia os padrões do aprendizado local.
- Sugestões, autocorreção ortográfica e de acentos, correção contextual, pontuação/espaçamento, maiúsculas, dois espaços para ponto, tolerância adaptativa, compensação de letras vizinhas e digitação rápida continuam ligados. Nível equilibrado e tolerância inicial de 70% preservados.
- Aprendizado de palavras, frequência, correções recorrentes, pares de palavras e contagens de toques passa a iniciar ligado; pontuação no ditado também. Preferências explicitamente salvas continuam respeitadas. Dados de aprendizado permanecem locais e sujeitos às proteções existentes.
- Ajustes > Digitação e sugestões > Ativar recursos recomendados: ação explícita para ligar essas ajudas e restaurar o nível equilibrado sem apagar dicionários, aprendizado ou ajustes visuais. Mantém opcionais a memória de expressões completas, perfis por aplicativo, aprendizado de endereços, histórico de clipboard e funções experimentais. IA continua sob ação manual.
- SDK 36, identidade, workflow, layout, coletor e léxico preservados. Compilação Android e teste físico pendentes.

## 0.8.44 — Correção contextual automática offline

- Nova opção Correção contextual automática em Digitação e sugestões, habilitada por padrão quando a pontuação inteligente e a autocorreção estão ativas no modo equilibrado/agressivo. Reutiliza regras lexicais de separação, união e espaços duplicados; amplia a revisão de construções explícitas (mas/mais, mal/mau, crase, conectores e porquês). Ambiguidades permanecem como sugestões manuais.
- Vírgulas automáticas em saudações e vocativos selecionados. Interrogação em perguntas curtas com início conhecido somente ao inserir nova linha, não ao digitar espaço nem ao enviar uma ação IME. Espaço depois de ponto antes de letra maiúscula em contexto de prosa restrito; preserva URLs, decimais, identificadores e campos não linguísticos. Maiúsculas no início de frases também podem ser solicitadas ao editor em campos de texto comum sem flags de capitalização. Mantém as preferências de dois espaços, capitalização, acentos e ortografia. Acrescenta a regra explícita alcool → álcool.
- Reutiliza transações de edição com recuperação e desfazer por Apagar; rejeições de correções contextuais não alimentam o aprendizado de erros ortográficos. Mantém o layout, motor de toque, diagnóstico, assinatura, workflow e SDK 36. 74 testes Python e 12 subtestes aprovados; verificação Kotlin/JVM isolada das novas regras, desfazer e 132 autocorreções revisadas aprovada. Compilação Android completa e homologação no dispositivo pendentes.

## 0.8.43 — Segunda expansão do vocabulário offline

Expansão editorial offline do vocabulário, mantendo as prioridades anteriores.
- 1.646 novas palavras e flexões (base editorial: 13.146), incluindo eletrônica, ciclismo, programação, edição de vídeo, compras e verbos do cotidiano.
- 633 novos termos complementares de marcas, serviços e tecnologia (lista tecnologia.txt: 1.249), preservando a grafia dos nomes. Vocabulário complementar indexado: 1.919 entradas distintas.
- 688 novos pares de sugestões: 268 registros manuais selecionados e 420 variantes geradas de troca ou omissão de letras, sem frequências fictícias. Exemplos: tamanbi → tamanho, configurcao → configuração, porquie → porque, aliexprss → AliExpress, gbaord → Gboard. Não se adicionam regras de autocorreção obrigatória.
- Mantém as 132 autocorreções revisadas existentes, o carregador, as preferências, a interface, o coletor de erros, SDK 36 e workflow. Não inclui conversas completas nem dados pessoais. Validação Kotlin/JVM isolada do carregamento e das 132 autocorreções, integridade das 2.964 variantes, seis sugestões e seis marcas aprovada. Compilação Android e teste no dispositivo pendentes.

## 0.8.42 — Expansão do dicionário e correções de digitação

Expansão do vocabulário offline, inspirada em erros de digitação observados em conversas e complementada por revisão editorial independente. Não contém mensagens completas, dados de contato nem frequências atribuídas ao usuário.
- 254 novos termos de tecnologia, comércio, marcas, ferramentas, aplicativos e projetos, incluindo AliExpress, Temu, Gboard, AccuBattery, Google Drive e YouTube Studio. A grafia oficial é oferecida na barra de sugestões; marcas não são forçadas como autocorreção.
- 263 novas palavras e flexões da base editorial portuguesa, relacionadas a digitação, desenvolvimento, vídeo, eletrônica, energia e ciclismo.
- 138 novos pares de correção: 105 erros revisados e 33 sugestões manuais (por exemplo, alcace → alcance, atualmete → atualmente, meljoria → melhoria; difito → digito, porqie → porque, aliexpres → AliExpress). Erros ambíguos ficam como alternativas, sem nova regra de substituição automática. Preserva as proteções existentes para palavras conhecidas, campos sensíveis, abreviações intencionais e preferências de correção.
- As tabelas usam o carregador e os índices offline existentes. Sem alteração do corpus FrequencyWords, da interface, da sensibilidade, do coletor de erros, do SDK 36, da identidade ou do workflow.
- Validação isolada Kotlin/JVM do carregamento real e do motor: 132 pares revisados (incluindo os 27 anteriores), sete sugestões de marcas e oito sugestões manuais aprovados. Testes de regressão adicionados ao conjunto JUnit. Compilação Android completa e teste físico pendentes.

## 0.8.41 — Menu compacto e caracteres especiais

- Menu expandido substitui rolagem horizontal por grade de até seis colunas, calculadas pela largura disponível e quantidade de ferramentas. Ícones de 17 dp, rótulos de 9 sp e células de 44 dp; barra principal mantém dimensões anteriores. Mantém ferramentas habilitadas, ordem personalizada, Captura, Organizar e Fechar. A última linha conserva o alinhamento das colunas.
- Página de 26 caracteres especiais: ordinais, graus, sobrescritos de 0 a 9, frações, operadores matemáticos, marcas comerciais e outros. Navegação 123 > #+= > ºª° > 123, com ABC sempre disponível. Mantém os símbolos anteriores e o rodapé da 0.8.40.
- Pressão longa nas teclas numéricas da página 123 oferece sobrescritos, graus, ordinais e frações, usando o mesmo mecanismo de toque longo dos acentos. Campos estritamente numéricos, telefone e data mantêm o teclado restrito.
- Mantém sensibilidade, motor de sugestões, coletor de erros, SDK 36, assinatura e workflow. 74 testes Python e 39 métodos de teste Kotlin/JVM isolados (harness local com substituto de JUnit) aprovados. Compilação Android completa e validação visual e de toque no aparelho pendentes.

## 0.8.40 — Precisão e velocidade de digitação

Melhora da tolerância ao toque e da fluidez de digitação, preservando layout e correções de estabilidade da 0.8.39.
- Ajustes > Digitação e sugestões > Sensibilidade e digitação rápida: tolerância de 0–100% (70% inicial), área de toque adaptativa, priorização de digitação rápida, compensação de erros de teclas vizinhas e aprendizado opcional dos toques. A tolerância adicional atua na soltura de letras, limitada pelo tamanho da célula; não altera dimensões visuais nem teclas de ação. A prévia ampliada aguarda 110 ms no modo rápido e é suprimida em sequências de até 180 ms entre toques; acentos por pressão longa continuam disponíveis.
- Ajusta os indícios geométricos de letras vizinhas. Com autocorreção ortográfica ativa em nível equilibrado/agressivo, campo de texto comum, palavra desconhecida em minúsculas de 5–20 letras, cursor consistente e alternativa única com indício forte, reutiliza a validação lexical e de frequência existente no fechamento da palavra. Preserva palavras conhecidas, dicionário pessoal, nomes/locais protegidos, campos privados, correções editoriais anteriores e desfazer via Apagar. Não faz busca difusa nova durante a inserção. A compensação não é garantia de corrigir todo erro; demais alternativas continuam manuais.
- Aprendizado de toques opcional (desativado inicialmente), a partir de escolhas explícitas de sugestões, sem guardar texto completo ou coordenadas. Usa o perfil local existente, agora também habilitável diretamente em Digitação; limpar perfil continua disponível em Sugestões pessoais.
- Diagnóstico: contadores de solturas de letras recebidas, aceitas, fora da área, ignoradas, recuperadas, com indício vizinho, gestos cancelados e deslizamento/longa pressão. Contadores agregados em memória, não coletados em campos privados. Aceitação de toque não implica sucesso do editor; consultar também commitText e latências existentes.
- Mantém SDK 36, assinatura, workflow, layout e coletor persistente de erros. 73 testes Python e 47 métodos de teste Kotlin/JVM executados localmente (harness isolado com substituto de JUnit; inclui regras de toque, diagnóstico e motor lexical com os assets reais). Compilação Android completa, comparação de latência com Gboard e homologação física pendentes.

## 0.8.39 — Correção do teste de layout no GitHub

- Corrige o teste JVM KeyboardLayoutRulesTest.punctuationConsistentAndOnlyOneReturn, que ainda exigia vírgula no modo ABC e interrompeu a execução 139 do GitHub (826 testes, uma falha).
- Valida a mesma regra de rodapé usada pela interface em todas as 12 combinações de páginas de texto e preferências; confere rótulos, Enter único, pesos positivos e posições de ponto e Enter. Remove duas funções auxiliares obsoletas sem uso na interface.
- Mantém o layout da 0.8.38, o coletor de erros, as correções do IME, SDK 36, assinatura e workflow. Nenhum teste foi desativado. A nova execução completa do GitHub e o teste no aparelho permanecem pendentes.

## 0.8.38 — Limpeza do rodapé e foco por página

Ajuste de layout para reduzir redundâncias entre as páginas do teclado.
- Remove emoji e vírgula do rodapé do modo ABC. O rodapé de letras fica com 123, espaço, ponto e Enter, ampliando o espaço sem alterar as teclas principais.
- Mantém emoji e vírgula apenas nos modos 123 e símbolos. Remove a engrenagem redundante do rodapé numérico/simbólico; os ajustes continuam acessíveis pelo menu superior e pelos atalhos já existentes.
- Oculta a barra de sugestões enquanto o teclado estiver nas páginas 123 e símbolos, evitando palavras em contexto numérico. As sugestões continuam ativas no modo ABC quando permitidas pelo campo.
- Preserva posições de ponto, espaço, apagar e Enter, bem como o restante das funcionalidades, dicionários, coletor de erros, assinatura e SDK 36. Testes Python de versão/componentes e novas regras de layout atualizados. Compilação Android completa e validação no Moto G60 pendentes.

## 0.8.37 — Correção do crash na criação do teclado

Correção pontual do crash confirmado no Android 12 pelo coletor de erros da 0.8.36 (219): cinco NullPointerException em UaiImeService.onCreateInputView:492, antes de ROOT_CREATE_DONE. O mesmo padrão já estava presente na 0.8.35.
- Remove o receptor implícito LinearLayout.apply na criação da raiz e usa newRoot explicitamente. O handler de uma View ainda não anexada pode ser nulo e ocultava o handler do serviço. Renomeia o handler do serviço para mainHandler e mantém todas as operações de agendamento e cancelamento nele.
- Preserva a ordem de aposentadoria da raiz anterior, montagem, insets, proteção contra renderização duplicada e coletor persistente. Não modifica motor de sugestões, dados, permissões, assinatura ou SDK 36.
- Adiciona teste estático de regressão à suíte de componentes e inclui essa suíte no workflow existente. 73 testes Python aprovados. Reprodução isolada Kotlin/JVM com substituto Java de View.getHandler() nulo confirma falha do padrão anterior e sucesso da correção. Os 19 testes JVM isolados da entrega anterior (ciclo de vida, renderização e diário de erros, sem alterações nessas classes) também executados novamente. Compilação Android completa e validação no Moto G60 pendentes.
- Após instalar, testar abertura, fechamento, troca de editor, retorno ao teclado e ausência de sobreposição. Caso ocorra novo erro, recolher diagnóstico e verificar os registros da versão 0.8.37 (220); o histórico antigo permanece disponível.

## 0.8.36 — Estabilidade da abertura e coletor de erros persistente

Correção de estabilidade após regressão de abertura do teclado na 0.8.35 (218).
- A montagem inicial da interface passa a ocorrer em onStartInputView mesmo antes de onWindowShown, desde que haja sessão ativa. Android continua responsável por exibir/ocultar a raiz atual; apenas raízes aposentadas são ocultadas e esvaziadas. Redesenhos comuns permanecem bloqueados enquanto a janela está oculta. O agrupamento de pedidos reentrantes, cancelamento de callbacks e checagem da raiz atual continuam ativos.
- Ajustes > Diagnóstico > Coletor de erros: registra automaticamente as etapas da abertura/fechamento do serviço IME, PID, data/hora e versão, além de exceções não tratadas, falhas de renderização e falhas notificadas dos dicionários. O histórico local persiste após reinício do processo, com até quatro arquivos rotativos de 48 KiB cada. Os registros são gravados em etapas do ciclo de vida, não por tecla; mensagens de exceção, argumentos, texto do editor e traces brutos do Android são excluídos. O manipulador fatal preserva o tratamento normal de crashes pelo Android.
- Recolher erros, ver/ocultar, copiar, compartilhar e apagar registros locais. Compartilhamento do diagnóstico completo reúne contadores e histórico. Android 11+ informa até 12 encerramentos disponíveis do próprio aplicativo, incluindo crash, ANR, baixa memória e outros motivos, sem acesso ao logcat global. O histórico do sistema pode conter versões anteriores e não é apagado pelo botão local. A coleta é local e não transmite automaticamente.
- Motor adaptativo, dicionários, aprendizado, configurações, identidade, SDK 36, assinatura e workflow preservados. 19 métodos de teste Kotlin/JVM isolados (harness local com substitutos de JUnit) e 72 testes Python aprovados. Compilação Android completa, homologação física e confirmação da causa do fechamento pendentes. Se ainda fechar, abrir o aplicativo de ajustes e compartilhar o relatório completo após reproduzir.

## 0.8.35 — Correção emergencial — janela duplicada

Correção emergencial de estabilidade após captura mostrando duas cópias do teclado no Android 12.
- Bloqueia reconstruções da interface quando não existe sessão ativa e visível. Agrupa pedidos reentrantes em uma única atualização posterior e cancela essa atualização ao encerrar a sessão.
- Oculta a raiz anterior antes de cancelar voz, sugestões e interações de teclas na troca de editor/fechamento. Ao reabrir, reconstrói a interface atual. Ao substituir a raiz, remove os filhos e o listener de insets antigos; callbacks de insets só atuam na raiz atual. Não altera gravidade, posição ou flags da janela gerenciada pelo Android.
- Diagnóstico local de janela: contadores de aberturas, fechamentos, raízes criadas/aposentadas, sessões de interface e reconstruções concluídas, bloqueadas ou agrupadas. Sem texto digitado, conteúdo do editor ou identificação do aplicativo. Disponível em Ajustes > Diagnóstico, com reset e compartilhamento existentes.
- Mantém o motor adaptativo da versão 0.8.34 (10/10 etapas de implementação), backups, configurações, SDK 36, workflow e identidade de assinatura. Versão corretiva isolada, sem nova etapa da fila adaptativa.
- Cinco cenários Kotlin/JVM do estado de renderização aprovados em harness local e 72 testes Python aprovados. Testes JUnit novos incluídos para CI; compilação Android completa, validação física e causa de eventual superfície residual do compositor ainda pendentes.

## 0.8.34 — Motor adaptativo — etapas 9 e 10/10

Etapas 9 e 10 de 10 da fila adaptativa, reunidas na entrega 0.8.34.
- Central de inteligência em Sugestões pessoais, com contagens reais de palavras, pares, correções, expressões, perfis, registros dos perfis e dicionário pessoal. Atualiza após persistência do aprendizado.
- Backup integrado explícito de até 16 MiB em UTF-8, com frequência, pares, correções, expressões portáveis e perfis por aplicativo. Valida integralmente o arquivo antes de pedir confirmação; restaura perfis por último e exige novas confirmações locais para autocorreções importadas. Substitui as bases correspondentes, não mescla. Preserva os backups individuais antigos. Exclui números nas expressões, marcadores sensíveis, dicionário pessoal (incluindo contatos), configurações, toques e clipboard; não é criptografado, contém identificadores de aplicativos e os filtros não garantem anonimização. Exportação e leitura de arquivos em dispatcher IO; as cópias das bases e restauração permanecem no thread proprietário das memórias.
- Otimização: feedback de expressões calcula chaves candidatas diretamente em vez de percorrer todos os registros. Mantém as regras de contexto e reforço. Contagens de expressões e perfis evitam cópias de listas apenas para consultar tamanhos. Mantém limites de memória, índices imutáveis e gravação agrupada anteriores.
- Fila: 10/10 etapas com implementação em código; homologação pendente. SDK 36, assinatura e workflow preservados. Compilação Android completa, restauração real no dispositivo e medições de latência/RAM pendentes. O problema de remoção de ícones da tela inicial pertence à investigação do Uai Sentinela, não foi alterado neste projeto.

## 0.8.32 — Motor adaptativo — etapas 7 e 8/10

Etapas 7 e 8 de 10 da fila adaptativa, reunidas na entrega 0.8.32.
- Seletor individual de e-mail ou celular do Android na tela Dicionário pessoal: consulta apenas o detalhe escolhido, sem permissão READ_CONTACTS ou varredura da agenda. Exige conferir e salvar manualmente. Aceita formatação brasileira e prefixo +55, normalizando para DDD + nove dígitos. Telefones continuam exclusivos de campos de telefone, após cinco dígitos; não há aprendizado automático de números. Mantém as sugestões de domínios de e-mail e os bloqueios em campos privados.
- Opção Priorizar contatos utilizados, desativada por padrão: conta escolhas explícitas bem-sucedidas de e-mails e celulares já salvos, com frequência e recência locais. Desligar pausa novas contagens, sem apagar as anteriores. Não registra nomes de contatos nem importa a agenda em massa. Cadastros e contagens permanecem locais, sem criptografia adicional.
- Importação explícita de texto UTF-8 de até 512 KiB pelo seletor de arquivos, com processamento fora da thread principal, prévia de até 100 palavras ordenadas por ocorrências, seleção individual e confirmação. Ignora linhas com números, e-mails, URLs e marcadores sensíveis, além de erros editoriais conhecidos. Filtros não garantem anonimização; revisar a prévia. Guarda apenas palavras selecionadas e suas contagens (até 100), não o arquivo nem frases completas. Mescla como termos aprendidos, sem substituir termos existentes ou expulsar registros; respeita os limites atuais de 500 termos totais e 300 automáticos. Permite limpar ou fixar os termos importados como antes.
- Fila: 8/10 (80% de implementação). Próxima entrega 0.8.34, central de inteligência/backup e otimização/revisão final. SDK, assinatura, workflow e formato de armazenamento preservados. Compilação Android completa, seletor nativo, interface e desempenho no aparelho ainda pendentes.

## 0.8.30 — Motor adaptativo — etapas 5 e 6/10

Etapas 5 e 6 de 10 da fila adaptativa, reunidas nesta entrega 0.8.30 (avanço de duas versões solicitado).
- Escolhas explícitas de palavras conhecidas reforçam o termo escolhido e reduzem a contagem de alternativas aprendidas oferecidas que completam o mesmo prefixo; não penalizam palavras de outro prefixo nem substituições ortográficas. Mantém a proteção de alternativas linguísticas e as regras anteriores de desfazer correções. O mesmo feedback passa a atuar nos perfis por aplicativo, inclusive pares e expressões, quando suas opções estão habilitadas.
- O dicionário pessoal registra usos de palavras salvas (até 100), com ordenação por frequência e recência dentro de cada grupo, mantendo prioridade dos termos manuais. A renovação opcional preserva termos fixados, endereços e abreviações intencionais, e remove uma palavra automática menos usada. Campos de endereço e telefone não recebem contagens de uso.
- Nova opção Aprender siglas e abreviações, desativada por padrão: siglas inéditas em maiúsculas de 2 a 8 letras exigem cinco observações completas; abreviações reconhecidas como vc exigem três escolhas explícitas do original. Não aprende automaticamente códigos alfanuméricos arbitrários, senhas, telefones ou texto colado; mantém as verificações de editor e consentimento anteriores. Termos intencionais podem ser apagados ou fixados no dicionário. Dados antigos de dicionário são restaurados com uso inicial 1; campos novos são locais e não integram o backup de frequência atual.
- Fila: 6/10 (60% de implementação); próxima entrega 0.8.32, etapas 7 e 8: preenchimento autorizado de contatos e aprendizado por arquivos TXT. SDK, assinatura e workflow preservados. Compilação Android completa, interação real com aplicativos e desempenho no aparelho ainda pendentes.

## 0.8.28 — Motor adaptativo — etapa 4/10

Etapa 4 de 10 da fila adaptativa: aprendizado por aplicativo.
- Adiciona perfis locais de frequência, pares de contexto e expressões por identificador do aplicativo informado pelo editor Android. A memória geral continua funcionando como antes e serve de fallback; as expressões confirmadas do perfil atual têm prioridade. Palavras e pares locais respeitam os filtros e reservas de alternativas do motor existente.
- Até oito perfis, com 300 palavras, 100 pares e 200 expressões cada (4.800 registros adicionais no total). Perfis menos recentemente atualizados cedem espaço a novos aplicativos; registros dentro dos perfis seguem a retenção adaptativa. Os índices permanecem imutáveis para o worker. Não há captura externa, envio de dados nem nova permissão.
- Opção Aprender por aplicativo, desativada por padrão, na seção Sugestões pessoais. Requer as respectivas opções de frequência, contexto e/ou expressões; mantém proteção de editores privados. Perfis são locais, sem criptografia adicional e ainda não integram os arquivos de backup. Desativar pausa; botão separado apaga os perfis, sem apagar a memória geral. Limpar ou substituir as bases gerais também limpa a categoria correspondente dos perfis; excluir expressão remove seus trechos nos perfis.
- Fila: 4/10 (40% de implementação). Próxima etapa: aprendizado com aceitação e rejeição. Compilação Android completa e teste de troca de aplicativos no aparelho pendentes.

## 0.8.27 — Motor adaptativo — etapa 3/10

Etapa 3 de 10 da fila adaptativa: previsão de frases longas e contexto.
- Expressões aprendidas passam de 8 para 14 palavras, contexto pessoal de 5 para 8 palavras e continuação de 3 para 8 palavras. A busca privilegia o contexto exato mais longo, depois frequência, comprimento e recência; não concatena previsões independentes. Mantém três ocorrências para habilitar a sugestão e exige escolha explícita, sem usar frases como evidência de autocorreção.
- Preserva os registros curtos e acrescenta somente o maior trecho verificado a cada fronteira de palavra, limitando a pressão sobre os 4.000 registros existentes. Janela máxima de leitura de expressões passa de 256 para 512 caracteres; a janela linguística continua em 96. Índice cancelável durante a construção no worker. Mantém consentimento, filtros de palavras, exclusão de campos privados e verificação do editor.
- Menu de mais sugestões mostra expressões em múltiplas linhas, inclusive as já oferecidas na barra, com os índices de seleção originais. A barra mantém a altura. Arquivo separado de expressões amplia o limite a 8 MiB e aceita registros antigos; continua excluindo números e marcadores sensíveis da exportação. Não há mudança de formato, assinatura, SDK ou workflow; versões antigas não restauram registros acima de seus limites.
- Inclui as grafias comuns cem, juntos e canal no vocabulário complementar, para não bloquear expressões válidas.
- Fila: 3/10 (30% de implementação). Próxima etapa: aprendizado por aplicativo. Compilação Android e teste físico pendentes; medir latência e legibilidade do menu em aparelhos reais.

## 0.8.26 — Motor adaptativo — etapa 2/10

Etapa 2 de 10 da fila adaptativa: retenção por frequência e recência.
- Palavras, pares de contexto e expressões deixam de descartar exclusivamente o registro mais antigo. Em capacidade máxima, o motor considera a metade menos recente, remove o registro de menor frequência e desempata pelo mais antigo. Assim preserva hábitos recorrentes e dá espaço para novos hábitos.
- Palavras e pares de contexto com mesma frequência priorizam o uso mais recente; frequência maior continua vencendo. Expressões mantêm a ordenação anterior por frequência, comprimento e recência. Contagens saturadas podem atualizar a ordem e invalidar o índice; repetições consecutivas saturadas continuam evitando gravações redundantes para palavras e pares.
- Mantém os limites de 3.000 palavras, 1.000 pares, 4.000 expressões, critérios de confirmação e formato de persistência/backup. A recência é a ordem dos registros, sem armazenar datas, horários ou identificadores. Não altera proteção de campos sensíveis, correção automática, permissões, assinatura ou workflow.
- Testes de retenção, lotação, desempate e restauração atualizados. Fila: 2/10 (20% de implementação desta rodada). Próxima etapa: previsão de frases e contexto mais longo. Compilação Android completa e homologação no aparelho pendentes.

## 0.8.25 — Motor adaptativo — etapa 1/10

Etapa 1 de 10 da fila de aprendizado adaptativo: ampliação da memória local e indexação inicial.
- Memória de frequência: 3.000 palavras; contexto: 1.000 pares; expressões: 4.000 sequências. As estruturas crescem conforme o uso, sem pré-alocar todos os registros; mantêm limites de segurança e formato de persistência anterior.
- Busca de começo de frases por índice de três caracteres normalizados, com ordenação por frequência, comprimento e recência em empates. Preserva acentos e snapshots imutáveis.
- Inclui vocabulário complementar de grafia exata no aprendizado de palavras e pares, sem alterar o corretor automático ou a proteção de campos privados.
- Limites de importação/exportação ampliados para suportar a memória; preservadas restrições de conteúdo sensível e o formato de arquivos anterior.
- Corrige os geradores de termos dos testes de capacidade do log 132 (dois caracteres variáveis eram insuficientes) e acrescenta testes de capacidade, arquivo, busca e termos técnicos.
- Fila: 1/10 (10% de implementação desta nova rodada; não mede conclusão global do aplicativo). Próximas etapas: 2. retenção por frequência e recência; 3. previsão de frases e contexto mais longo; 4. aprendizado por aplicativo; 5. reforço e rejeição de sugestões; 6. vocabulário novo personalizado e abreviações; 7. preenchimento autorizado de contatos; 8. importação de textos; 9. central de aprendizado e backup integrado; 10. armazenamento/indexação e desempenho em aparelho, revisão final de privacidade e regressões. Funcionalidades já existentes serão reaproveitadas e aprimoradas.

## 0.8.24 — Aprendizado preditivo e pesquisa

- Corrige Enter em pesquisas explicitamente identificadas, inclusive quando o editor também declara múltiplas linhas; em campos de linha única sem ação usa evento Enter, não nova linha literal. Mantém a flag NO_ENTER_ACTION.
- Adiciona vocabulário de cicloviagem e tecnologia, modelos de aparelhos e domínios de e-mail. Campos de pesquisa com NO_SUGGESTIONS recebem apenas vocabulário público local; autocompletar do aplicativo continua respeitado.
- Amplia memória opcional de frequência para 1.200 palavras e expressões para 1.500 sequências; sugere inícios e continuações de expressões e aprende pares de modelos conhecidos, com ordenação por repetição.
- Permite cadastrar manualmente celular brasileiro de 11 dígitos; sugere somente no campo de telefone após cinco dígitos, nunca aprende números automaticamente. Barra de sugestões disponível na página numérica. E-mails seguem o consentimento existente; domínios públicos completam o prefixo após @.
- Preserva configurações opt-in e bloqueios de privacidade, assinatura, SDK e workflow. Teste físico e compilação Android ainda necessários.

## 0.8.23 — Fechamento do teclado após Buscar

- Buscar: após uma ação de pesquisa padrão aceita pelo editor, solicita o fechamento do teclado ao Android, sem alterar a posição da janela, repetir a pesquisa ou inserir nova linha. A solicitação exige a mesma sessão visível e conexão. Ações personalizadas, Enviar, Próximo, OK e Enter multilinha preservam o comportamento anterior.
- Corrige preventivamente a permanência do teclado durante a transição para resultados, relatada no Mercado Livre no Android 12. A origem exata do deslocamento da janela ainda não foi reproduzida; validação física e compilação Android pendentes. SDK 36, assinatura, dependências e workflow preservados. Consulte docs/VALIDACAO-0.8.23.md.

## 0.8.22 — Gemini como revisor, sem responder ao texto

- Gemini: Corrigir e Melhorar (três alternativas) recebem uma política editorial explícita: não responder perguntas, executar pedidos ou resolver cálculos contidos no trecho; preservar a intenção. A política comum protege também as demais ações de escrita. O texto continua separado das instruções do sistema.
- Validação local heurística para correção, ortografia, melhoria, reescrita, tons e encurtamento: preserva sinais de pergunta e padrões interrogativos/pedidos em português; bloqueia respostas evidentes, respostas anexadas a perguntas simples e substituição de expressões aritméticas por resultados. Valida todas as alternativas e resultados reutilizados antes de expor ou memorizar; em caso suspeito, informa que nada foi substituído e oferece Refazer. A correção rápida possui uma verificação adicional. Cache de respostas em RAM usa nova chave de política, sem reaproveitar resultados anteriores.
- SDK 36, bases linguísticas, assinatura, dependências e workflow preservados. Consulte docs/VALIDACAO-0.8.22.md. Filtro estrutural não garante equivalência semântica; compilação Android e teste real do Gemini pendentes.

## 0.8.21 — Consolidação e homologação da fluidez

- Consolidação: seleção de sugestões acessa diretamente a barra ou o menu expandido, sem concatenar listas temporárias; mantém os índices, verificações e autoridade do contexto. Revisadas as proteções de cancelamento, gravação seletiva e compatibilidade API 26–32, sem alterar critérios de aprendizado ou ordem dos toques.
- Diagnóstico: registra o percentil 95 da idade da soltura até o início da ação, com 66 contadores agregados (0–64 ms e faixa a partir de 65 ms). Para a faixa superior, informa intervalo conservador até o máximo observado. Não guarda eventos individuais, coordenadas nem texto. Mantém média, máximo e contagem >=16 ms. Não mede o tempo até o caractere aparecer na tela.
- Homologação: docs/HOMOLOGACAO-0.8.21.md define a comparação no aparelho, sequência de 1.000 toques, critérios de aprovação, relatório e investigação de gargalos. Sete etapas de implementação revisadas, aprovação física e build Android pendentes. SDK 36, bases, permissões, dependências, assinatura e workflow preservados. Consulte docs/VALIDACAO-0.8.21.md.

## 0.8.20 — Memória e persistência do aprendizado

- Aprendizado: índices de frequência, pares e expressões mantêm somente evidências que atingiram o limiar de três observações. Observações abaixo do limiar não invalidam o índice se não houver descarte de entrada confirmada; confirmação, alteração de pontuação relevante, descarte de confirmado, limpeza e restauração continuam invalidando. Expressões confirmadas preservam a recência inclusive na saturação. Contagens fracas continuam armazenadas e exportadas; limites e classificação não mudam.
- Serialização: frequência, pares, correções e expressões escrevem diretamente no StringBuilder, sem strings intermediárias por registro; formato, ordem, acentos e compatibilidade dos backups preservados. Mantém gravações seletivas, agrupamento de 750 ms, descarte antes de limpeza/importação e serialização na thread principal para preservar a ordem. Sem introduzir gravações concorrentes sem homologação. SDK 36, bases editoriais, dependências, assinatura e workflow preservados. Consulte docs/VALIDACAO-0.8.20.md. Próxima etapa 0.8.21 (204), consolidação e homologação.

## 0.8.19 — Renderização gráfica e prévia mais econômicas

- Renderização: rastro de gestos usa revisão dos pontos visuais; só invalida quando há mudança aceita e reconstrói o Path apenas se a sequência mudou. Preserva amostragem, capacidade, ordem e decodificador. Tecla Enter cria diretamente o fundo final e configura ajuste do texto uma vez; insets são lidos uma vez por tecla, compartilhados entre fundo e padding. Prévia não cria fundo intermediário nem redefine texto idêntico; mantém janela, atraso de 50 ms e cancelamento.
- Diagnóstico: separa duração das solicitações de abrir/fechar a prévia (não mede quadro efetivo), sem amostras de campos privados. Feedback com força zero evita consulta ao sistema fora do diagnóstico explícito; mantém modo, intensidade, silêncio, compatibilidade API 26–32 e isolamento da API 33. Feedback continua síncrono; sem mudança de animação ou prioridade de threads. SDK 36, bases, dependências, workflow e assinatura preservados. Consulte docs/VALIDACAO-0.8.19.md. Build, perfil de frames/GC e teste físico pendentes. Próxima etapa 0.8.20 (203), memória e armazenamento.

## 0.8.18 — Motor de sugestões e compatibilidade da vibração

- Corrige o erro NewApi do log Android APK Release 127 (0.8.16): VibrationAttributes.createForUsage fica dentro de objeto específico anotado RequiresApi(33), invocado apenas no Android 13 ou superior. Mantém cache do atributo e fallback AudioAttributes para API 26–32; não desativa Lint nem altera SDK, assinatura ou workflow.
- Motor de sugestões: ordenação prévia de cada grupo imutável de contexto pessoal e parada após três candidatos elegíveis; validação lexical apenas após filtros baratos de prefixo e acento; checkpoints nas consultas pessoais e antes da verificação automática. Evita enumerar competidores de autocorreção quando o líder linguístico não aparece na barra. Preserva a ordem, critérios de confiança, dados e limites.
- Worker: reutiliza callbacks do executor e da entrega, mantendo uma solicitação pendente, uma em execução e uma entrega atual. Diagnóstico local separa espera de fila e entrega até callback UI, exclui solicitações substituídas antes do cálculo e resultados invalidados; cancelamento no fim do cálculo não conta como sucesso. Não mede o quadro visível nem a janela de agrupamento. Consulte docs/VALIDACAO-0.8.18.md. Lint/build Android e desempenho físico pendentes. Próxima etapa 0.8.19 (202), renderização gráfica.

## 0.8.17 — Comunicação com o editor e diagnóstico IPC

- Comunicação com o editor: feedback contextual compartilha seleção e janelas de texto apenas durante a validação preliminar do aprendizado. A aceitação de sugestões mantém uma nova leitura independente antes de editar; confirmação posterior também usa o editor original. Corrigir delimitadores sem token final evita a consulta à direita e o cálculo de candidatos. Mantém proteções de seleção, composição, recuperação, privacidade e ordem de soltura.
- Diagnóstico: separa duração da chamada commitText e das leituras de seleção, antes e depois do cursor no adaptador Android; inclui recusas e exceções sem repetir solicitações, não guarda texto e respeita o bloqueio de campos privados. As chamadas continuam síncronas; não mede o tempo até a letra aparecer nem todos os caminhos de edição.
- SDK 36, bases, dependências, assinatura e workflow preservados. Consulte docs/VALIDACAO-0.8.17.md. Próxima etapa: 0.8.18 (201), motor de sugestões. Build Android e homologação física pendentes.

## 0.8.16 — Motor de toques e controles uniformes

- Motor de toques: vírgula, ponto e dígitos/símbolos do painel numérico restrito usam o mesmo tratamento explícito de soltura e IDs de ponteiro dos controles. A ação de edição antecede o feedback; menus de toque longo de vírgula/ponto e ações acessíveis permanecem disponíveis. A chegada de outro dedo em tecla tratada interrompe também o toque longo de letras com acentos, não apenas o dos controles, sem cancelar toques simples. Saída da área cancela o hold, mas o toque que retorna pode inserir. Mantém limites físicos, tolerância Android e ordem de soltura; não transforma áreas vazias em teclas.
- SDK 36, bases linguísticas, permissões, dependências, workflow, assinatura e intervalos de sugestões preservados. Consulte docs/VALIDACAO-0.8.16.md; validação física e compilação Android pendentes. Próxima etapa 0.8.17 (200), comunicação com o editor.

## 0.8.15 — Diagnóstico de latência e otimização de sincronização

- Diagnóstico: mede idade do evento de soltura válido até a chamada da ação nas teclas com tratamento explícito (letras/símbolos e controles), usando uptime Android; não mede duração do dedo pressionado nem apresentação visual. Contabiliza chamadas commitText do adaptador de edição (recusas e exceções separadas), sem retry e sem conteúdo, excluindo campos privados. Cancelamentos cooperativos durante cálculo de sugestões passam a ser separados de falhas. Não cobre todos os caminhos de voz, acessibilidade ou gestos.
- Menos sincronização: leituras da geração de cache, do worker e do diagnóstico usam visibilidade volatile sem adquirir lock; mutações, publicação de resultado e acesso ao cache continuam protegidos. Feedback lê intensidade apenas uma vez por solicitação, sem alterar política de silêncio ou modo. Mantém IPC, ordem de soltura, intervalos de sugestões, serialização e feedback Android síncronos. SDK 36, bases, permissões, dependências, workflow e assinatura preservados.
- Programa de otimização: docs/PLANEJAMENTO-OTIMIZACAO-0.8.15.md detalha as etapas 0.8.16 a 0.8.21, critérios de avanço e protocolo de homologação física. Consulte docs/VALIDACAO-0.8.15.md para testes e limitações; compilação Android, perfil de desempenho e confirmação da perda de caracteres pendentes.

## 0.8.14 — Aprendizado mais leve e gravações seletivas

- Aprendizado: rejeições explícitas de correção e confirmação adaptativa dos toques publicam somente a chave pertinente, sem serializar as demais memórias na mesma ação. Demais chaves conservam o prazo fixo de 750 ms e a descarga de ciclo de vida; limpar/importar continua descartando escritas antigas. A publicação automática mantém identificação por chave. Serialização e apply continuam na thread principal para preservar a ordem das mutações e evitar ressuscitar dados apagados.
- Menos trabalho: escolhas contextuais validam cada palavra uma vez; feedback de expressões atualiza entradas no lugar sem copiar o mapa completo; sequências com menos de três palavras não fazem consultas lexicais inúteis. Preparação de sugestões reutiliza a elegibilidade de frequência e a proteção do prefixo apenas no escopo de uma solicitação, sem cache persistente de configurações.
- Diagnóstico: separa duração de serialização do aprendizado e publicação via SharedPreferences.apply (não mede o disco); agrega tempos sem conteúdo. SDK 36, bases, dependências, assinatura, workflow e cinco APKs preservados. Consulte docs/VALIDACAO-0.8.14.md. Compilação Android e latência no aparelho pendentes.

## 0.8.13 — Menos alocações durante os toques e retorno tátil

- Fluidez: o objeto de traçado e a geometria do deslize são criados somente após movimento acima do limiar Android; a prévia reutiliza um único callback cancelável. Toques de borda avaliam vizinhos físicos em fluxo, sem lista intermediária nem objetos Center, preservando limites, ordem e critérios; não retêm coordenadas entre toques. Evita criar o fundo visual intermediário das teclas que já recebem um fundo inset.
- Retorno tátil: reutiliza o último efeito de vibração conforme a intensidade e os atributos Android, sem mudar duração, amplitude, modo, volume ou política de silêncio. Diagnóstico separado para solicitação de vibração/som, sem amostras privadas; contadores UI acumulam em estruturas mutáveis protegidas e só criam snapshots imutáveis ao consultar o relatório. Chamadas Android continuam síncronas.
- Aprendizado contextual: par saturado que apenas muda a recência não invalida o índice de ranking, preservando ordem de descarte e armazenamento. Escritas agrupadas continuam na thread principal; sem mover persistência para outra thread sem validação de concorrência. SDK 36, bases, assinatura, workflow e dependências preservados. Consulte docs/VALIDACAO-0.8.13.md; build Android, perfil de GC e medições físicas pendentes.

## 0.8.12 — Resposta dos controles e diagnóstico do cursor

- Espaço, Enter e Apagar passam a tratar soltura explicitamente, com IDs independentes dos ponteiros e validação de limites/cancelamento. Preserva a ordem de soltura, ações acessíveis e toque longo do Espaço; Apagar mantém início de repetição em 380 ms e intervalo de 55 ms. Sobreposição entre letras e controles interrompe repetição/toque longo dos controles e traçado de gestos sem cancelar os toques simples; não emite clique extra ao soltar após repetição. Teclas auxiliares do painel numérico também adotam soltura explícita. Inserção/ação ocorre antes do feedback. Não altera o toque longo das letras nem a ordem dos caracteres.
- Diagnóstico de processamento das notificações de seleção do cursor, sem conteúdo e sem amostras privadas; mantém a política conservadora existente, sem ignorar callbacks divergentes ou de composição. Não mede a fila de entrega dos callbacks. Cancelamento de gestos sem trabalho quando não há traçado ativo.
- SDK 36, bases linguísticas, dependências, workflow e assinatura preservados. Consulte docs/VALIDACAO-0.8.12.md. Homologação Android e medição física pendentes.

## 0.8.11 — Capitalização e atualização visual mais econômicas

- Capitalização: um único callback pendente com prazo móvel de 120 ms após a última letra; evita remover e recriar mensagens do Handler a cada toque. Cancelamento explícito por mudança de página, sessão, configuração e Shift preservado. Consulta autoritativa nas situações incertas permanece síncrona; nenhuma mudança nas regras de maiúsculas.
- Barra de sugestões: ignora atualização de posições cujo texto e indicador de adição não mudaram; evita copiar extras idênticos e alterar visibilidade sem necessidade. Mudança de contexto continua fechando o menu expandido. Atualizações agrupadas não repetem a invalidação do worker quando a tarefa de leitura já está pendente. Mantém 65/40 ms, critérios de segurança, dados linguísticos, três posições e até 13 opções. Notificações de seleção potencialmente relevantes continuam sendo processadas.
- Diagnóstico local separa duração da consulta de capitalização e atualização das views de sugestões, sem conteúdo nem amostras privadas. Não mede o desenho efetivo do quadro nem a latência ponta a ponta. SDK 36, assinatura, workflow, dependências e bases preservados. Consulte docs/VALIDACAO-0.8.11.md; build Android e medição no aparelho pendentes. Próxima etapa: comparar diagnóstico no aparelho, investigar atraso de eventos de seleção e resposta das teclas de controle durante digitação simultânea.

## 0.8.10 — Menos consultas ao editor e diagnóstico dos controles

- Espaço e Enter: escopo único de cache de leitura durante a operação, reutilizando seleção e janelas quando possível; cache invalidado a cada mutação, inclusive recusas. Aprendizado sem candidato local válido não consulta o editor; confirmação de expressão após edição permanece obrigatória quando existe candidato. Apagar reutiliza leituras durante a tentativa de desfazer e fallback, preservando seleção, Unicode e modo privado.
- Histórico local experimental: se a captura inicial for inválida ou contiver objeto incorporado, executa a edição normalmente sem segunda captura inútil; mantém validação e limite anteriores. Diagnóstico agregado separa Apagar, ação Enter e captura de histórico, sem texto e sem amostras de campos privados. Não altera o intervalo de sugestões de 65 ms, ordem dos toques, regras linguísticas ou capitalização.
- Preservados SDK 36, identidade, assinatura, workflow, dependências, cinco APKs e bases editoriais. Consulte docs/VALIDACAO-0.8.10.md. Compilação e medidas reais no Android pendentes; próxima etapa: investigar atualização de seleção/capitalização e custo da barra com os diagnósticos do aparelho.

## 0.8.9 — Resposta dos toques simultâneos e prévia leve

- Fluidez: teclas de letras e símbolos rastreiam ponteiros pelo ID, inclusive dois dedos na mesma célula. Cada soltura válida é processada uma vez; a ordem permanece a de soltura. O primeiro ponteiro conserva a responsabilidade pelo toque longo e deslize; a chegada de outro dedo interrompe o deslize e o toque longo naquela célula. Um segundo dedo só entra se começar dentro da tecla. Solturas canceladas, fora da área tolerada ou após cancelamento de sessão não inserem. Não altera o comportamento de teclas de controle como Apagar/Enter/espaço.
- Prévia flutuante: evita aberturas durante toques sobrepostos, não fecha prévias de outras teclas em movimentos, evita operações redundantes de fechamento e prioriza inserção antes de fechar a prévia da tecla liberada. A prévia não recebe foco de acessibilidade. Mantém o atraso nominal de 50 ms, o feedback atual e o intervalo de sugestões de 65 ms. Não mede latência ponta a ponta.
- Preservados os dados linguísticos, SDK 36, minSdk 26, assinatura, workflow, dependências e cinco APKs. Consulte docs/VALIDACAO-0.8.9.md; a compilação e a confirmação física de eventos continuam pendentes. Próximo passo: testar em aparelho e investigar IPC do editor, histórico de edição experimental e ordem de espaço/controles em digitação rápida.

## 0.8.8 — Fluidez de digitação e resposta ao toque

- Resposta ao relato de digitação dura e teclas não registradas: toques simultâneos em teclas de letras diferentes deixam de cancelar as outras teclas; a interrupção de um gesto cancela apenas seu traçado, preservando toques simples e descartando deslizes intencionais já iniciados. Geometria e trilha de deslize são preparadas somente após deslocamento acima do limiar Android. Saída da área durante movimento não cancela irreversivelmente um toque que retorna; liberação fora da área e cancelamentos reais continuam sem inserir. Acentos por pressão longa, ações acessíveis e liberação para inserir preservados. Letras e símbolos do grid inserem antes de solicitar vibração e som.
- Consultas de sugestões durante inserção comum agrupadas em janela fixa de 65 ms (antes 40 ms); outras atualizações mantêm 40 ms, sem prolongar uma tarefa já agendada. Regras, dados e limites de previsão/autocorreção mantidos. Diagnóstico local agora separa duração de inserção e leitura/análise do editor na thread principal, com amostras, média, máximo e contagem >=16 ms; não mede latência completa do toque ou confirma inserção no aplicativo de destino. Não inclui texto nem amostras desses dois tipos em campos privados.
- SDK 36, identidade, assinatura, workflow, dependências e bases intactos. Consulte docs/VALIDACAO-0.8.8.md para resultados e roteiro comparativo; homologação real permanece pendente. Próxima etapa: corrigir eventuais regressões a partir do diagnóstico e dos logs do APK.

## 0.8.7 — Consolidação e preparação para homologação

- Consolidação do ciclo complementar: feedback de expressões usa o mesmo filtro de elegibilidade linguística da previsão, inclui a escolha explícita do menu expandido e não penaliza alternativas expandidas não escolhidas. Cancelar uma sessão revoga escolhas e evidência automática anteriormente renderizadas, exigindo nova consulta mesmo com texto idêntico. Sem mudança de permissões, dependências, assinatura, workflow, SDK 36; acrescentada somente a palavra comum `sem` à base editorial, preservando todas as entradas anteriores. O filtro de expressões agora reconhece também grafias exatas do vocabulário complementar.
- Base editorial: 11.224 palavras; mantidos 5.135 contextos, 3.000 registros de correção, 214 construções gramaticais, 126 padrões de espaçamento, três sugestões visíveis e até 13 totais. Consulte docs/VALIDACAO-0.8.7.md e docs/HOMOLOGACAO-0.8.7.md. O planejamento complementar foi implementado no código; Gradle/SDK Android, validação do APK, corpus oficial gerado no CI, precisão em uso real e perfil de desempenho continuam pendentes. Priorizar logs e testes no aparelho antes de novas expansões.

## 0.8.6 — Otimização de memória e carregamento linguístico

- Otimização dos índices linguísticos: reutiliza objetos de texto idênticos nos candidatos editoriais sem alterar ordem, conteúdo ou aprendizado; aliases sem acento armazenados somente quando únicos, não triviais e permitidos. Na base atual: 25.965 referências a candidatos preservadas, objetos String distintos 25.965 → 1.176; aliases 5.135 → 2.390. Essas contagens não são medidas de RAM total.
- Sugestões de cidades e vocabulário complementar evitam renderização, normalização e ordenação de candidatos que não podem melhorar a lista; cancelamento cooperativo periódico também nessas buscas. Carregamento de frequência rejeita imediatamente mais de 50.000 chaves distintas e evita lista intermediária de palavras classificadas. Cache de 128 entradas e critérios linguísticos mantidos. Nenhuma mudança em assets, dependências, assinatura, workflow ou SDK 36.
- Comparação JVM com a 0.8.5: checksum 1740491840 igual, abrangendo todos os 5.135 contextos e 7.459 prefixos auxiliares; 21 verificações anteriores de classificação e 71 testes Python aprovados. Consulte docs/VALIDACAO-0.8.6.md para medidas, escopo e limitações. Suíte Kotlin/JUnit completa, compilação Android, perfil de heap, CPU/bateria e investigação de vazamentos no aparelho pendentes. Próxima etapa 0.8.7 (190), consolidação e preparação para homologação.

## 0.8.5 — Qualidade e classificação das sugestões

- Classificação contextual: escolhas pessoais de confiança inicial ocupam no máximo uma promoção após espaço; confiança forte pode promover duas, mantendo uma opção linguística quando disponível. Expressões aprendidas mantêm uma opção linguística na barra e alternativas deslocadas aparecem no menu expandido. Até quatro novas opções explícitas de contexto no menu após espaço, ordenadas da chave mais específica para a menos específica; inferência somente quando não há regra explícita. Sem alteração da ordem editorial básica ou dos limites de 3/13.
- Evidência automática aproximada deixa de ser fornecida quando seu melhor candidato não está na barra; concorrentes verificados continuam intactos para bloquear ambiguidades. Não cria novas correções automáticas. SDK 36, workflow, assinatura e bases preservados. Consulte docs/VALIDACAO-0.8.5.md. Próxima etapa 0.8.6 (189), memória, CPU e carregamento.

## 0.8.4 — Persistência adaptativa dos toques

- Persistência opcional de pares de teclas vizinhas em perfil versionado, até 650 pares direcionais com contagens de 1 a 4, sem palavras, coordenadas ou identificação de aplicativos. Mantém geometria atual e exige evidência física nova; não altera autocorreção automática. Usa a autorização existente de frequência/correções e opção adicional desativada por padrão. Desativar pausa persistência; limpar apaga o perfil e invalida a sessão. Sem mudança no backup textual de aprendizado.
- SDK 36, workflow, assinatura e bases linguísticas preservados. Consulte docs/VALIDACAO-0.8.4.md. Próxima etapa 0.8.5 (188), qualidade e classificação de sugestões.

## 0.8.3 — Aprendizado contextual e portabilidade

- Portabilidade opcional da memória de expressões em arquivo separado, UTF-8 versionado, com confirmação, validação estrita e limite de 700.000 bytes. Backups anteriores de frequência/contexto/correções continuam compatíveis. Exportação/importação de expressões exclui números e marcadores de credenciais; palavras desconhecidas e erros editoriais são filtrados na previsão, sem depender do carregamento do dicionário nas configurações. Não altera opções de aprendizado. Arquivo sem criptografia; filtros não garantem anonimização.
- Feedback de escolhas explícitas ajusta contagens de expressões já sugeridas; alternativas exibidas podem perder prioridade. Novas observações alfabéticas exigem palavras conhecidas sem erro editorial. SDK 36, workflow e assinatura preservados. Próxima etapa: 0.8.4 (187), persistência adaptativa dos toques.

## 0.8.2 — Ampliação da cobertura gramatical

- Gramática contextual offline: 214 construções exatas (68 anteriores + 146 novas), 42 famílias de pessoa/tempo verbal (10 + 32), 49 pares de substantivos no singular/plural (98 formas) e 36 famílias de adjetivos. Ampliação de subjuntivo, crase, regência, pronomes, homófonos, impessoalidade e concordância com sujeito explícito, inclusive com `não`. Concordância nominal exige determinante compatível com o substantivo; não infere gênero de nomes ambíguos. Protege formas verbais que podem pertencer a mais de um tempo, crase facultativa nos novos casos, a construção coloquial `o que que` e repetições triplas.
- Sugestões novas exclusivamente manuais e reversíveis, pela opção existente Pontuação inteligente, com os mesmos limites de contexto, proteção de palavras pessoais e campos especiais. Nenhuma mudança na autocorreção automática, nas bases de 11.223 palavras, 5.135 contextos, 3.000 registros de correção ou 126 padrões de espaçamento. SDK 36, assinatura, cinco APKs, workflow e dependências preservados. Consulte docs/VALIDACAO-0.8.2.md e docs/PLANEJAMENTO-COMPLEMENTAR.md. Revisão linguística independente, compilação Android e homologação ainda pendentes.
- Próxima etapa: 0.8.3 (186), completar aprendizado contextual, incluindo análise e portabilidade da memória de expressões com consentimento e privacidade.

## 0.8.1 — Expansão complementar da previsão contextual

- Previsão contextual offline: 5.135 chaves distintas (2.850 preservadas integralmente + 2.285 novas), ultrapassando a meta de 5 mil. Novas chaves de três palavras: 1.566 em 12 estruturas adicionais para 131 infinitivos existentes, 680 com 71 verbos em até 10 estruturas, 39 contextos variados. 497 continuações compostas textualmente distintas, 12.799 associações e 4.290 chaves com continuações. Sem novas colisões de chaves sem acento; não são frequências medidas. Os candidatos compostos permanecem manuais no menu expandido; três sugestões principais, até 13 totais, sem mudar a evidência automática ou a inferência de bigramas.
- Mantidas 11.223 palavras, 3.000 registros de correção e 126 padrões de espaçamento. Código Kotlin de produção, SDK 36, workflow, dependências, assinatura e cinco variantes de APK preservados. Consulte docs/VALIDACAO-0.8.1.md e docs/DICIONARIOS.md. Compilação Android, homologação, precisão linguística e impacto de memória/latência no aparelho pendentes.
- Plano complementar 0.8.1–0.8.7: 0.8.1 completar a meta de contextos; 0.8.2 ampliar cobertura gramatical; 0.8.3 completar aprendizado contextual; 0.8.4 persistência adaptativa dos toques; 0.8.5 qualidade e classificação de sugestões; 0.8.6 memória, CPU e carregamento; 0.8.7 consolidar e preparar homologação. Próxima etapa: 0.8.2 (185), gramática ampliada.

## 0.8.0 — Consolidação geral do motor de escrita

- Consolidação da segunda fase: espaçamento, gramática e pontuação compartilham a mesma transação reversível e a mesma proteção de cursor, texto anterior e sufixo. A escolha de espaçamento agora pode ser desfeita imediatamente com Apagar, sem produzir rejeição aprendida; operações posteriores invalidam o estado. Se duas edições contextuais coincidirem no texto proposto, a edição de espaçamento tem precedência e não recebe duas classificações simultâneas.
- Retenção visual de sugestões limitada a extensões de palavras comuns com contexto compatível e mesma geração de cache. Mudanças de edição contextual, memória de frases ou geração interrompem a retenção; o prazo de 90 ms não é prolongado por novos refreshes. Nenhuma alteração de evidência automática, ranking editorial ou limites de cache.
- Bases preservadas: 11.223 palavras editoriais, 2.850 contextos, 3.000 registros de correção e 126 padrões de espaçamento; SDK 36, dependências, assinatura, workflow e cinco variantes de APK mantidos. Meta de 5 mil contextos ainda parcial (57%). Consulte docs/VALIDACAO-0.8.0.md e docs/HOMOLOGACAO-0.8.0.md. Ciclo de desenvolvimento encerrado, não a homologação Android nem a revisão linguística e as medições no aparelho.

## 0.7.9 — Desempenho e estabilidade

- Motor de sugestões: cancelamento cooperativo de pesquisas obsoletas no worker, em pontos periódicos de prefixos, busca de um/dois erros e antes/depois do acelerador opcional; mantém fila limitada e invalidação por geração. Não interrompe à força o executor nem a chamada externa do acelerador. Resultados parciais não são publicados. Cache linguístico de 128 entradas preservado.
- Classificação de prefixos reutiliza pontuações dos 12 candidatos, sem repetir comparações de prefixo; consulta exata do vocabulário é reutilizada na mesma requisição. Barra pode manter a pintura anterior por até 90 ms após iniciar nova consulta ao estender palavra comum, com seleção e evidência obsoletas bloqueadas, sem ampliar a janela de debounce de 40 ms. Mudanças de campo, invalidação explícita e contextos incompatíveis continuam limpando a barra. Ranking, evidência automática, espaçamento, pontuação, gramática e aprendizado não recebem novas regras.
- Mantidas as bases de 11.223 palavras, 2.850 contextos, 3.000 registros de correção e 126 padrões de espaçamento, SDK 36, workflow, assinatura, dependências e cinco variantes de APK. Consulte docs/VALIDACAO-0.7.9.md para testes isolados, microbenchmark e limitações; compilação Android e homologação pendentes. Próxima etapa 0.8.0 (183): consolidação geral.

## 0.7.8 — Aprendizado contextual personalizado

- Aprendizado contextual opcional: escolhas explícitas de palavras conhecidas reforçam pares de contexto confirmados no editor; alternativas visíveis já aprendidas perdem uma ocorrência quando outra palavra conhecida é escolhida. A origem local da palavra anterior é verificada e a cadeia pode continuar após escolha aceita; colagens, campos bloqueados, palavras pessoais protegidas, expressões compostas, gramática e espaçamento não entram no novo feedback. Frequência e contexto revalidam grafia conhecida e erros editoriais no ranking; marcadores de credenciais são filtrados.
- Em Dicionário pessoal > Sugestões pessoais: exportar e importar arquivo UTF-8 versionado de até 64 KiB, usando seletor do Android, sem permissões novas. Substituição explícita após validação estrita; rejeita formato inválido, duplicatas, limites e dados truncados, descarta gravações pendentes e invalida sugestões após importar/limpar. Correções importadas retornam ao nível manual e requerem duas novas confirmações. Arquivo não criptografado, não inclui memória de expressões, dicionário pessoal, chaves ou configurações. Aprendizado continua desativado por padrão e local; exportação voluntária pode usar provedor escolhido pelo usuário.
- Mantidos 11.223 termos editoriais, 2.850 contextos, 3.000 registros de correção, 126 padrões de espaçamento, três sugestões visíveis e 13 totais; SDK 36, assinatura, workflow, dependências e cinco variantes de APK. Validação isolada: 678 testes Kotlin, 31.734 asserções e 71 testes Python aprovados. Consulte docs/VALIDACAO-0.7.8.md. Compilação Android e homologação pendentes. Próxima etapa 0.7.9 (182): desempenho e estabilidade.

## 0.7.7 — Gramática contextual avançada

- Gramática contextual offline: 68 construções editoriais para subjuntivo presente/futuro, regência, crase, mas/mais, mal/mau, agente/a gente, quatro porquês e revisão de expressões redundantes; 10 famílias verbais, 8 substantivos plurais, 6 famílias de adjetivos e 15 palavras funcionais para repetição. As famílias e construções não integram os registros de correcoes.tsv. Nenhuma nova alteração automática.
- Reutiliza a opção Pontuação inteligente e o fluxo de sugestões contextuais reversíveis: até 64 caracteres, frase curta no fim do texto, sem seleção, com cursor conhecido; exige aceitação manual e confere o trecho no editor. Protege campos especiais, termos pessoais, contexto truncado, números, identificadores, caixa mista e conjugações ambíguas. Espaçamento mantém precedência; gramática reconhecida ocupa a alternativa contextual antes da pontuação; não fornece evidência automática nem aprendizado de grafias. Desfazer imediato com Apagar. Nenhuma dependência, permissão ou rede adicional.
- Mantidos 11.223 termos editoriais, 2.850 contextos, 3.000 registros de correção, 126 padrões de espaçamento, até três sugestões visíveis e 13 totais, SDK 36, workflow, assinatura e cinco variantes de APK. Validação isolada: 673 testes Kotlin, 31.701 asserções e 71 testes Python aprovados. Ver docs/VALIDACAO-0.7.7.md. A compilação Android e a homologação permanecem pendentes. Próxima etapa 0.7.8 (181): aprendizado contextual.

## 0.7.6 — Previsão de frases completas

- Previsão contextual offline: 2.850 chaves editoriais distintas (886 preservadas + 1.964 novas, +221,7%). 131 infinitivos com complementos selecionados em 15 estruturas de sujeito/modal; 4.929 novas associações de palavra individual e 5.956 associações contexto–continuação composta (312 textos distintos, 2.005 chaves com continuações, incluindo 41 chaves anteriores). Não são frequências ou observações de corpus. Meta progressiva de 5 mil contextos: 57%.
- `contextos.tsv` aceita candidatos compostos explícitos com marcador `+`, de duas a três palavras. Reutiliza o índice editorial e o menu expandido: até três continuações manuais, sem alterar o limite de três sugestões visíveis e 13 totais. Mantém acentos digitados, caixa, contexto de até três palavras e limites do editor; sugestões compostas não entram na inferência, na evidência automática ou no aprendizado de grafias. Mantém precedência de espaçamento, pontuação, alternativas de toque e correções pessoais. Nenhuma API, dependência, permissão ou armazenamento adicional.
- Mantidas 11.223 palavras, 3.000 registros de correção e 126 padrões de espaçamento. SDK 36, assinatura, dependências e workflow preservados. Validação isolada: 669 testes Kotlin, 31.584 asserções e 71 testes Python aprovados. Ver docs/VALIDACAO-0.7.6.md. Compilação Android, corpus real do CI e homologação pendentes. Próxima etapa 0.7.7 (180): gramática avançada.

## 0.7.5 — Precisão adaptativa dos toques

- Precisão dos toques: usa coordenadas reais de soltura normalizadas na célula de letra e centros das teclas vizinhas calculados pelo layout atual, somente para toque curto confirmado. Sugestões manuais de uma substituição vizinha para palavras desconhecidas; preserva a grafia original, a melhor alternativa anterior, prioridades de léxicos pessoais, nomes, espaçamento e pontuação, e evidência automática anterior. Sem alterar tamanho das teclas ou despacho de cliques, deslize, acentos ou acessibilidade.
- Adaptação temporária por pares de letras com aceitação/rejeição explícita, apenas se frequência pessoal e aprendizado de correções estiverem habilitados. Coordenadas descartadas imediatamente, até 32 toques por palavra, 4 posições verificadas e 2 candidatos; contadores limitados a 676 pares e valor 4. Sem armazenamento novo, rede ou permissões; limpa ao trocar editor, ocultar teclado ou alterar preferências de aprendizado. Não coleta em campos privados, incognito, pesquisa, endereço ou painéis especiais.
- Revisão de toques protege escolhas manuais desatualizadas sem remover evidência automática anterior. Validação: 664 testes Kotlin isolados, 31.545 asserções e 71 testes Python aprovados; sem compilação Android.
- Mantidas 11.223 palavras, 886 contextos, 3.000 registros de correção, 126 padrões de espaçamento e até 13 opções (3 visíveis). SDK 36, assinatura, dependências e workflow preservados. Ver docs/VALIDACAO-0.7.5.md. Compilação Android e homologação pendentes. Próxima etapa 0.7.6 (179): previsão de frases completas.

## 0.7.4 — Expansão da autocorreção

- Expansão de correções offline: 3.000 registros editoriais (429 preservados + 2.571 novos, 2.978 chaves distintas). 2.544 variantes manuais geradas de palavras da base (702 de acentos, 615 inversões, 614 omissões e 613 duplicações) e 27 erros selecionados individualmente para autocorreção equilibrada/forte. As variantes não fornecem nova evidência automática por aproximação; permanecem as regras anteriores de acento e o aprendizado opcional por escolhas explícitas. As novas regras verificam grafias conhecidas, palavras protegidas e ambiguidades; as automáticas respeitam configurações e desfazer. Sem dependências, permissões ou serviços adicionais.
- Mantidas 11.223 palavras, 886 contextos, 126 padrões de espaçamento, pontuação contextual, três sugestões e até 13 opções totais. SDK 36, assinatura e workflow preservados. Ver docs/VALIDACAO-0.7.4.md. Compilação Android e homologação pendentes. Próxima etapa: 0.7.5 (178), precisão adaptativa dos toques.

## 0.7.3 — Pontuação gramatical contextual

- Pontuação contextual offline: sugestões manuais para vírgulas em saudações, vocativos e conectivos, interrogação em construções reconhecidas, dois-pontos, fechamento de aspas/parênteses simples e conversão de três pontos seguidos de espaço em reticências Unicode. Vinculada à opção existente Pontuação inteligente; nenhuma nova alteração gramatical silenciosa. Fragmento de até 48 caracteres, proteção de campos e sufixo, validação da escolha no editor e desfazer imediato com Backspace, sem alimentar aprendizado ou evidência automática. Seis novos gatilhos para espaço após dois-pontos digitados explicitamente.
- Mantidos 11.223 palavras, 886 contextos, 429 regras editoriais e 126 padrões de espaçamento; três sugestões e até 13 opções totais. SDK 36, assinatura, workflow, dependências e demais recursos preservados. Ver docs/VALIDACAO-0.7.3.md. Compilação Android e homologação no aparelho pendentes. Próxima etapa: 0.7.4 (177), expansão da autocorreção.

## 0.7.2 — Correção de espaçamento

- Espaçamento local: sugestões manuais para 52 padrões de recomposição e 74 expressões de duas palavras, incluindo variantes sem acento quando inequívocas na tabela; as regras são separadas das 429 correções editoriais existentes. Reparação manual de 2–8 espaços entre palavras reconhecidas, sem alterar tabulações, quebras de linha ou a função de dois espaços para ponto final.
- Validação do trecho exato antes da edição; reutiliza a barra, menu expandido, worker, cache, transação de edição e política de campos existentes. Preserva grafia válida, nomes, vocabulário pessoal, números, URLs, identificadores e contextos truncados dentro dos limites heurísticos; não aplica novas correções silenciosas nem registra a escolha como correção aprendida. Nenhuma dependência, permissão ou alteração no layout.
- Mantidos 11.223 palavras editoriais, 886 contextos, 429 regras em correcoes.tsv, três sugestões visíveis e até 13 opções totais. SDK 36, assinatura e workflow preservados. Ver docs/VALIDACAO-0.7.2.md. Compilação Android e homologação no aparelho pendentes. Próxima etapa 0.7.3: pontuação contextual.

## 0.7.1 — Expansão do dicionário brasileiro

- Expansão editorial offline: 11.223 palavras distintas (5.103 preservadas + 6.120 novas; +119,93%). Inclui 412 entradas cotidianas e profissionais, 278 técnicas e científicas, 184 regionalismos, 2.207 adjetivos e formas relacionadas e 3.039 flexões verbais. Mantém 886 contextos, 429 registros de correção, 12 candidatos internos e três sugestões visíveis (até 13 opções totais).
- Preservada a ordem anterior, sem duplicatas exatas, novas colisões com chaves de correção ou frequências inventadas. Integração com o corpus de frequência pelo carregador existente; nenhum novo serviço, dependência, mudança de layout ou código Kotlin de produção. SDK 36, assinatura e workflow preservados.
- Testes locais: 638 métodos Kotlin isolados (23.326 asserções) e 71 testes Python, zero falhas; comparação com a mesma seleção e assets da 0.7.0: 635 métodos (23.286 asserções). Não equivale à suíte Gradle real. Planejamento completo em docs/PLANEJAMENTO-0.8.0.md.
- Validação e limitações: docs/VALIDACAO-0.7.1.md. Compilação Android, corpus oficial do CI e homologação no aparelho pendentes. Próxima etapa 0.7.2: correção de espaçamento.

## 0.7.0 — Consolidação do motor de escrita

- Consolidação do motor de escrita: sugestões já publicadas passam a registrar a geração do cache. A mudança de geração invalida escolhas visíveis e expandidas e a evidência automática anterior; o contexto idêntico é recalculado no próximo refresh. Evidência não é fornecida quando o editor não está legível. Preservada a validação de contexto antes da seleção explícita, sem alteração de ranking, layout, dicionários ou formatos persistentes.
- Bases preservadas: 5.103 palavras editoriais, 886 contextos, 429 registros de correção; até três sugestões visíveis e até 13 opções totais. SDK 36, assinatura, dependências e workflow mantidos.
- 280 métodos Kotlin isolados (17.812 asserções) e 71 testes Python (12 subtestes). Inclui regressões de geração do cache, editor oculto, seleção de expressão com pontuação e escolha extra obsoleta. Ver docs/VALIDACAO-0.7.0.md e docs/HOMOLOGACAO-0.7.0.md. Compilação Android, lint, suíte Gradle integral e homologação real pendentes. Encerrada a sequência de dez etapas de desenvolvimento, não a homologação nem as metas editoriais futuras.

## 0.6.9 — Otimização do motor de escrita

- Otimização do motor: caminho rápido ASCII em WordForms.fold, mantendo normalização Unicode completa para os demais textos; detecção de caixa alta sem listas intermediárias; comparação de um erro ortográfico em tempo linear e sem criar substrings/listas de diferenças; reutilização da normalização e do estado de caixa do prefixo ao montar sugestões. Sem mudanças intencionais na classificação, regras, dicionários, cache de 128 entradas, worker ou layout.
- Inclui testes de equivalência e microbenchmark JVM sintético para comparar as primitivas com 0.6.8. Ver docs/VALIDACAO-0.6.9.md. SDK 36, dependências, assinatura e workflow preservados. Compilação Android e medição integral de latência, heap e bateria no aparelho pendentes. Próxima etapa: consolidação 0.7.0.

## 0.6.8 — Sugestões expandidas

- Sugestões expandidas: barra mantém três posições normais e mostra botão de alternativas quando houver candidatos adicionais. Menu rolável de seleção explícita, até 13 entradas totais incluindo a palavra original; não insere automaticamente candidatos extras. Reaproveita shortlist, contexto e fluxo de aceitação validado pelo editor. Fecha ao atualizar a barra ou remover a view. Sem expansão em campos exclusivamente pessoais/endereços e modo exclusivo de expressões. Mantém evidência automática anterior, configurações e prioridades dos três resultados visíveis.
- SDK 36, dependências, assinatura, workflow e dicionários preservados. Compilação Android e testes do menu em aparelho pendentes. Próxima etapa: otimização.

## 0.6.7 — Aprendizado adaptativo

- Aprendizado adaptativo opcional: escolhas explícitas com inicial maiúscula compartilham evidência com minúsculas; siglas e caixa mista continuam excluídas. Sugestão manual preserva inicial maiúscula; a substituição automática permanece limitada às regras anteriores. Escolher explicitamente a grafia original remove a evidência daquela correção, com persistência imediata como no desfazer. Rejeições não bloqueiam regras editoriais nem impedem reaprendizado por novas escolhas. Erros editoriais não são aprendidos como destino. Frequência pessoal preserva previsões de pontuação. Sem novas categorias de dados, chaves ou permissões; opções desativadas por padrão, limites e privacidade preservados.
- SDK 36, dependências, assinatura, layout e workflow preservados. Compilação Android e homologação no aparelho pendentes. Próxima etapa: sugestões expandidas.

## 0.6.6 — Gramática e concordância contextual

- Gramática e concordância: 18 famílias de quatro formas do indicativo presente (13 famílias novas e complementação de cinco existentes); as regras adicionais de verbo exigem sujeito explícito no início de frase e preservam os bloqueios de contexto truncado, sujeito coordenado e pronomes objeto. As regras anteriores mantêm sua precedência. Não infere sujeito oculto, não generaliza para outros tempos ou subjuntivo e não altera frases inteiras.
- Concordância nominal: 32 novos pares de grafia singular/plural (incluindo variantes sem acento), cobrindo 24 substantivos distintos, e 11 formas de adjetivos com determinante e substantivo plural conhecido. Não tenta deduzir gênero quando a forma digitada é incompatível. Mantém as opções de autocorreção, proteção de palavras, modo seguro e desfazer. Sem alteração de layout, dicionário principal (5.103 entradas), contextos (886), regras editoriais (429), SDK 36, assinatura, dependências ou workflow.
- 71 testes Python e 12 subtestes; 228 métodos Kotlin isolados e 1.750 asserções aprovados, incluindo quatro novos métodos e seis métodos preexistentes de gramática adicionais à rodada anterior. Sem compilação Android, lint ou teste no aparelho; sem novo log CI. Ver docs/VALIDACAO-0.6.6.md. Próxima etapa: aprendizado adaptativo.

## 0.6.5 — Precisão da digitação e espaços ausentes

- Precisão da digitação: a busca de dois erros e o verificador do acelerador passam a compartilhar penalidades de repetição de letras, preservando o limite de distância, o orçamento de busca e a prioridade por frequência. A geometria QWERTY aproximada e as inversões já existentes continuam disponíveis. Não são coletadas coordenadas de toque.
- 65 sugestões editoriais adicionais (49 formas sem espaço e 16 erros de digitação); 429 regras ao todo. As novas regras são sugestões manuais, sem introduzir substituições automáticas de frases. Base de 5.103 palavras e 886 contextos preservada. Sem alterações de layout, SDK 36, assinatura, dependências ou workflow. Correção de palavras separadas por espaço acidental e adaptação a coordenadas reais permanecem pendentes. Compilação Android e medição no aparelho pendentes. Ver docs/VALIDACAO-0.6.5.md. Próxima etapa: gramática e concordância.

## 0.6.4 — Expansão da previsão contextual

- Previsão contextual: 886 contextos editoriais (487 preservados + 399 novos; +81,9%), com 1.187 associações contexto–palavra adicionais. Amplia conversas, rotina, serviços, tecnologia, alimentação e lazer. 374 novos contextos de três palavras e 25 de duas. O mecanismo existente continua offline, com até três sugestões visíveis, sem frequências inventadas nem alteração de código Kotlin de produção.
- 71 testes Python e 214 métodos Kotlin isolados (1.604 asserções) aprovados; testes de acentos, limites de frase, previsão, evidência automática e modo pessoal. A expansão pode alterar o fallback inferido. Revisão linguística editorial e testes de exemplos não equivalem à medição de precisão no uso real. SDK 36, assinatura, dependências, base principal de 5.103 entradas e workflow preservados. Compilação Android e homologação no aparelho pendentes. Detalhes em docs/VALIDACAO-0.6.4.md. Próxima etapa: precisão da digitação.

## 0.6.3 — Seleção e classificação das sugestões

- Motor de sugestões: shortlist de até 12 alternativas internas (antes duas alternativas retidas), com limite de três posições visíveis. Filtra grafias presentes na tabela editorial de erros antes de classificar completamentos e candidatos de um erro; exclui duplicatas já selecionadas. A busca de dois erros mantém os limites de comprimento e orçamento de nós existentes e só roda se faltarem alternativas visíveis. Cache limitado a 128 entradas, agora com shortlist. Correções explícitas, grafia digitada e precedência de acentos preservadas; contexto pode consultar a shortlist, sem ampliar os resultados enviados à evidência automática.
- Dicionários e regras de autocorreção/pontuação preservados, sem novas dependências, alteração de layout ou workflow. 71 testes Python e 185 métodos Kotlin isolados (1.448 asserções) aprovados; compilação Android e medições no aparelho pendentes. Detalhes em docs/VALIDACAO-0.6.3.md. Próxima etapa: previsão contextual.

## 0.6.2 — Expansão editorial do dicionário brasileiro

- Dicionário editorial principal: 5.103 entradas distintas (864 preservadas na mesma ordem + 4.239 novas; +490,6%). Vocabulário cotidiano e técnico, substantivos, plurais, adjetivos e formas de verbos regulares e irregulares. As entradas são incorporadas aos índices existentes de sugestões, reconhecimento ortográfico e deslize, sem frequências inventadas, dependências novas ou alterações no código Kotlin de produção.
- Preservadas as tabelas de correções e contextos, as listas complementares, as regras de pontuação e as prioridades anteriores relativas. Novas entradas podem alterar sugestões e a cobertura de acentuação automática; variantes válidas foram incluídas para reduzir ambiguidades. A barra continua com até três posições.
- 71 testes Python aprovados; 170 métodos Kotlin isolados e 1.359 asserções com substitutos mínimos do JUnit. Três novos métodos de expansão e um resultado de completamento atualizado (casa, casas, casaco). SDK 36, minSdk 26, identidade, assinatura, cinco variantes e workflow preservados. Compilação Android, desempenho no dispositivo, corpus real gerado pelo CI e homologação pendentes. Próxima etapa: motor de sugestões.

## 0.6.1 — Pontuação inteligente e integração com autocorreção

- Pontuação inteligente: insere espaço antes da próxima letra após reticências (três pontos ou U+2026), até três sinais consecutivos de interrogação/exclamação e dois-pontos após uma lista restrita de expressões (atenção, aviso, exemplo, observação, resumo). Mantém pontos isolados, protocolos, decimais e identificadores; não altera texto com seleção ou texto à direita. Regras somente em campo comum, sem IA.
- Remoção automática de um a três espaços antes de sinais pode ser desfeita imediatamente com Backspace, sem registrar rejeição de palavra. Reticências Unicode entram na autocorreção de final de palavra. Corrige rastreamento do sinal quando a autocorreção encurta o texto. Não reprocessa palavras já encerradas por espaço; não insere vírgulas gramaticais automaticamente.
- 71 testes Python e 61 métodos Kotlin isolados (323 asserções com substitutos mínimos do JUnit) aprovados. SDK 36, minSdk 26, identidade, assinatura, cinco variantes, dependências, dicionários, barra e workflow preservados. Homologação Android, compilação Gradle e validação no aparelho pendentes; sem novo log CI. Próxima etapa: expansão editorial do dicionário.

## 0.6.0 — Consolidação geral e encerramento seguro do ditado

- Consolidação do ditado: ao atingir o limite global de cinco minutos, encerra a captura e tenta inserir a última hipótese parcial pelo fluxo literal existente, sem executar comandos não confirmados ou enviar texto ao Gemini. Se uma frase definitiva já estiver sendo processada, permite que termine sob o limite de revisão existente de 12 segundos, sem reiniciar o reconhecimento. Sem hipótese, fecha normalmente. Mantém as validações de campo e composição, a parada manual e o orçamento de reconexões.
- Diagnóstico: contador agregado de expirações do limite de sessão, associado à geração de diagnóstico da sessão. Sem persistência ou registro de texto, áudio, credenciais ou aplicativos.
- 71 testes Python; 10 métodos Kotlin isolados e 42 asserções usando substitutos mínimos do JUnit. Revisão pontual, não auditoria integral. SDK 36, minSdk 26, identidade, assinatura, cinco variantes previstas, dependências, catálogo, captura, aparência, ordem da barra e workflow preservados. Sem novo log de CI; compilação Android e homologação dos callbacks e da interface pendentes.

## 0.5.7 — Diagnóstico e recuperação de falhas de voz

- Diagnóstico: oito contadores agregados de voz (sessões iniciadas, erros notificados, reconexões solicitadas, alternativas ao modo local, expirações do reconhecimento e da parada, hipóteses parciais recuperadas e aceitas, falhas finais). Associados à geração vigente no início da sessão: zerar o diagnóstico ignora eventos posteriores da sessão antiga, sem cancelar o ditado. Contadores não representam eventos exclusivos; vários podem ocorrer na mesma sessão. Sem registro de áudio, texto, credenciais, apps ou códigos de erro, sem coleta remota e sem persistência.
- Recuperação: quando expira a espera de 60 segundos pelo reconhecedor, tenta aproveitar a última hipótese parcial não vazia pelo fluxo existente, sem executar comandos nem revisar pelo Gemini; se não houver hipótese, exibe falha. Mantém limite global de cinco minutos, espera de cinco segundos ao parar, orçamento de reconexões e validações do editor. Não altera o comportamento de expiração global.
- 70 testes Python, 9 métodos Kotlin isolados e 39 asserções com substitutos mínimos de JUnit; um novo método de regressão e uma verificação estática. SDK 36, minSdk 26, identidade, assinatura, cinco variantes previstas, dependências, aparência, catálogo, captura, barra e workflow preservados. Sem novo log de CI; compilação Android, contadores e recuperação de callbacks no aparelho pendentes.

## 0.5.6 — Personalização visual e espaçamento das teclas

- Aparência: dois controles independentes para espaçamento visual entre teclas, horizontal de 0 a 8 dp e vertical de 0 a 10 dp, em passos de 2 dp (margens internas simétricas de 0–4 e 0–5 dp). Padrões preservados: 4 dp horizontais e 6 dp verticais. Valores limitados ao ler as preferências; restauração dos tamanhos inclui ambos os controles. Prévia reage às mudanças; o IME renderiza novamente quando necessário.
- As margens visuais não alteram a alocação dos alvos de toque, altura total nem alinhamento das teclas numéricas que abrangem várias linhas. Aplicação nas letras, números, símbolos e Enter; não altera espaçamento do catálogo de emojis ou barra. Em telas estreitas, margens maiores podem reduzir a área visual dos rótulos. O ajuste de altura continua definindo a geometria de referência.
- 69 testes Python, 20 métodos Kotlin isolados e 194 asserções com substitutos mínimos do JUnit. SDK 36, minSdk 26, identidade, assinatura, cinco variantes, dependências, ditado, captura, catálogo e workflow preservados. Compilação Android e homologação visual e de toque pendentes; sem novo log de CI.

## 0.5.5 — Ditado contínuo e recuperação de frases

- Ditado contínuo: aproveita a última hipótese parcial não vazia quando o reconhecedor retorna resultado final vazio, ausência de correspondência ou silêncio; também ao encerrar por erro ou expiração da espera de cinco segundos após Parar. Retoma o reconhecimento após inserção válida se a sessão continuar ativa. Mantém o limite global de cinco minutos e o orçamento de reconexões de rede; hipóteses parciais não renovam esse orçamento.
- Segurança: hipóteses recuperadas são inseridas como texto literal, respeitando a preferência de pontuação, sem executar comandos de exclusão/pontuação e sem enviar ao Gemini, mesmo nos modos Corrigido e Inteligente. Resultados definitivos seguem o fluxo anterior. Mantém validação de campo, geração e composição para evitar duplicações. Não recupera fala sem hipótese, nem garante recuperação em falhas de rede sem pedido de parada, cancelamento ou expiração global.
- 68 testes Python, 15 métodos Kotlin isolados e 67 asserções (substitutos mínimos do JUnit). Catálogo da 0.5.4, captura, Ajustes, SDK 36, minSdk 26, identidade, assinatura, dependências e workflow preservados. Compilação Android e homologação de callbacks, composição e visual pendentes; sem novo log de CI.

## 0.5.4 — Catálogo de emojis e memória

- Painel de emojis: a captura fornecida pelo usuário mostrou Recentes com apenas um item e categorias cortadas por uma faixa horizontal. Abre em Carinhas, oferece Todos e mostra todas as categorias em duas linhas com nomes. Recentes, Favoritos e Frequentes continuam disponíveis quando a personalização é permitida. A busca e a câmera permanecem acessíveis.
- Visual: remove os fundos individuais permanentes dos emojis e emoticons, mantém realce ao toque e na categoria selecionada. Mantém células responsivas, duas linhas para texto e variantes. Catálogo preservado: 452 entradas base, incluindo 48 emoticons; exibição Unicode depende das fontes do Android.
- Memória: substitui a grade de Views de todas as entradas por ListView com linhas e células recicláveis, cancelamento de eventos pendentes na reutilização e descarte do cache de suporte de glifos ao liberar o painel. Otimização restrita ao catálogo; redução real de RAM não medida. 67 testes Python e 20 métodos Kotlin isolados (1078 asserções com substitutos mínimos de JUnit); compilação Android e homologação visual/gestos pendentes. SDK 36, minSdk 26, assinatura, dependências, barra e workflow preservados.

## 0.5.3 — Autocorreção contextual e concordância

- Autocorreção contextual: amplia a proteção de pronomes átonos a/o/as/os após possíveis sujeitos nominais (determinante + palavra) e pronomes indefinidos/interrogativos, evitando converter verbos válidos em substantivos acentuados. Em contextos ambíguos prefere preservar a escrita; não tenta identificar todos os sujeitos nominais.
- Concordância: considera também realmente, apenas e só entre sujeito e verbo, inclusive na expressão inicial a gente; reconhece ambos/ambas como sujeitos plurais explícitos. Mantém guardas para sujeitos coordenados, preposições, contexto truncado, preferências e campos estruturados.
- Dois novos métodos de regressão Kotlin; 50 métodos e 521 asserções de autocorreção executados isoladamente com dicionários reais e substitutos mínimos do JUnit. 66 testes Python aprovados. SDK 36, minSdk 26, identidade, assinatura, cinco variantes previstas, dependências e workflow preservados. Sem novo log de CI; compilação Android, precisão em corpus independente e homologação no aparelho pendentes. Ajustes, captura do painel e catálogo da 0.5.2 inalterados.

## 0.5.2 — Ajustes gerais, captura e catálogo de emoticons

- Ajustes: engrenagem, atalho da barra e toque prolongado da vírgula abrem a lista geral. Organizar e configurações por toque prolongado de Voz continuam abrindo Aparência. Solicitações explícitas de navegação são tratadas também quando a Activity já está aberta (onNewIntent).
- Captura: câmera própria no cabeçalho de emojis/emoticons, inclusive durante busca. Captura o teclado visível sem fechar o catálogo nem alterar o scroll. Usa captura direta quando a raiz está diagramada; caso contrário, mantém espera limitada pelo pré-desenho. Mantém checagens de sessão, privacidade, janela segura, gravação e diagnóstico. Não inclui o aplicativo de destino nem janelas popup.
- Catálogo: 36 novos emoticons, total de 48 emoticons de texto e 452 entradas base (sem contar variantes). Categoria Emoticons aparece antes das categorias Unicode, depois das pessoais; busca por emoticons e kaomoji. Grade recalculada pela largura medida; células de texto de 56 dp, até duas linhas e ajuste automático de fonte. Favoritos e recentes anteriores preservados.
- SDK 36, minSdk 26, identidade, assinatura, cinco variantes, dependências e workflow preservados. Validação visual, captura real e compilação Android pendentes; sem novo log de CI.

## 0.5.1 — Estabilidade da captura e prevenção de regressões

- Captura: reserva o pedido antes do pré-desenho, impedindo duplicação por toques rápidos. Pedidos sem desenho expiram após dois segundos, com aviso se a sessão ainda estiver visível. Ao ocultar, trocar/reiniciar o editor, recriar a raiz ou encerrar o IME, cancela o pedido, remove o listener e o temporizador. Cada pedido aceito tem no máximo um desfecho; o salvamento já iniciado continua conforme as regras anteriores.
- Diagnóstico: pedidos expirados ou cancelados antes de desenhar entram no contador de descartes da geração original. Mantém privacidade e reset. Dois testes JUnit e uma verificação estática de integração adicionados.
- SDK 36, minSdk 26, identidade, assinatura, dependências, cinco variantes de APK, barra, emoticons, ditado e workflow preservados. Sem novo log de CI; compilação Android e homologação no aparelho pendentes. Revisão pontual de estabilidade.

## 0.5.0 — Consolidação geral e diagnóstico consistente

- Consolidação do diagnóstico: operações de captura e carregamento de dicionários passam a usar a geração dos contadores vigente no início da operação, assim como o cálculo de sugestões. Zerar o relatório descarta resultados posteriores de operações antigas sem cancelar a operação em si.
- Captura: novos contadores agregados de pedidos recusados (ocupado, campo indisponível, sessão ou interface indisponível) e descartados no pré-desenho (sessão inválida ou captura concorrente). Mantém os contadores de sucesso e falha de geração/salvamento. Pedidos cujo callback de desenho não é executado ainda podem não ser contabilizados. Não altera permissões, regras de privacidade ou conteúdo da imagem.
- SDK 36, minSdk 26, identidade, assinatura, dependências, cinco variantes de APK, ordem da barra, emoticons, ditado, autocorreção e workflow preservados. Sem novo log de CI; compilação Android e homologação no aparelho pendentes. Revisão pontual, sem alegar ganhos de desempenho medidos.

## 0.4.7 — Diagnóstico e desempenho

- Diagnóstico em Ajustes: relatório local com heap Java/Kotlin usado e limite, contagem de cálculos de sugestões, tempo médio e máximo de cálculos bem-sucedidos, falhas de cálculo, falhas notificadas de dicionários e resultados de geração/salvamento de capturas. Atualização manual, reset e compartilhamento explícito pelo Android. Não copia automaticamente para a área de transferência.
- Métricas agregadas, somente em memória do processo, sem textos, áudios, credenciais, nomes de apps ou histórico de eventos. Sem novos acessos ao editor, sem coleta remota. Medição do executor não inclui fila, IPC ou desenho; heap não representa RAM total. Reset descarta cálculo de sugestão em andamento; eventos de captura/dicionário concluídos depois do reset podem entrar nos novos contadores. Capturas bloqueadas ou canceladas antes de desenhar não entram nos contadores.
- SDK 36, minSdk 26, identidade, assinatura, dependências, barra, captura, emoticons, ditado e workflow preservados. Sem novo log de CI; compilação e homologação Android pendentes. Não foram medidos ganhos reais de desempenho.

## 0.4.6 — Precisão da autocorreção e proteção contextual

- Autocorreção: concordância e acentos contextuais passam a considerar a sequência contínua de palavras disponível no contexto já limitado do editor, em vez de apenas quatro palavras anteriores. Preserva sujeitos coordenados, preposições e pronomes de objeto após múltiplos advérbios; quando o início do contexto está truncado, marca a informação desconhecida para evitar inferências indevidas. Mantém as regras de frases, preferências e níveis de autocorreção existentes.
- Catálogo local: 10 novas grafias de erros de digitação, totalizando 364 registros. Mantém as proteções de campos estruturados e a opção de desativar correções. Dois métodos de regressão JUnit adicionados.
- SDK 36, minSdk 26, identidade, assinatura, dependências, barra, captura, emoticons, ditado e workflow preservados. Sem novo log de CI; compilação e homologação Android pendentes. Não foram medidos ganhos de precisão ou desempenho no aparelho.

## 0.4.5 — Reconhecimento de voz e recuperação de falhas

- Ditado: falhas de rede e de tempo limite da rede agora recebem até duas tentativas automáticas, com espera de 1.200 e 2.400 ms. Compartilham o orçamento existente de reconexão por serviço ocupado ou desconectado, renovado somente após frase final reconhecida. Mantém mensagens de falha após esgotar tentativas.
- Parar: limita a espera pelo resultado do reconhecedor a cinco segundos, inclusive se já estiver convertendo a fala; toques repetidos não prolongam a espera. Remove o temporizador ao liberar o reconhecedor e mantém a proteção por geração. Se não houver resposta, encerra a sessão preservando texto parcial já inserido no modo Natural; os modos sem inserção parcial podem perder a frase ainda não finalizada. Revisão Gemini em andamento mantém o limite próprio.
- SDK 36, minSdk 26, identidade, assinatura, dependências, barra, captura, emoticons, pontuação e workflow preservados. Compilação e homologação Android pendentes; sem novo log de CI.

## 0.4.4 — Pontuação inteligente no ditado

- Ditado: elimina sinais automáticos duplicados antes e depois dos comandos explícitos, inclusive quando separados por espaços. Comandos aceitam grafias sem acento, acentos Unicode decompostos, maiúsculas e espaços múltiplos. Mantém o prefixo obrigatório “comando” e a exclusão restrita à frase isolada.
- Pontuação desligada: preserva separadores internos de números, datas e horários, intervalos numéricos, porcentagem adjacente e sinal negativo em contextos simples, além de hífens e apóstrofos internos de palavras. A pontuação automática ligada permanece sob controle do reconhecedor. Sem alteração na digitação manual ou no padrão das preferências.
- SDK 36, minSdk 26, identidade, assinatura, dependências, barra, emoticons, captura e workflow preservados. Compilação e homologação Android pendentes; sem novo log de CI.

## 0.4.3 — Personalização avançada da barra

- Barra: personalização independente da ordem das ferramentas do menu expandido, com setas para mover, resumo da sequência configurada e restauração do padrão sem alterar os atalhos fixados. Opção de priorizar ferramentas não fixadas, desligada por padrão; as fixadas continuam acessíveis no menu.
- Fechar e Captura permanecem fixos antes da faixa rolável; Organizar continua acessível quando Ajustes está ativado. Respeita as restrições do editor e as ferramentas desativadas. A ordem antiga e os cinco atalhos padrão são preservados; preferências incompletas recebem as ferramentas faltantes.
- SDK 36, minSdk 26, identidade, assinatura, dependências, emoticons, captura e workflow preservados. Compilação e homologação Android pendentes; sem novo log de CI.

## 0.4.2 — Acabamento visual e menus responsivos

- Visual: ajuste automático de fonte em todas as teclas, inclusive ABC, 123, espaço e símbolos; prévia compartilha a mesma regra de tamanho. Altura, pesos, margens, área de toque e preferência de arredondamento preservados.
- Menus de toque prolongado (emoticons rápidos, pontuação, cursor e acentos) com largura limitada à janela visível, rolagem horizontal quando necessário e centralização relativa à tecla. Mantém catálogo de emojis, acesso fixo à captura no menu e proteções de privacidade da 0.4.1.
- SDK 36, minSdk 26, identidade, assinatura, dependências e workflow preservados. Sem novo log de CI; compilação e homologação visual pendentes.

## 0.4.1 — Emoticons e acesso à captura

- Emojis e emoticons: grade responsiva com 3 a 8 colunas conforme a largura; células mais altas, espaçamento, ajuste automático de fonte e margens de fonte. Emoticons curtos em até duas colunas, longos em linha inteira. Variantes com até quatro colunas. A faixa rápida exclui emoticons de texto largos, que permanecem no catálogo, recentes e favoritos.
- Menu: mantém Fechar e Captura fixos no início da barra expandida; outras ferramentas deslizam horizontalmente sem aumentar a altura. Rótulos visíveis no menu expandido. Captura disponível independentemente da montagem inicial; verifica editor, sessão e privacidade no toque e informa quando indisponível. Mantém bloqueio de campos privados, janela segura e painéis sensíveis. PNG na galeria ou compartilhamento legado como antes.
- SDK 36, minSdk 26, ordem padrão dos atalhos, identidade, assinatura, dependências e workflow preservados. Validação visual e compilação Android pendentes; sem novo log de CI.

## 0.4.0 — Consolidação geral

- Consolidação: a captura PNG fica vinculada à sessão visível do editor. Pedidos atrasados são descartados ao ocultar/reabrir o teclado, reiniciar ou trocar de campo, ou destruir o serviço. A captura também exige editor conhecido e janela disponível, preservando bloqueios de privacidade.
- O retorno do salvamento usa a proteção de callbacks do IME; no Android 8–9, o compartilhamento não abre se a sessão original tiver terminado. No Android 10+, uma imagem já capturada continua sendo salva na galeria. Sem alteração visual, dependências ou permissões novas.
- SDK 36, minSdk 26, identidade, assinatura, barra, ditado, histórico local e workflow preservados. Compilação Android e homologação pendentes; sem novo log de CI.

## 0.3.6 — Otimização da inicialização

- Inicialização: adia a abertura das preferências Gemini e de escrita, estatísticas, cliente, cache e escopo de revisão até o uso efetivo. Limpeza de cache e encerramento não instanciam recursos ainda não usados; sessões de escrita encerradas não podem ser reabertas após destruição.
- Ditado: adia o escopo de processamento até o primeiro resultado que o requer e a criação do painel até sua exibição. Áudio: adia a consulta ao AudioManager e os atributos de som até a necessidade. Mantém carregamento dos dicionários em segundo plano, vibração, captura PNG e ordem da barra.
- SDK 36, minSdk 26, identidade, assinatura, dependências e workflow preservados. Ganhos de tempo e memória não medidos; compilação e homologação Android pendentes; sem novo log de CI.

## 0.3.5 — Captura do teclado e evolução do ditado

- Captura do próprio teclado pelo menu (Captura) ou ao segurar Menu: fecha o menu, aguarda o layout e salva apenas a View do IME em PNG. Android 10+ salva na galeria em Pictures/UaiTeclado; Android 8–9 abre o compartilhamento de um PNG temporário via FileProvider restrito. Sem permissão de tela, armazenamento ou acessibilidade; sem envio automático. Bloqueada em campos privados e quando a janela do IME está marcada como segura. Não captura o aplicativo de destino, painéis de voz, escrita IA ou área de transferência. Sugestões visíveis podem conter palavras pessoais: revisar antes de enviar.
- Ditado: duas novas tentativas com espera de 700 e 1.400 ms para serviço ocupado ou desconectado, com mensagem de reconexão. Reinicia o limite após frase final reconhecida; mantém limites de sessão, cancelamento, pontuação, inserção automática e fallback já existentes. Reduz atribuições redundantes na interface de voz.
- SDK 36, minSdk 26, identidade, assinatura, barra, dependências e workflow preservados. Compilação e homologação Android pendentes; sem novo log de CI.

## 0.3.4 — Histórico independente de edição

- Histórico de edição local experimental em Digitação e sugestões: até 20 alterações confirmadas em campos comuns de até 2.048 unidades UTF-16, somente em memória e desligado por padrão. Cobre digitação, exclusão, autocorreção, atalhos, sugestões, emojis, deslizamento e colagens quando o editor confirma o resultado imediatamente. Usa as ferramentas Desfazer e Refazer já existentes.
- Reutiliza a captura e a transação verificadas do editor de escrita, substituindo somente a região alterada e restaurando a seleção. Descarta histórico incompatível ou operação não confirmada, sem repetir mutações. Limpa ao ocultar teclado, trocar campo, mudar conexão, desativar opção, mover cursor pelas teclas, iniciar ditado ou escrita IA e executar ação do editor. Sem histórico local em senhas, campos privados, pesquisa, endereço ou próprio app. Com opção desligada, preserva o histórico nativo.
- SDK 36, minSdk 26, identidade, assinatura, dependências, barra e workflow preservados. Capturas extras podem elevar latência; não inclui ditado, revisão IA, edições externas, campos longos, formatação rica ou alterações assíncronas não confirmadas. Compilação e homologação Android pendentes; sem novo log de CI.

## 0.3.3 — Previsão contextual aprimorada

- Previsão contextual: filtra candidatos incompatíveis com acentos explícitos antes de decidir a recuperação de sugestões inferidas. Preserva a ordem editorial e a separação da autocorreção automática.
- Amplia o catálogo de 465 para 487 contextos editoriais em português brasileiro, com expressões cotidianas e técnicas. Mantém o processamento local e a janela de até três palavras.
- SDK 36, minSdk 26, identidade, assinatura, ordem da barra, dependências e workflow preservados. Compilação e homologação Android pendentes; sem novo log de CI.

## 0.3.2 — Trilha visual do deslizamento

- Deslizamento experimental: trilha visual na cor do tema, desenhada sobre as três filas de letras sem interceptar toques. Aparece após visitar outra letra e desaparece ao soltar, cancelar, abrir acentos ou trocar de campo/página. Mantém o reconhecimento local e as regras de ambiguidade anteriores.
- Amostras visuais limitadas a 96 pontos, com distância mínima de 2 dp e descarte de coordenadas inválidas. Desativado por padrão junto ao deslizamento; não armazena trajetos nem usa internet. Layout original preservado quando desativado.
- SDK 36, minSdk 26, identidade, assinatura, ordem da barra, dependências e workflow preservados. Compilação Android e homologação visual pendentes; nenhum novo log de CI recebido.

## 0.3.1 — Estabilidade e privacidade

- Privacidade: ao colar uma credencial no campo de configuração Gemini, remove as formas original e aparada do histórico e invalida operações anteriores de desfazer, inclusive quando o texto já havia sido excluído. Mantém outros itens e novas exclusões reversíveis. Atualiza a mensagem de falha de restauração.
- SDK 36, minSdk 26, identidade, assinatura, dependências, ordem da barra e workflow preservados. Sem novo log de CI; compilação e homologação pendentes.

## 0.3.0 — Consolidação e estabilidade

- Consolidação: limpar a área de transferência invalida também operações pendentes de desfazer exclusões anteriores, inclusive itens fixados. Novas exclusões continuam reversíveis dentro das regras existentes.
- Teste de regressão para histórico limpo, itens recentes e fixados. Preservados ditado, ordem da barra, preferências e funcionalidades anteriores.
- SDK 36, minSdk 26, identidade, assinatura, dependências e workflow preservados. Sem novo log de CI; compilação Android e homologação permanecem pendentes.

## 0.2.10 — Otimização de memória e desempenho

- Deslizamento: índice compacto, mantendo somente a primeira grafia e o indicador de colisão por assinatura; construção em uma passagem e aproximação ASCII sem normalização Unicode redundante. Preserva prioridade exata e rejeição de ambiguidades.
- Área de transferência: contadores sem listas intermediárias e atualização de rótulos e estilos somente quando necessário. Sem alterar histórico, filtros ou ordem da barra.
- SDK 36, minSdk 26, identidade, assinatura e workflow preservados. Ganhos reais de memória e latência ainda não medidos; compilação Android e homologação pendentes.

## 0.2.9 — Filtros da área de transferência

- Área de transferência: filtros Todos, Fixados e Recentes com contadores atualizados, destaque da seleção e mensagens específicas quando vazios. O filtro é temporário e não altera o histórico, a expiração ou os fixados. Mantém colagem, gestos e exclusão existentes.
- SDK 36, minSdk 26, identidade, assinatura e workflow preservados. Sem novo log recebido; compilação Android e homologação pendentes.

## 0.2.8 — Desfazer, refazer e correção de compilação

- Corrige os oito erros Kotlin do log GitHub Actions Release 97 em FloatingKeyboardBoard.kt: coordenadas percentuais renomeadas para positionX/positionY, evitando colisão com View.x/View.y (Float).
- Desfazer e Refazer no menu de ferramentas, fixáveis opcionalmente. Delegam ao histórico nativo do aplicativo via InputConnection.performContextMenuAction; sem armazenar textos, sem garantia de suporte ou de profundidade do histórico. Bloqueados em campos sensíveis e sem alterar a ordem padrão da barra.
- SDK 36, minSdk 26, identidade, assinatura e workflow preservados. Compilação Android e homologação pendentes.

## 0.2.7 — Evolução do deslizamento

- Deslizamento experimental: correspondência exata continua prioritária; trajetos de pelo menos cinco letras toleram uma tecla intermediária extra quando a palavra resultante é única. Preserva início e fim, rejeita aproximações ambíguas e mantém o recurso desligado por padrão.
- Testes de regressão para acentos, trajetos extras, colisões e limites. Sem trilha visual ou modelo geométrico avançado. Mantém a nova ordem padrão da barra da 0.2.6.
- SDK 36, minSdk 26, identidade, assinatura, dependências e workflow preservados. Compilação Android e homologação pendentes; nenhum log novo recebido.

## 0.2.6 — Autocorreção e barra de ferramentas

- Barra padrão: Menu, Área, Traduzir, Colar, Voz e Corrigir. Melhorar permanece no menu e pode ser fixado novamente. Migração única da ordem anterior exata; outras personalizações preservadas.
- Autocorreção: 15 novas grafias incorretas explícitas no catálogo local e proteção de concordância com sujeito coordenado por “nem”. Testes de regressão acrescentados.
- SDK 36, minSdk 26, identidade, assinatura, dependências e workflow preservados. Compilação Android e homologação pendentes; nenhum log novo recebido.

## 0.2.5 — Atalhos de textos personalizados

- Atalhos de textos em Digitação e sugestões: até 100 abreviações de 2–20 letras ASCII/números (início com letra), frases de até 500 unidades UTF-16, edição e exclusão locais. Expansão opcional ao tocar espaço, sem API ou aprendizado automático.
- Expansão tem prioridade sobre autocorreção, apenas em campos comuns com cursor conhecido e sem seleção; ignora campos privados, pesquisa/endereço e o próprio aplicativo. Recuperação conservadora em caso de falha do editor. Desativada por padrão; não expande ditado ou colagem automaticamente.
- SDK 36, assinatura, identidade, dependências e workflow preservados. Compilação Android e homologação pendentes; nenhum log novo recebido.

## 0.2.4 — Teclado flutuante experimental

- Modo Flutuante experimental em Aparência > Posição do teclado: arraste pela alça dentro da área normal da IME, ajuste a largura de 75% a 95% com os botões e restaure o teclado completo. Toque na alça para centralizar. Posição e largura persistem localmente.
- Movimento vertical limitado a 64 dp; não é uma sobreposição livre sobre aplicativos. Telas com menos de 350 dp úteis ou 580 dp de altura, ditado, emojis e painéis de edição usam largura completa. Sem permissão de sobreposição. Modo completo permanece padrão.
- SDK 36, minSdk 26, assinatura, identidade, dependências e workflow preservados. Sem logs recebidos; compilação e homologação Android pendentes.

## 0.2.3 — Modo de uma mão

- Modo de uma mão em Aparência: completo (padrão), esquerda ou direita, com teclado a 80% da largura útil e controles laterais de retorno ao tamanho normal e troca de lado. Preferência local persistente.
- Mantém altura, ordem das teclas, barra de ferramentas e motor de digitação. Ditado, emojis, área de transferência e painel de escrita usam largura completa; janelas com menos de 350 dp úteis também. Prévia de aparência continua em largura completa, identificada como tal.
- SDK 36, minSdk 26, identidade, assinatura, dependências e workflow preservados. Sem logs de compilação recebidos; build Android e homologação pendentes.

## 0.2.2 — Deslizamento experimental

- Digitação por deslizamento experimental, opcional e desligada por padrão, em Digitação e sugestões. Reconhece sequências exatas de teclas usando vocabulário editorial local, sem internet; insere a palavra com espaçamento e capitalização.
- Captura limitada às letras e aos campos comuns de texto, sem ditado ou painel de edição ativos. Preserva toque simples e acentos; cancela trajetos em mudança de campo/cursor. Trajetos desconhecidos não inserem palavras; colisões usam a primeira palavra editorial. Sem trilha visual, aproximação geométrica ou aprendizado de gestos nesta etapa.
- SDK 36, identidade, assinatura, workflow e dependências preservados. Sem logs de compilação recebidos; build Android e homologação pendentes.

## 0.2.1 — Correções de ditado e regressão

- Ditado: sinais explícitos prevalecem sobre pontuação automática imediatamente anterior ao comando, evitando duplicações como duas vírgulas. Preserva decimais e pontuação antes de quebras de linha.
- Encerramento: resultado final vazio após solicitação de parada encerra a sessão sem nova tentativa ou erro de ausência de fala.
- Novos testes de regressão de pontuação. SDK 36, identidade, assinatura, workflow e dependências preservados. Sem logs de compilação fornecidos; build e homologação Android pendentes.

## 0.2.0 — Consolidação e estabilidade

- Estabilidade do ditado: ignora hipóteses parciais vazias ou repetidas, evitando finalizar prematuramente a composição; valida a conexão do editor antes de atualizar ou executar comandos.
- Ciclo de vida: invalida callbacks antes de cancelar a revisão, registra o Job antes de iniciar sua execução, impede reinício após destruição e libera referências do painel. Mudança do modo de comandos encerra a sessão atual.
- Desempenho: ignora variações mínimas e valores inválidos do medidor do microfone; evita reconstrução após destruição. Sem ganho quantitativo medido.
- SDK 36, minSdk 26, assinatura, identidade, dependências e workflow preservados. Compilação Android e homologação em aparelho pendentes.

## 0.1.10 — Personalização e desempenho

- Aparência: ajuste de arredondamento das teclas de 0 a 16 dp, padrão anterior de 6 dp; prévia sincronizada e restauração dos tamanhos também restaura o raio. Preserva dimensões e áreas de toque.
- Otimização: prévia reutiliza estilização e fontes, evita recriar fundos e configurar autosize sem mudança de estilo; faixa de sugestões evita conversões de texto e atualizações redundantes de cor e acessibilidade. Ganho de memória e latência ainda não medido.
- SDK 36, identidade, assinatura, workflow e dependências preservados. Compilação Android e homologação em aparelho pendentes.

## 0.1.9 — Previsão contextual aprimorada

- Previsão local: novos contextos editoriais de três palavras para conversas, tecnologia, compras e viagens. Regras existentes mantidas.
- Com aprendizado contextual autorizado, uma continuação observada pelo menos cinco vezes pode ultrapassar completações comuns; correções ortográficas, acentos e termos pessoais continuam protegidos. Com três ou quatro observações, mantém a prioridade anterior. Nenhuma mudança na autocorreção automática ou no formato de armazenamento.
- SDK 36, assinatura e workflow preservados; sem novas dependências. Build Android e teste em aparelho pendentes.

## 0.1.8 — Aprendizado pessoal configurável

- Dicionário pessoal: ritmo rápido (2), equilibrado (3, padrão) ou cauteloso (5) para palavras desconhecidas digitadas integralmente. Evidências temporárias são descartadas ao mudar o ritmo; endereços continuam com consentimento separado e duas observações.
- Renovação opcional, desligada por padrão: ao atingir o limite, substitui a palavra automática cadastrada há mais tempo por uma nova confirmada. Preserva termos manuais, fixados e endereços. Limites de 500 termos e 300 automáticos mantidos.
- Aprendizado continua local e desativado por padrão; não inclui ditado, colagem ou campos protegidos. Sem dependências novas. SDK 36, assinatura e workflow preservados. Compilação Android e teste real pendentes.

## 0.1.7 — Barra compacta e atalhos personalizáveis

- Barra compacta com menu expansível e até seis atalhos fixados (0.8.51), ordenáveis em Aparência. Padrão: Área, Traduzir, Melhorar, Corrigir e Voz. Colar, ajustes e emojis continuam acessíveis no menu.
- Tecla de emoji nas páginas de texto; engrenagem nas páginas de números e símbolos; vírgula e ponto mantidos junto ao espaço. Toque prolongado: vírgula abre ajustes, emoji oferece emoticons, ponto oferece sinais, espaço oferece setas de cursor, 123 abre símbolos e microfone abre Aparência.
- Prévia sincronizada; preferências anteriores, campos numéricos restritos, ditado e Gemini preservados. SDK 36, assinatura e workflow mantidos. Compilação Android e teste em aparelho pendentes.

## 0.1.6 — Ditado com revisão contextual opcional

- Modos Natural (padrão), Corrigido e Inteligente nas configurações de aparência/barra de ferramentas. Revisão Gemini opcional por frase final, com chave/modelo existentes, consentimento de escrita e assistente habilitado.
- Envia somente a frase ditada; comandos falados ficam locais. Respeita a opção de pontuação. Falha/tempo limite da IA (12 s) mantém o original se o editor não mudou. Verifica snapshot antes de inserir e cancela a resposta ao mudar de campo.
- Nos modos IA, microfone aguarda a revisão antes de reiniciar; não há composição parcial no campo. Até 1200 caracteres por revisão. Não envia áudio ao Gemini. SDK 36, assinatura, dependências e workflow preservados. Build e homologação real pendentes.

## 0.1.5 — Comandos de voz e pontuação

- Comandos opcionais com prefixo “comando”: vírgula, ponto final, ponto de interrogação, ponto de exclamação, dois pontos, ponto e vírgula, nova linha e novo parágrafo. Funcionam mesmo com pontuação automática desativada.
- Comando apagar última palavra em frase isolada, apenas com cursor conhecido e sem seleção. Modo de comandos desativado por padrão; quando ativo, insere resultados finais por frase para evitar executar hipóteses parciais.
- Ditado contínuo, proteção de campos, SDK 36, assinatura e workflow preservados. Compilação Android e teste em aparelho pendentes.

## 0.1.4 — Ditado contínuo e painel compacto

- Ditado contínuo por sessões sucessivas do reconhecedor, com pausa de 350 ms entre pedidos, limite total de cinco minutos e até duas novas tentativas por ausência de fala.
- Painel compacto com teclas visíveis, intensidade do microfone, pontuação persistente e atualizações sem reconstrução das teclas. Resultados parciais usam composição Android quando há cursor conhecido; resultado final substitui a composição. Digitação manual encerra o ditado e preserva o texto visível.
- Fallback para serviço padrão se o idioma estiver indisponível localmente; pode exigir internet. SDK, assinatura, dependências e workflow preservados. Build e homologação real pendentes.

## 0.1.3 — Ditado automático e interface

- Ditado com inserção automática após resultado final, painel visual renovado e opção de pontuação desligada por padrão.
- Botão de nova tentativa após falha; proteção de campos e cancelamento preservados.
- SDK, assinatura e workflow preservados. Compilação e teste real pendentes.

## 0.1.2 — Ditado por voz

- Ditado por voz em português brasileiro integrado à barra de ferramentas, com resultados parciais e confirmação explícita de inserção.
- Reconhecimento local quando o Android oferecer serviço compatível; caso contrário usa o serviço padrão, que pode exigir internet. Sem envio ao Gemini pelo teclado.
- Permissão solicitada no primeiro toque; bloqueio em campos sensíveis, cancelamento ao trocar de editor ou ocultar o teclado, liberação do reconhecedor e limite de sessão.
- Opção para ocultar o microfone, prévia atualizada; SDK, dependências, assinatura e workflow preservados. Compilação Android e homologação em aparelho pendentes.

## 0.1.1 — Compatibilidade de sugestões com Chrome e Gemini

- Compatibilidade com Chrome (estável, beta, dev e Canary) e Gemini (aplicativo e host Google): sugestões, autocorreção e ferramentas manuais de IA em campos de texto comuns mesmo quando o editor declara NO_SUGGESTIONS ou AUTO_COMPLETE.
- Barra de endereços do Chrome: sugestões manuais de palavras e endereços pessoais, sem autocorreção, pontuação inteligente, IA ou espaço automático ao selecionar uma sugestão.
- Campos sem aprendizado personalizado: apenas sugestões públicas locais quando elegíveis; sem vocabulário pessoal, aprendizado, IA ou captura de área de transferência. Senhas, PINs, campos não textuais e variações desconhecidas continuam protegidos.
- Sem mudanças de layout, dependências, identificadores, assinatura ou workflow. Homologação em Chrome/Gemini reais pendente.

## 0.1.0 — Primeira versão regular — saída da beta

- Primeira versão regular do Uai Teclado, sem sufixo beta.
- Encerrada a fase beta; manutenção focada em correções pontuais e qualidade da digitação.
- Preservados os temas, autocorreção local, emojis, área de transferência, assistente Gemini e sistema de atualização da versão anterior.
- Identidade e assinatura permanente mantidas; atualização sem reinstalação quando a assinatura instalada for a mesma.

## 0.1.0-beta.59 — Correção do build 86 e preparação da saída da beta

- Corrigida a divergência de notas registrada no build 86 da beta.57; metadados da beta.59 sincronizados.
- Novo script local de preparação de versão, com validação prévia e preservação do histórico.
- Última beta planejada; próxima entrega 0.1.0 (118), após confirmação da compilação e testes no aparelho.

## 0.1.0-beta.58 — Compatibilidade de identificação e correção de metadados

- Base beta.57 (115), entrega beta.58 (116). Corrigida a divergência das notas de lançamento que ainda indicavam beta.56.
- `versionName` e `versionCode` explícitos em `app/build.gradle.kts` para leitores estáticos de código-fonte; `version.properties` permanece referência obrigatória. Gradle e CI rejeitam divergências. Ao incrementar a versão, sincronize ambos e as notas/documentação.
- Atualizados testes de versionamento e de seleção visual dos temas da beta.57. As opções de aparência permanecem inalteradas.
- O aviso vermelho pertence ao gerenciador de envio, cujo código não está neste ZIP. A versão explícita melhora a possibilidade de leitura, mas não garante que o gerenciador reconheça a versão remota antiga ou deixe de mostrar o aviso. Nenhuma alteração remota efetuada.
- Consulte [VALIDACAO-BETA58](docs/VALIDACAO-BETA58.md). Build Android e teste do envio pendentes.

## 0.1.0-beta.57 — Aparência mais visual nas escolhas de tema

- Base beta.56 (114), entrega beta.57 (115).
- A tela **Aparência** deixou de usar listas simples com rádio para os temas principais.
- **Tema do aplicativo** agora usa chips grandes de seleção com subtítulo.
- **Tema do teclado** agora usa cards clicáveis com mini prévia visual do teclado, facilitando comparar os estilos antes de aplicar.
- Mantidos os sliders de altura e tamanho das letras e a prévia completa do teclado abaixo.
- Nenhuma dependência nova. Preferências existentes preservadas.
- **Limitação importante:** a tela **"Conferir envio"** com o aviso vermelho não foi localizada no código-fonte deste projeto de teclado. Por isso, essa parte não foi alterada aqui e precisa ser ajustada no app correspondente.
- Build Android completo e homologação visual continuam pendentes neste ambiente.


Teclado Android em Kotlin (InputMethodService), configurações Jetpack Compose/Material 3, SDK 36, min SDK 26. O teclado usa Views nativas para reduzir dependências e evitar problemas de ciclo de vida do Compose no serviço IME.

## 0.1.0-beta.56 — Encerramento da refatoração e manutenção

- Base beta.55 (113), entrega beta.56 (114). Encerrada a rodada ampliada de 12 etapas. O usuário confirmou que o teclado está muito bom; a partir desta versão, priorizar pequenos ajustes identificados em testes reais, sem refatorações extensas ou funções novas por iniciativa própria.
- `scripts/verificar-versao.py` verifica também o título do README e a primeira seção de versão de README, CHANGELOG e CONTINUIDADE; documentação ausente ou divergente falha antes da compilação. Histórico preservado. Três novos métodos de teste cobrem divergências, ausência e versão apenas no histórico.
- Código Kotlin, recursos do teclado, dependências, manifesto, identidade, assinatura, cinco variantes release e workflow permanecem idênticos à beta.55. Não há alteração nas preferências. Consulte [VALIDACAO-BETA56](docs/VALIDACAO-BETA56.md) para a revisão e lista de homologação.
- Não promover a estável/RC automaticamente: confirmar compilação, instalação e uso diário. Próxima entrega somente para ajustes pontuais reportados durante testes; incrementar versionName e versionCode a cada entrega.

## 0.1.0-beta.55 — Limpeza de código e duplicações

- Base beta.54 (112), entrega beta.55 (113). Removido `Updates.openRelease`, sem chamadas no código ou testes; preservada a ação `Updates.openReleases` usada pela interface.
- `WordForms.fold` passa a ser a implementação comum da normalização para `ContextualCorrection`, `CorrectionContext` e `EmojiCatalog`, preservando minúsculas com Locale.ROOT, NFD e remoção de marcas. Mantida a comparação de sequências Unicode completas no catálogo.
- `KeyboardLayoutRules` concentra a alternância entre páginas de letras, números e símbolos. `KeyboardPages` e `UaiImeService` passam a usar constantes existentes; IDs e navegação preservados.
- Quatro novos testes Kotlin, 23 métodos isolados aprovados incluindo regressões de emojis e layout. Sem novas dependências ou alterações de preferências, identidade, SDK, assinatura ou workflow. Consulte [VALIDACAO-BETA55](docs/VALIDACAO-BETA55.md). Próxima etapa: beta.56, revisão arquitetural final. Build Android completo e homologação pendentes.

## 0.1.0-beta.54 — Concorrência, memória e correção do build 83

- Base beta.53 (111), entrega beta.54 (112). Log Android APK Release 83: `compileDebugKotlin` falhou em `SuggestionStrip.kt:43` com duas referências não resolvidas a `views`. O parâmetro agora é propriedade privada da classe; as fontes normal e de destaque são reutilizadas por instância.
- `ImeCallbackGate` bloqueia novos callbacks de sugestões e carregamento de dicionários após destruição do serviço; callbacks já enfileirados são ignorados e a fila do Handler é limpa no encerramento existente. O carregamento de dicionários em andamento não é interrompido.
- `LatestSuggestionWorker` recupera os indicadores de execução/entrega quando o executor ou a fila da interface rejeita uma tarefa, descartando resultados não entregáveis. Mantida a janela de 40 ms e a política de última solicitação.
- Sem novas dependências, alterações de preferências, assinatura ou workflow. Consulte [VALIDACAO-BETA54](docs/VALIDACAO-BETA54.md). Próxima etapa: beta.55, código morto e duplicações; beta.56, revisão final. Build Android completo e homologação pendentes.

## 0.1.0-beta.53 — Refatoração do atualizador

- Base beta.52 (110), entrega beta.53 (111). `UpdateArtifactStore.kt` concentra arquivos privados, escrita em fluxo, sincronização em disco, remoção, tamanhos e SHA-256; `UpdateTransfer` mantém estado, coroutines, validação de pacote/assinatura e instalador Android.
- Retomada exige intervalo HTTP exato, tamanho e codificação compatíveis. O arquivo de saída só é aberto após receber bytes e verificar a pausa; falha na primeira leitura preserva o parcial anterior mesmo quando o servidor responde HTTP 200 à retomada. Arquivos maiores que o esperado são rejeitados. Exclusão incompleta ou falha ao limpar metadados não é anunciada como sucesso.
- Falha ao abrir o instalador conserva o estado READY e permite nova tentativa, sem exigir outro download. Mantidos SHA-256, identidade, versão crescente, assinatura, permissões de instalação e seleção por ABI. A pausa continua cooperativa e pode aguardar I/O de rede.
- 15 testes Kotlin/JVM isolados (5 anteriores e 10 novos); 42 testes Python. Nenhuma nova dependência. SDK 36, assinatura, cinco APKs, workflow e preferências preservados. Consulte [VALIDACAO-BETA53](docs/VALIDACAO-BETA53.md). Próxima etapa: beta.54, concorrência e memória; beta.55, código morto; beta.56, revisão final. Homologação Android e teste de rede real pendentes.

## 0.1.0-beta.52 — Temas do teclado e revisão de sugestões

- Base beta.51 (109), entrega beta.52 (110). Temas independentes das configurações: Claro moderno, Escuro grafite, AMOLED, Azul AL Sistemas e Automático (Android). Modo automático usa cores do sistema a partir do Android 12, com fallback claro/grafite. A escolha é persistida em `keyboard_theme` e a prévia acompanha a mudança.
- Barra de ferramentas com fundo integrado e altura de 48 dp; raio das teclas de 6 dp; emojis rápidos sem fundos individuais; Enter com cor de destaque; segunda sugestão destacada. Altura das teclas, disposição e hit targets preservados. Sincronização visual da barra de navegação quando permitida pelo Android.
- Correções explícitas `opniao`/`opnião` → `opinião`; erros ortográficos conhecidos deixam de aparecer como alternativas linguísticas não literais e erros editoriais não oferecem adição rápida ao dicionário. Cadastro manual e proteção de termos pessoais preservados.
- SDK 36, identidade, assinatura, cinco APKs, workflow, Gemini e atualizador preservados. Consulte [VALIDACAO-BETA52](docs/VALIDACAO-BETA52.md). Homologação Android pendente. Próxima etapa: beta.53, refatoração do atualizador; concorrência/memória na beta.54, código morto na beta.55 e revisão final na beta.56.

## 0.1.0-beta.51 — Componentes visuais e configurações

- Base beta.50 (108), entrega beta.51 (109). `SettingsComponents.kt` reúne cartões, cabeçalhos, ícones, linhas de navegação, seleção exclusiva e interruptores. Linhas de configuração usam alvo mínimo de 48 dp, rótulos selecionáveis e apenas uma ação acessível por controle. Opções desabilitadas mantêm o bloqueio.
- Aparência, digitação, ajustes, Gemini (incluindo seleção de modelo) e download automático usam os componentes compartilhados. A prévia do teclado foi transferida sem alterar sua implementação para `KeyboardSettingsPreview.kt`. As chaves, valores padrão, callbacks de limpeza, credenciais e regras de autorização foram preservados.
- Área de conteúdo com margem externa horizontal de 12 dp, espaçamento vertical de 10 dp, largura máxima de 640 dp e rolagem reiniciada ao trocar de tela. Mantido o tratamento de insets e IME. Não houve alteração no teclado real, nos diálogos institucionais ou no motor de atualização.
- 42 testes Python aprovados (37 anteriores + 5 verificações estáticas locais). Sem novas dependências, SDK 36, identidade, assinatura, cinco APKs e workflow preservados. Consulte [VALIDACAO-BETA51](docs/VALIDACAO-BETA51.md). Compilação Compose/Android, acessibilidade e layout real pendentes. Próxima etapa: beta.52, revisão do sistema de atualização.

## 0.1.0-beta.50 — Refatoração do assistente Gemini

- Base beta.49 (107), entrega beta.50 (108). `WritingRequestRunner` concentra leitura de configuração, chave e época do cache, reaproveitamento, execução simples ou com alternativas e timeout de 60 segundos. Tipos de configuração e falha separados do armazenamento e transporte em `GeminiRequestTypes.kt`.
- A sessão continua responsável por autorização, captura e validação do editor, substituição/desfazer e mensagens. O executor verifica novamente a autorização após leitura da configuração; respostas só entram no cache após validação da sessão. Registro do Job antes da notificação à interface, com início lazy para respeitar cancelamento síncrono.
- Mantidos modelos, prompts, contagem de tokens, limite de 16 resultados/120 segundos/48.000 unidades UTF-16, criptografia, preferências, layout, SDK 36, identidade, assinatura, cinco APKs e workflow. Dez novos métodos de teste; 90 testes Kotlin/JVM isolados aprovados com adaptador mínimo JUnit e coroutines locais. Consulte [VALIDACAO-BETA50](docs/VALIDACAO-BETA50.md). Próxima etapa: beta.51, componentes visuais e configurações. Homologação Android pendente.

## 0.1.0-beta.49 — Dados linguísticos externos

- Base beta.48 (106), entrega beta.49 (107). Extraídos os 444 contextos e 1.330 candidatos editoriais de `ContextWords.kt` para `app/src/main/assets/lexicon/contextos.tsv`, com igualdade exata de conteúdo, grafia e ordem em relação à beta.48.
- O trabalhador de dicionários valida a tabela e prepara o índice de contexto antes da publicação da base inicial. Snapshot volátil substituído de uma vez; nenhuma leitura de arquivo por tecla. Rejeição de linhas inválidas, chaves duplicadas, contextos de mais de três palavras e tabelas incompletas (mínimo de 444 entradas na carga do APK).
- Mantidos `EditorialBigramIndex`, regras de correção, proteção de ambiguidades, preferências, SDK 36, identidade, assinatura, cinco APKs e workflow. Quatro novos métodos de teste; 167 testes Kotlin/JVM isolados aprovados com adaptador mínimo de JUnit. Consulte [VALIDACAO-BETA49](docs/VALIDACAO-BETA49.md). Próxima etapa: beta.50, reorganização do assistente Gemini. Homologação Android pendente.

## 0.1.0-beta.48 — Refatoração do motor de digitação

- Base beta.47 (105), entrega beta.48 (106). `TypingEditTransaction` centraliza cinco caminhos de edição: pontuação, autocorreção, desfazer correção, desfazer pontuação e seleção de sugestão. Distingue recusa de remoção, aplicação, recuperação aceita e recuperação não concluída.
- Mantidos os limites de leitura, as regras linguísticas, o aprendizado, a proteção de campos privados e os procedimentos específicos de recuperação. Lotes encerrados em `finally`; exceções propagadas sem repetir edições incertas. Não é uma garantia de atomicidade do editor Android.
- Seis novos testes de transação e regressões linguísticas: 147 métodos Kotlin/JVM isolados aprovados com adaptador mínimo JUnit. 37 testes Python aprovados. Sem novas dependências. Consulte [VALIDACAO-BETA48](docs/VALIDACAO-BETA48.md). Homologação Android pendente. Próxima etapa: beta.49, separar dados linguísticos do código.

## 0.1.0-beta.47 — Controladores de área de transferência e emojis

- Base beta.46 (104), entrega beta.47 (105). `ImeClipboardController` concentra captura, monitoramento, histórico e referências ao painel; `ImeEmojiController` mantém painel, registro de uso, linha rápida e seu descarte. O serviço mantém permissões do editor, edição e navegação; 634 → 547 linhas.
- Política de captura separa ignorar, consumir apenas metadados e capturar texto. Mantidos os bloqueios de editor privado/desconhecido, IME não padrão, histórico desativado e serviço destruído. A colagem de registros passa também pela verificação de acesso do controlador. Não contorna restrições do Android.
- `QuickEmojiState` mantém cache condicionado à personalização e combina até oito posições únicas priorizando contexto. Invalidação ao registrar uso, descartar a linha ou bloquear acesso. Callbacks do painel descartado e cliques de linha substituída são bloqueados. Catálogo de 416 entradas, preferências e armazenamento preservados.
- Sem novas dependências; SDK 36, identidade, assinatura, cinco APKs e workflow preservados. 59 testes Kotlin/JVM isolados aprovados. Consulte [VALIDACAO-BETA47](docs/VALIDACAO-BETA47.md). Próxima etapa: beta.48, motor de digitação e autocorreção.

## 0.1.0-beta.46 — Controlador de sugestões

- Base beta.45 (103), entrega beta.46 (104). `ImeSuggestionController` concentra o estado da barra, a janela fixa de 40 ms, a fila assíncrona existente, a validação da época do cache e o descarte de resultados. `UaiImeService` mantém integração Android, leitura do editor e montagem da solicitação; 695 → 634 linhas.
- A barra substituída perde suas referências e invalida resultados pendentes. Campos privados, janela oculta e função desativada impedem entrega e escolha. Desativar sugestões agora também limpa imediatamente a barra e as evidências de autocorreção; a escolha continua validada contra o editor pelo `TypingController`.
- A evidência ortográfica automática permanece separada de sugestões personalizadas e ações de adicionar palavras. Mantidos motor linguístico, layout, preferências, dependências, SDK 36, identidade, assinatura e cinco APKs. Consulte [VALIDACAO-BETA46](docs/VALIDACAO-BETA46.md).
- Próxima etapa: beta.47, separação dos painéis de área de transferência e emojis. Homologação Android pendente; RC adiada.

## 0.1.0-beta.45 — Refatoração do ciclo de vida do IME

- Base beta.44 (102), entrega beta.45 (103). `ImeLifecycle` centraliza seis indicadores de sessão: janela visível, entrada ativa, serviço destruído, privacidade do editor, disponibilidade da área de transferência e última classificação de privacidade. Transições encapsuladas; a janela oculta não equivale ao encerramento do editor. A destruição impede reativação do estado.
- Privacidade e disponibilidade da área de transferência são atualizadas em conjunto na troca de editor e no início da View, antes das invalidações seguintes. A última classificação permanece disponível para captura em segundo plano conforme as regras existentes. Não altera as restrições de acesso à área de transferência impostas pelo Android.
- `ImeLexiconLoader` extrai a sequência de pré-carregamento das bases editoriais, municípios e frequência; falhas de I/O mantêm os comportamentos anteriores. A execução continua na thread de baixa prioridade e as notificações são encaminhadas pelo Handler principal.
- Sem novas dependências; SDK 36, minSdk 26, identificadores, cinco APKs, assinatura, workflow, layout e dados preservados. 20 testes Kotlin/JVM isolados (13 novos e 7 anteriores) e 37 testes Python aprovados. Consulte [VALIDACAO-BETA45](docs/VALIDACAO-BETA45.md). Homologação Android pendente.
- Rodada de refatoração ampliada por solicitação do usuário; RC adiada. Próxima etapa: beta.46, isolamento do controlador de sugestões.

## 0.1.0-beta.44 — Refatoração e revisão de manutenção

- Base beta.43 (101), entrega beta.44 (102). Extraída a política `ImePreferencePolicy` para classificar notificações de aprendizado, barra de ferramentas e geometria, sem dependência de Android. Nove chaves de persistência centralizadas; aliases dos stores e valores armazenados preservados.
- Rotinas de invalidação de sugestões e descarte de painéis/linha rápida centralizadas no serviço IME. Mantida a distinção entre invalidar o resultado visível, invalidar também o cache linguístico e limpar referências de uma View substituída. Ordem de execução e proteção contra notificações automáticas preservadas.
- Sem alterações nos algoritmos ortográficos, interface, Gemini, emojis, assinatura, SDK 36, identificadores, workflow ou cinco APKs. Sem novas dependências. Refatoração localizada, não reescrita integral do serviço.
- Validação: 7 métodos Kotlin/JVM isolados e 37 testes Python aprovados. Consulte [VALIDACAO-BETA44](docs/VALIDACAO-BETA44.md). Próxima etapa: beta.45, preparação e checklist de candidata a estável; não declarar estabilidade sem homologação.

## 0.1.0-beta.43 — Refinamento do painel de emojis

- Base beta.42 (100), entrega beta.43 (101). Busca local com índice pré-normalizado de palavras, prioridade para termos inteiros, prefixos e sinônimos, seguida de fragmentos de pelo menos três letras. Sete grupos de aliases editoriais, incluindo Android, IA e keyboard. Catálogo de 416 entradas mantido.
- A busca conserva os controles do QWERTY local e atualiza somente os resultados a cada letra; botão limpar, contador e identificação da categoria. Emojis e emoticons de texto ganham linhas separadas, com oito e três colunas respectivamente. Ao fixar/remover favorito, preserva a posição de rolagem quando possível.
- Variantes já presentes em recentes ou favoritos passam a oferecer o emoji original e as opções conhecidas. Descrição acessível herdada da entrada-base. Mantidas inserção explícita, privacidade, armazenamento local, SDK 36, identidade, assinatura, cinco APKs e workflow; sem novas dependências.
- Consulte [VALIDACAO-BETA43](docs/VALIDACAO-BETA43.md). Próxima etapa: beta.44, refatoração e revisão geral.

## 0.1.0-beta.42 — Eficiência do Gemini

- Base beta.41 (99), entrega beta.42 (100). Prompts de revisão, correção rápida e tradução mais concisos, mantendo separação entre texto e instrução, proteção de fatos, nomes e sentido. Modelos, limites de geração e ausência de tentativas automáticas preservados. Menos caracteres de instrução não prova redução proporcional de tokens.
- Cache exato local de até 16 respostas por 120 segundos, agora limitado também a 48.000 unidades UTF-16 de texto agregado (contagem conservadora, não medição de RAM). Descarte LRU; expiração e limpeza preservadas. Controle de época impede que resposta em andamento repovoe o cache após limpeza. Se reutilização estiver desativada, não calcula a chave; Refazer não consulta cache. SHA-256 com campos prefixados por tamanho e codificação hexadecimal sem formatação por byte.
- Mantidos consentimento, validação do editor, tradução por idioma, alternativas, estatísticas de consumo, SDK 36, identidade, assinatura, workflow e cinco APKs. Sem novas dependências. Consulte [VALIDACAO-BETA42](docs/VALIDACAO-BETA42.md).

## 0.1.0-beta.41 — Dicionário pessoal e aprendizado seletivo

- Base beta.40 (98), entrega beta.41 (99). Palavras desconhecidas com pelo menos três caracteres exigem três ocorrências completas, com evidência temporária limitada a 100 termos em RAM. E-mails e sites simples mantêm duas ocorrências e autorização específica. As opções continuam desativadas por padrão.
- Filtro local por tabelas editoriais de ortografia, acentos e abreviações; não usa aproximações, preserva ambiguidades, nomes protegidos e cidades. Após carregar as bases, remove somente entradas automáticas antigas reconhecidas como erros; os termos manuais permanecem, inclusive quando o usuário deseja preservar uma grafia alternativa. Frequência e contexto deixam de acumular novas ocorrências de erros editoriais; não são apagados os contadores históricos.
- Ajustes do dicionário mostram quantidades manuais/aprendidas, ação Fixar e limpeza seletiva confirmada. Limites de 500 entradas e 300 automáticas, proteção de campos privados, armazenamento local, prioridade manual e snapshot imutável preservados. Não há garantia de que um erro desconhecido repetido nunca será aprendido.
- Mantidos SDK 36, identificador `alsistemas.uaiteclado`, assinatura, cinco APKs, workflow, Gemini, layout e emojis. Sem novas dependências. Consulte [VALIDACAO-BETA41](docs/VALIDACAO-BETA41.md).

## 0.1.0-beta.40 — Precisão em português e pontuação

- Base beta.39 (97), entrega beta.40 (98). Mais 34 mapeamentos ortográficos editoriais no asset `lexicon/correcoes.tsv`, incluindo corrige, corrigir, adicionar, próximo, digitar e documentação. Não altera o mecanismo de sugestões aproximadas nem adiciona um segundo corretor.
- Acentuação contextual restrita: sem dúvida, em público e vou lá; preservadas as formas ambíguas quando não há contexto suficiente. Mantidos proteção do dicionário pessoal, controles de acentuação/ortografia e limites de texto estruturado.
- Pontuação inteligente insere espaço após vírgula, ponto e vírgula, exclamação e interrogação explicitamente digitados na mesma posição, seguidos de letra em texto comum. Preserva espaços explícitos, números, texto à direita, pontos e dois-pontos, assim como o comportamento de desfazer dois espaços. Atualizada a descrição nos ajustes.
- SDK 36, identificador `alsistemas.uaiteclado`, assinatura, cinco APKs, workflow, Gemini, layout, emojis e otimizações beta.39 preservados. Sem novas dependências ou chamadas de IA.
- Validação local: 96 métodos Kotlin/JVM isolados (adaptador de asserções JUnit), 37 testes Python; build Android e homologação no aparelho pendentes. Consulte [VALIDACAO-BETA40](docs/VALIDACAO-BETA40.md).

## 0.1.0-beta.39 — Fluidez da digitação

- Base beta.38 (96), entrega beta.39 (97). Letras e símbolos das fileiras usam `performClick` diretamente na soltura válida, sem a fila de clique padrão da View. Mantidos toque longo de acentos, prévia, tolerância de movimento, cancelamento ao trocar de painel e caminhos de acessibilidade. Backspace cancela repetição ao sair da área tolerada.
- Confirmações ordinárias do cursor já previsto não invalidam novamente o trabalhador de sugestões. Mudanças externas, composição e notificações de posição igual continuam atualizando. A linha rápida de emojis reutiliza até oito Views por painel; proteção contra troca de emoji durante o toque. Fontes compartilhadas, menos atualizações redundantes de caixa e menos alocações no caminho de digitação.
- Mantidos SDK 36, pacote `alsistemas.uaiteclado`, assinatura, cinco APKs, Gemini, regras de autocorreção e interfaces beta.38. Nenhuma nova dependência. Não há medição de latência ou RAM no aparelho nesta entrega.
- Validação: seis métodos de teste Kotlin/JVM isolados (adaptador JUnit mínimo), incluindo 1.000 ciclos simulados de toque. Build Android e testes de integração/toque no aparelho pendentes. Consulte [VALIDACAO-BETA39](docs/VALIDACAO-BETA39.md).

## 0.1.0-beta.38 — Emojis e diálogos responsivos

- Base beta.37 (95), entrega beta.38 (96). Novo painel nativo com 416 entradas base (emojis, símbolos e emoticons), categorias, busca local por palavras em português sem acentos, recentes, favoritos e frequentes. Toque longo permite fixar e acessar tons de pele e variações selecionadas. O botão de emoji existente alterna entre painel e letras; ABC volta às letras. Busca interna não altera o texto do aplicativo. Renderização depende das fontes Unicode do aparelho.
- Aparência: linha rápida opcional e sugestões por contexto opcionais, usando regras locais e a consulta de sugestões já existente; sem Gemini ou dependências novas. Personalização de emojis é local e pode ser desativada/limpa. Campos privados não oferecem o painel. Mantidos atalhos existentes e QWERTY.
- Boas-vindas, aviso pós-instalação e diálogo de nova versão usam componente responsivo com margens externas de 12 dp, largura máxima de 560 dp, corpo rolável e ações separadas. Apoio voluntário em área secundária. Atualização mostra resumo expansível, tamanho/canal, progresso agrupado, pausa/retomada, ocultar, instalar e cancelamento confirmado (aguarda o término do escritor e desliga download automático). Verificações de integridade, identidade e assinatura preservadas.
- Identidade `alsistemas.uaiteclado`, SDK 36/minSdk 26, workflow, distribuição de cinco APKs, assinatura e Gemini mantidos. Atualiza normalmente a beta.37 de mesma assinatura. Sem GIFs ou catálogo Unicode completo nesta rodada.
- Validação local: 37 testes Python aprovados e 13 verificações Kotlin/JVM isoladas do catálogo aprovadas. Testes JUnit acrescentados para CI, ainda não executados pelo Gradle. Build Android, lint, comportamento visual e fluxo real de atualização pendentes. Consulte [VALIDACAO-BETA38](docs/VALIDACAO-BETA38.md).

## 0.1.0-beta.37 — Identidade AL Sistemas e correção do Release 77

- Base: beta.36 (94); entrega beta.37 (95). Identidade Android `alsistemas.uaiteclado` e namespace Kotlin correspondente. Core interno `alsistemas.core`. Migração de fontes, imports, testes, benchmark, manifesto, configuração do IME, autoridades FileProvider, configuração Core e validador dos cinco APKs. Referências antigas permanecem exclusivamente no histórico, identificadas como tais.
- Instalação independente: não há migração de configurações, dicionário pessoal, histórico, clipboard, chave Gemini ou consentimento. A instalação anterior permanece separada até ser desinstalada. Baixe o novo APK manualmente, habilite e selecione o novo IME e configure novamente a chave Gemini. O atualizador preserva a validação de pacote e assinatura; não autoriza atualização entre identidades.
- Release 77: `app/build.gradle.kts` ainda continha beta.35/93 enquanto `version.properties` indicava beta.36/94. Gradle agora lê a versão e o código diretamente de `version.properties`; pré-validação impede regressão para valores literais, detecta notas divergentes e propriedades inválidas. Workflow executa também a auditoria de identidade.
- Preservados SDK 36/minSdk 26, assinatura permanente e quatro Secrets, repositório `drilemoz/UaiTeclado`, cinco variantes de APK, nome/prefixo de distribuição, tradutor direto, Gemini, dicionários e motor de digitação. Nenhuma dependência nova.
- Validação local: 37 testes Python aprovados, incluindo regressão do Release 77 e auditoria de identidade; 4 verificações Kotlin/JVM isoladas de ordenação de versões e nomes de APK aprovadas. Sem Gradle/SDK Android, APK, CI, lint ou teste de aparelho nesta entrega. Consulte [VALIDACAO-BETA37](docs/VALIDACAO-BETA37.md) e [MIGRACAO-IDENTIDADE](docs/MIGRACAO-IDENTIDADE.md).

## 0.1.0-beta.36 — Tradutor direto e correção da publicação

- Base beta.35 (93), beta.36 (94). Traduzir inicia automaticamente após autorização existente, usando o último idioma salvo. Trocar idioma inicia tradução do mesmo trecho válido; escolher o mesmo idioma não gera nova chamada. Painel mostra seletor de destino e resultado, sem duplicar o original ou exibir seleção de escopo. Copiar, Substituir, Refazer, cancelamento e cache preservados.
- Ajustes Gemini > Tradução permite escolher frase ou parágrafo (padrão: parágrafo atual); seleção explícita tem prioridade. Correção e outras revisões mantêm escopo anterior. Limites de trecho, consentimento, verificações do editor e desfazer preservados.
- Log Android APK Release 76 da beta.34: build e validação dos APKs concluídos; publicação falhou por notas de versão divergentes. Na base beta.35, release-notes.txt ainda indicava beta.33. Notas sincronizadas e nova checagem antecipada antes do build, mantendo validação final, assinatura e cinco APKs.
- Validação local: 84 métodos Kotlin/JVM de regras e transação (adaptador JUnit mínimo) e 28 testes Python aprovados. Sem compilação Android ou teste real Gemini nesta versão. Consulte docs/VALIDACAO-BETA36.md.

## 0.1.0-beta.35 — Estatísticas e consolidação Gemini

- Base beta.34 (92), beta.35 (93). Economia de tokens exibe consumo informado pelo Gemini, tentativas de geração (incluindo testes da chave), chamadas sem total informado e reutilizações do cache local. Diagnóstico detalha tokens de entrada, saída, raciocínio e entrada em cache do Google. O total é o `totalTokenCount` da API, não a soma dos componentes. Sem solicitações extras, estimativas fictícias ou cálculo de cobrança. Somente números agregados persistidos; opção de zerar com confirmação e proteção contra respostas tardias. Estatísticas começam nesta versão e abrangem apenas este aparelho.
- Preservados sete atalhos, cache temporário, alternativas, tradução, correção rápida, validação do editor e desfazer. Nenhuma alteração no SDK, pacote, assinatura, workflow ou dependências. Contadores não interferem na geração se houver falha de registro.
- Validação local: 81 métodos Kotlin/JVM (sete novos) via adaptador JUnit mínimo e 26 testes Python aprovados. Build Android, CI, APK, persistência/interface no dispositivo e uso real da API pendentes. Consulte docs/VALIDACAO-BETA35.md. Rodada Gemini consolidada em código; homologação antes de novas funcionalidades.

## 0.1.0-beta.34 — Economia de tokens Gemini

- Base beta.33 (91), beta.34 (92). Reutilização opcional ativada por padrão: cache LRU em RAM com até 16 respostas completas, validade de 120 segundos para consulta no mesmo campo. Chave SHA-256 inclui texto exato, instrução, credencial, modelo, momento do teste e tipo de resposta. O botão Refazer ignora e remove a entrada anterior; resultados incompletos, incompatíveis ou cancelados não são cacheados. Cache limpo ao trocar campo, ocultar teclado, desligar atalho IA, alterar a preferência ou destruir o serviço. Sem gravação do cache em disco; expiração verificada nas consultas/inserções. A substituição continua a exigir autorização e conferência do editor.
- Instruções compactadas, preservando a separação entre instrução e texto; alternativas em uma chamada. Limites de geração proporcionais ao tamanho do trecho nos modelos explicitamente compatíveis, mantendo máximos anteriores (8192/16384). Gemini 3.1/3.5 Flash-Lite usa MINIMAL e Gemini 2.5 Flash/Flash-Lite usa thinkingBudget 0; outros modelos conservam as configurações anteriores. Limite de geração atingido gera aviso sem substituir ou repetir automaticamente. Nenhuma mudança de modelo selecionado, motor de digitação, interface da barra, dependência ou workflow. Menor teto não implica economia proporcional; custo real depende dos tokens usados.
- Validação local: 74 métodos Kotlin/JVM de regras e transação (nove novos) via adaptador JUnit mínimo e 26 testes Python aprovados. Sem build Android, lint, CI, APK, API real ou medição efetiva de tokens. Consulte docs/VALIDACAO-BETA34.md.

## 0.1.0-beta.33 — Três atalhos Gemini e menu de melhorias

- Base beta.32 (90), beta.33 (91). Barra com sete células iguais: Ajustes, Emoji, Área, Colar, Traduzir, Melhorar e Corrigir. Altura de 50 dp (mais 2 dp de padding vertical), ícones de 22 dp e rótulos abaixo de 10 sp com ajuste automático. A opção Nomes dos atalhos controla também a prévia. A digitação e as dimensões das teclas não foram modificadas.
- Traduzir mantém painel independente e envio sob comando. Melhorar abre menu sem chamada automática: três alternativas, reescrever, profissional, informal, encurtar, expandir, resumir, ortografia e personalizada. A seleção da operação inicia revisão manual; preservados o idioma salvo, a seleção/frase e a opção de parágrafo. Encurtar é operação distinta de resumir. Corrigir força Gramática e usa a correção rápida por padrão quando não existe escolha salva; respeita a desativação explícita e o consentimento inicial com revisão manual. Ajustes permitem fluidez leve opcional, desligada por padrão. Toque longo abre assistente completo. Indicador circular durante solicitação, inclusive sem rótulos; outros atalhos Gemini ficam bloqueados durante correção rápida. Cancelamento, validação do trecho e desfazer preservados.
- Validação local: 65 métodos Kotlin/JVM de regras e transação (cinco novos) via adaptador JUnit mínimo, 26 testes Python aprovados. Sem SDK/Gradle Android, build, lint, CI, APK, teste real do Gemini ou aparelho. Nenhuma dependência nova. Consulte docs/VALIDACAO-BETA33.md.

## 0.1.0-beta.32 — Correção rápida Gemini

- Base beta.31 (89), beta.32 (90). Ajustes Gemini incluem a opção Corrigir com um toque, desativada por padrão. Quando ativada, IA corrige gramática, ortografia e pontuação da seleção ou frase atual e tenta substituição verificada sem abrir o assistente; toque prolongado abre o assistente completo. O atalho IA fica imediatamente à direita de Colar, na extremidade da barra; Traduzir mantém atalho independente. A prévia usa a mesma ordem.
- Durante a solicitação, IA… indica processamento; tocar novamente cancela. Digitar, apagar, aceitar sugestão, colar, trocar página, sair do editor ou alterar o trecho cancela a edição pendente. A autorização inicial continua obrigatória e usa o modo manual. Resposta idêntica não altera o texto; erros ou resposta incompatível levam à revisão manual quando o contexto ainda é autorizado. Apenas Gramática pode ser aplicada automaticamente; a transação confere texto e seleção antes de editar, não repete commits e oferece Desfazer quando a substituição é confirmada. Alteradas as informações de consentimento e privacidade.
- Validação local: 60 métodos Kotlin/JVM das regras de escrita, transação, alternativas, painel, barra, geometria e correção rápida; 26 testes Python aprovados. Nenhuma dependência, alteração de SDK, assinatura ou workflow. Sem build Android, lint, CI, APK, teste real da API ou aparelho. Consulte docs/VALIDACAO-BETA32.md.

## 0.1.0-beta.31 — Tradutor Gemini independente

- Base beta.30 (88), beta.31 (89). Novo ícone de tradução ao lado de IA na barra do teclado, ligado à mesma preferência e restrições de campos; a prévia nos ajustes foi sincronizada. Traduzir continua disponível também no assistente e abre o painel dedicado. O idioma de origem é inferido pelo Gemini; o destino é selecionável em seis opções diretamente no painel e persistido. Abrir o tradutor, autorizar ou trocar o idioma não dispara tradução; é necessário tocar em Traduzir. Preferência antiga de tradução automática como operação padrão do assistente retorna a Gramática, preservando o idioma salvo.
- Original e tradução em área rolável; seleção ou frase atual por padrão, parágrafo opcional. Cancelar, copiar, substituir, refazer e desfazer preservados. Ao mudar idioma, o resultado anterior é descartado. Reaproveitada a sessão protegida do Gemini; sem dependências novas, sem alteração de modelo/API, motor de digitação, SDK, assinatura ou workflow.
- Validação local: 52 métodos Kotlin/JVM das regras de escrita, alternativas, transação, painel, barra e geometria, via adaptador JUnit mínimo; 26 testes Python aprovados. Sem build Android, lint, CI, APK, chamada real ao Gemini ou teste em dispositivo. Consulte docs/VALIDACAO-BETA31.md.

## 0.1.0-beta.30 — Alternativas de escrita com Gemini

- Base beta.29 (87), beta.30 (88). Melhorar solicita em uma única chamada três versões do mesmo trecho: Natural, Direta e Elaborada. A resposta usa JSON estruturado com os três campos obrigatórios, sem trocar modelo, chave ou transporte existente. Limite de geração de 16.384 tokens para alternativas e 8.192 para operações simples; cada versão respeita o limite local de 8.000 caracteres. Respostas incompletas, inválidas ou bloqueadas não são aplicadas. Versões duplicadas são exibidas uma só vez, sem inventar alternativas.
- A versão Natural é pré-selecionada; tocar em outra opção troca a prévia localmente, sem nova solicitação. Copiar e Substituir usam apenas a versão selecionada; Refazer solicita novo conjunto. Se o trecho mudar, somente a alternativa selecionada pode permanecer disponível para copiar, conforme as regras de autorização existentes. Substituição exige trecho atual compatível, autorização, resultado diferente e confirmação explícita; desfazer preservado. Corrigir, Traduzir e demais operações mantêm resposta única; idioma independente e outras ferramentas ficam para próximas versões.
- Validação local: 38 métodos Kotlin/JVM (seis novos) via adaptador JUnit mínimo e 26 testes Python aprovados. A interface Android, a integração JSON/HTTP real e o comportamento do modelo não foram executados localmente. Sem build Android, lint, CI, APK ou teste no aparelho. Consulte docs/VALIDACAO-BETA30.md.

## 0.1.0-beta.29 — Assistente Gemini reorganizado

- Base beta.28 (86), beta.29 (87). Corrigir, Melhorar e Traduzir ficam em uma fileira fixa abaixo do cabeçalho; a operação atual tem destaque e descrição de acessibilidade. Durante a solicitação, os seletores ficam desativados. Copiar, Substituir e Refazer permanecem abaixo do resultado rolável, com fonte de 13 sp e destaque para substituição. O título do resultado identifica tradução ou melhoria, e preserva as indicações de resultado anterior e ausência de alterações.
- Mantidos consentimento, escopo, configuração, idioma salvo, operações avançadas, cancelamento, edição segura e desfazer. A tradução ainda usa o idioma configurado; múltiplas alternativas e seletor independente serão tratados nas próximas etapas. Nenhuma mudança na API, sessão, motor de digitação, dependências, assinatura ou workflow.
- Validação local: 32 métodos Kotlin/JVM (3 novos) de WritingRulesTest, WritingTransactionTest e WritingPanelRulesTest, via adaptador mínimo JUnit; 26 testes Python aprovados. Sem build Android, lint, CI, APK, chamada real ao Gemini ou teste no aparelho. Consulte docs/VALIDACAO-BETA29.md.

## 0.1.0-beta.28 — Previsão contextual ampliada

- Base beta.27 (85), beta.28 (86). O contexto editorial passa de duas para até três palavras anteriores, dentro da janela existente de 96 caracteres, com 100 novas combinações (344 → 444). Consulta prioritária ao contexto de três palavras, depois duas, uma e inferência editorial anterior. Ao digitar um prefixo, procura também contextos menos específicos. Conservadas as sugestões explícitas de correção, acentos digitados, a palavra original, limite de três opções e as proteções de campo. Palavras longas não podem mais unir contextos separados artificialmente.
- Sugestões editoriais são estáticas, não estatísticas ou geradas por IA; não há nova coleta de texto, novos ajustes, dependência, acesso de rede ou mudanças no layout, toque, aprendizado pessoal ou workflow. O processamento continua no worker de sugestões. O índice mantém a inferência anterior baseada nas combinações de duas palavras. As novas previsões completam palavras, não constituem novas regras de autocorreção.
- Validação: 183 métodos Kotlin/JVM recompilados e aprovados (incluindo cinco novos), 26 testes Python aprovados. Sem Gradle/SDK Android, lint, CI, APK, teste no aparelho ou medição de latência. Consulte docs/VALIDACAO-BETA28.md.

## 0.1.0-beta.27 — Avaliação experimental do Hunspell

- Base beta.26 (84), beta.27 (85). Usuário confirmou melhora perceptível da área de toque; preservado o motor e o layout. Criados `scripts/avaliar-hunspell.py`, `scripts/test-avaliar-hunspell.py` e corpus editorial de 67 casos em `benchmarks/hunspell-ptbr.tsv` para avaliar aceitação, top-1/top-3, latência e pico de memória em computador de desenvolvimento, com biblioteca real opcional. Nenhuma dependência Android nova, nenhum asset de produção alterado e workflow idêntico.
- VERO oficial indisponível por DNS. Biblioteca nativa local 1.7 executada com fixture sintética, não comparável à base oficial. Cinco novos testes Python, 21 anteriores e 161 testes Kotlin reexecutados com JAR local existente passaram. Sem build Android, lint, CI ou medição no aparelho. Não incorporar Hunspell ou VERO até avaliar corpus real e custo. Detalhes e comando em `docs/VALIDACAO-BETA27.md`.

## 0.1.0-beta.26 — Precisão da autocorreção

- Base beta.25 (83), beta.26 (84). Adicionadas 78 correções ortográficas editoriais em `assets/lexicon/correcoes.tsv`, sem alterar o conjunto anterior. As tabelas de ortografia, acentuação e abreviações também oferecem sugestões explícitas, priorizando-as sobre completações comuns; não ampliam automaticamente os tipos de regras permitidos por cada opção. Nomes protegidos continuam como sugestões manuais; formas com correspondência no índice sem acentos e termos complementares não são substituídos pela busca aproximada. Correção aprendida não substitui municípios reconhecidos.
- Evidência aproximada separada da apresentação: somente quando as sugestões linguísticas já contêm candidato plausível no modo forte, o worker enumera alternativas de um único erro próximo, consulta contagens e guarda até dois candidatos. Competidor oculto com frequência próxima bloqueia a troca; candidato oculto mais forte também bloqueia, em vez de ser aplicado silenciosamente. Sem pesquisa fuzzy adicional na thread do IME ao finalizar palavra. Mantidos limites de frequência, proteção de campos, opções e desfazer. O worker pode fazer uma busca adicional; custo real não medido. Sem troca de motor ou dependência nova.
- Validação local: 161 métodos Kotlin/JVM selecionados, incluindo seis novos, via adaptador JUnit mínimo; fixtures sintéticas de frequência. Testes de ranking existentes usam agora um erro não cadastrado para continuar verificando a busca aproximada, em vez de uma regra explícita. 21 testes Python aprovados. Sem build Android, lint, CI ou teste em aparelho. Workflow idêntico à beta.25. Consulte `docs/VALIDACAO-BETA26.md`.

## 0.1.0-beta.25 — Pontuação inteligente

- Base beta.24 (82), beta.25 (83). Pontuação inteligente em campos de texto comum: remove até três espaços antes de vírgula, ponto, ponto e vírgula, dois-pontos, interrogação e exclamação, quando há palavra simples e cursor no fim; insere espaço antes da próxima letra quando uma vírgula foi digitada explicitamente após uma palavra simples. Dois espaços manuais consecutivos em até 700 ms após palavra simples viram ponto e espaço, com desfazer imediato por Apagar. Controles independentes em Digitação, ativos por padrão. Sem alteração em campos numéricos, pesquisa, endereço e campos protegidos; não acrescenta espaço automaticamente depois de ponto, para preservar domínios, abreviações e versões. Não altera texto à direita do cursor nem seleções; edição automática usa lote e tentativa de recuperação se a inserção falhar. As edições de pontuação reiniciam o contexto de aprendizado; o primeiro caractere após vírgula continua elegível para aprendizado. Nenhuma dependência nova ou mudança no layout, dicionários, assinatura ou workflow.
- As regras são conservadoras: palavras com pelo menos duas letras, no máximo 32, e delimitador seguro. O editor real continua responsável pela capitalização e pode rejeitar edições. Consulte `docs/VALIDACAO-BETA25.md`.

## 0.1.0-beta.24 — Área de toque ampliada e barra mais alta

- Base beta.23 (81), beta.24 (82). As margens de 2 dp em cada lateral e 3 dp em cima/baixo deixam de ser lacunas de toque entre teclas adjacentes: são recuos internos do fundo visual em células clicáveis contíguas. A altura visual padrão de 50 dp passa a ter célula de 56 dp. Mantidos os pesos das teclas, as cores, o raio visual, a altura e fonte personalizadas, as ações nativas, os toques prolongados, os acentos e o apagar contínuo. Os espaços externos e células numéricas sem caracteres continuam inertes. A divisão nativa de eventos de múltiplos dedos foi explicitada na raiz e fileiras/colunas de teclas. Não há inferência de letras vizinhas nem alteração de autocorreção.
- Barra de ferramentas: retângulos de 34 dp em vez de 28 dp; com recuos superior/inferior, 36 dp em vez de 30 dp. Margens horizontais entre atalhos incluídas em seus alvos de toque. Prévia acompanha as dimensões compartilhadas. Altura nominal padrão de 295 dp com sugestões e atalhos (antes 289), sem insets e padding externos. Ordem IA, AJUSTES, EMOJI, ÁREA, COLAR preservada.
- Validação efetiva local: 24 testes Kotlin de geometria, layout, atalhos e paleta com adaptador JUnit local (dois testes de geometria novos); 21 testes Python. Não executados Gradle Android, lint, CI, APK, teste de eventos físicos, teste visual ou medição de latência. A melhoria de toques perdidos ainda precisa ser verificada no aparelho. Nenhuma dependência nova; workflow e dicionários preservados. Consulte `docs/VALIDACAO-BETA24.md`.

## 0.1.0-beta.23 — Teclado numérico alinhado e ordem dos atalhos

- Base beta.22 (80), beta.23 (81). Campos numéricos, telefone, data e hora usam três colunas de dígitos alinhadas, com zero centralizado e coluna lateral de ações Apagar e Enter/OK, que podem ocupar duas linhas quando não há símbolos adicionais. Vírgula e ponto ficam nas extremidades da última linha nos campos decimais; preservados os caracteres autorizados pelos tipos de campo e os demais separadores. Não modifica as páginas 123/símbolos do teclado de texto nem as teclas QWERTY. Altura e fonte personalizadas permanecem.
- Ordem compartilhada pelos atalhos e prévia: IA, AJUSTES, EMOJI, ÁREA, COLAR. Em campos numéricos comuns, AJUSTES, ÁREA e COLAR; colagem rápida usa a ação nativa do editor e mantém os bloqueios de senha, campos sem aprendizado e preferências anteriores. O aplicativo de destino pode rejeitar a colagem. Sem alterações na distribuição, workflow, assinatura, dicionários, cores ou autocorreção.
- Validação local: 20 métodos Kotlin (cinco novos), compilados com adaptador JUnit local, e 21 testes Python aprovados. Não houve compilação Android, lint, CI ou teste visual/de interação em aparelho. Consulte `docs/VALIDACAO-BETA23.md`.

## 0.1.0-beta.22 — Dicionários externos ao código e carregamento em segundo plano

- Base beta.21 (79), beta.22 (80). Migradas sem alterar ordem, grafia ou prioridade as 915 entradas únicas do vocabulário complementar (920 linhas originais, incluindo duplicatas), 864 palavras da base editorial de português, 290 municípios iniciais e 225 linhas das tabelas de correções para 12 arquivos UTF-8 versionados em `app/src/main/assets/lexicon/`. Os arquivos `pt_br.tsv` e `municipios.txt` nacionais continuam gerados pelos scripts anteriores durante o CI. A organização em categorias preserva a ordem original e a distinção de nomes protegidos e palavras comuns. Regras gramaticais e contextuais permanecem no motor Kotlin. Consulte `docs/DICIONARIOS.md`.
- O trabalhador `uai-lexicon` lê as bases locais e prepara os índices uma vez por processo, em segundo plano; publica os índices somente após validar todos os arquivos obrigatórios. A carga nacional e o corpus de frequência continuam em segundo plano, com proteção contra recarga desnecessária. Não se lê arquivo de vocabulário a cada toque. Durante a carga inicial, digitação permanece disponível, mas sugestões, autocorreção, cadastro por sugestão e aprendizado de palavras ficam temporariamente suspensos. Se uma base obrigatória não puder ser carregada, esses recursos permanecem suspensos até uma carga bem-sucedida; não há fallback embutido em Kotlin. A memória de expressões e o dicionário pessoal não são apagados. Não há atualização remota de dicionários nem download durante a digitação.
- Validação real: 111 métodos Kotlin selecionados recompilados e aprovados com adaptador JUnit local; 21 testes Python aprovados. Comparação integral das listas e tabelas com a beta.21 confirma preservação de conteúdo e ordem; workflow idêntico byte a byte. Não executados Gradle/Android SDK, lint, CI, teste em aparelho ou medição de latência. Consulte `docs/VALIDACAO-BETA22.md`.

## 0.1.0-beta.21 — Vocabulário ampliado e cadastro com um toque

- Base beta.20 (78); beta.21 (79). Vocabulário editorial complementar de 915 entradas únicas por grafia sem distinguir maiúsculas, selecionadas para tecnologia, desenvolvimento, redes sociais, projetos, futebol, regionalismos, energia e uso cotidiano. Não é uma contagem das mensagens do usuário nem um corpus de frequência. Índice local ordenado com busca por prefixo a partir de dois caracteres, acentos digitados preservados e grafia canônica de marcas e siglas. Mantidas a prioridade de termos pessoais, correções explícitas aprendidas e cidades; as alternativas editoriais não são evidência de autocorreção. A correção aproximada/aprendida no delimitador não substitui nomes protegidos, preservando as regras explícitas de português. O aprendizado automático evita duplicar termos já reconhecidos nas bases complementares.
- Quando a palavra original é desconhecida, a barra pode mostrar `+ palavra`. Um toque aceita a palavra como antes (inclui espaço quando apropriado) e a registra como termo manual somente depois de o editor aceitar a alteração e de reconfirmar as permissões. O contexto precisa coincidir com o mostrado. O dicionário pessoal deve estar ativo; aprendizado automático não é necessário. A ação não aparece para termos já cadastrados ou reconhecidos, números, URLs, e-mails, campos de pesquisa/endereço/senha, campos que proíbem aprendizado ou campos do próprio aplicativo. Não há coleta adicional automática; um toque explícito também pode salvar palavra já presente em texto comum, inclusive se tiver sido colada. O limite de 500 termos e as opções existentes de exclusão permanecem. Aviso de resultado por Toast. Termos com dígitos ou pontuação não fazem parte da ampliação desta rodada. Nem todo app identifica campos sensíveis corretamente; não cadastre segredos.
- Validação local: 58 métodos Kotlin recompilados e aprovados (VocabularyLexiconTest, AutoCorrectionTest, CityLexiconTest, KeyboardLogicTest, SuggestionPipelineTest, PersonalDictionaryTest), com adaptador JUnit local, e 21 testes Python aprovados. Sem compilação Android, lint, teste de interação/toque em aparelho, CI ou APK nesta sessão. Preservados workflow byte a byte, publicação como Release normal, layout, assinatura, atualizador e demais funções. Consulte docs/VALIDACAO-BETA21.md.

## 0.1.0-beta.20 — Releases normais e diagnóstico do atualizador

- Base beta.19 (77); beta.20 (78). Por solicitação expressa, todas as versões, inclusive alpha e beta, devem ser publicadas como Release normal. Removida somente a regra automática `--prerelease` da etapa de publicação; mantidos os cinco APKs, assinatura, secrets, SDK, validações, notas curtas e gatilhos existentes. Não converter releases antigas sem autorização.
- O atualizador já aceitava releases normais e pré-releases. Agora distingue versão mais nova publicada sem APK compatível e validável de ausência de atualização, indicando a versão encontrada. Se houver outra versão compatível, continua oferecendo-a. Preservados o limite de consultas, bloqueios HTTP, nomes de arquivos, digest obrigatório, verificação do APK e ordenação de versões. A causa exata da falha de descoberta da beta.19 no aparelho ainda não foi confirmada.
- Validação local: 11 testes Kotlin de UpdateCheckPolicy (incluindo três novos) com adaptador JUnit local; 21 testes Python. Execução simulada do bloco Bash de publicação com gh substituído por stub em três versões (alpha, beta, final), confirmando cinco nomes de APK sem --prerelease ou --draft. Sem compilação Android/Gradle, lint, teste de rede real ou publicação nesta sessão. Consulte docs/VALIDACAO-BETA20.md.

## 0.1.0-beta.19 — Publicação corrigida e sugestões de municípios

- Base beta.18 (76), beta.19 (77). Logs reais do GitHub Actions nº 59: testes JVM, compilação, lint e geração dos cinco APKs aprovados; os cinco APKs tiveram assinaturas verificadas. Publicação falhou com HTTP 422 porque `CHANGELOG.md` excedia 125.000 caracteres. Workflow agora usa as notas curtas de `app/src/main/assets/alsistemas/release-notes.txt`, com verificação de versão e limite conservador de 120.000 bytes. Histórico integral preservado; não foi necessário alterar assinatura, ABI ou SDK.
- Índice separado de nomes de municípios: 290 nomes iniciais distintos, sugestões por prefixo a partir de três caracteres (palavras comuns curtas em minúsculas conservam prioridade), comparação sem acentos quando não explicitamente digitados, apresentação com capitalização oficial ou caixa alta se o prefixo estiver em caixa alta. Completamentos compostos podem ser aceitos a partir da primeira palavra. Dicionário pessoal e correções pessoais têm prioridade; os nomes não entram na lista de evidência da autocorreção, e a correção aproximada do corpus preserva nomes reconhecidos. Sem consulta de rede durante digitação, sem acesso à localização e sem Gemini.
- Novo script `scripts/preparar-municipios.py`: consulta a API pública de Localidades do IBGE durante o CI, verifica quantidade plausível, códigos distintos e cobertura das 27 UFs, normaliza e deduplica nomes, escreve `lexicon/municipios.txt` para incorporação no APK. O aplicativo carrega a base nacional fora da thread principal e conserva o índice inicial se o asset não estiver disponível. O build exige a geração da base; indisponibilidade persistente ou dados inválidos interrompem essa etapa. A consulta externa não funcionou neste ambiente (DNS/download), logo os dados nacionais reais ainda não foram obtidos nem validados. A fonte oficial não é fixada a uma revisão e pode mudar entre builds. As 290 entradas iniciais são uma lista editorial, não uma reprodução verificada integralmente da API.
- Validação local: 42 métodos Kotlin aprovados (CityLexiconTest, SuggestionPipelineTest, AutoCorrectionTest e KeyboardLogicTest), recompilados com adaptador mínimo JUnit; 21 testes Python aprovados, incluindo cinco testes novos com dados sintéticos. Sem Gradle/SDK Android local, execução de CI, lint, APK ou teste físico da beta.19. Os resultados de compilação relatados pertencem à beta.18. Consulte `docs/VALIDACAO-BETA19.md`.

## 0.1.0-beta.18 — Barra horizontal e letras maiores

- Base beta.17 (75); beta.18 (76). Barra de atalhos no topo com retângulos de 28 dp e 1 dp de padding vertical em cada lado (30 dp totais), ícones de 14 dp à esquerda e texto em maiúsculas de até 10 sp à direita. Largura proporcional aos nomes, com ajuste automático para telas estreitas, descrições acessíveis e estados pressionado/selecionado. Mantidos IA, COLAR, EMOJI, ÁREA e AJUSTES.
- Altura padrão das teclas 50 dp (antes 46); fonte padrão 24 sp (antes 21), peso médio para letras, números e pontuação principal. Ajuste independente em Aparência: 38–60 dp e 18–28 sp. Alturas explicitamente salvas permanecem; botão Restaurar tamanhos padrão redefine apenas altura e fonte. Letras/números/símbolos de um caractere podem reduzir a fonte para caber em janelas estreitas. Mantidas as cores, a posição das teclas, o espaçamento e a semântica dos atalhos.
- Barra de sugestões 35 dp (antes 37). No cenário ABC com cinco atalhos, sugestões e quatro fileiras, altura nominal do conteúdo permanece 289 dp, excluindo insets. A prévia estática em Aparência reage às preferências de altura, fonte, atalhos e sugestões; usa as dimensões e autosizing nativo, mas pode reduzir texto devido à largura menor do cartão.
- Validação local: 17 métodos Kotlin de geometria, regras de layout, estado da barra e paleta recompilados e aprovados com adaptador mínimo JUnit; 16 testes Python de distribuição aprovados. Não houve compilação Android, lint, CI, APK ou teste de interface em aparelho. Alvos dos atalhos de 28 dp são menores que os 48 dp recomendados para acessibilidade; validar conforto, rótulos em telas estreitas e escala de fontes. Autosizing pode adicionar trabalho de layout, ainda sem medição. Motor de digitação, autocorreção, aprendizado, Gemini, gestos do clipboard, vibração, som e atualizador preservados. Consulte `docs/VALIDACAO-BETA18.md`.

## 0.1.0-beta.17 — Atualizador com controle de consultas

- Base beta.16 (74), versão beta.17 (75). Repositório `drilemoz/UaiTeclado` confirmado público e ativo via conector GitHub em 02/12/2026. A captura da beta.12 mostra HTTP 403; não permite confirmar cota esgotada. A API pública permite 60 consultas/hora por IP sem autenticação; a política anterior tentava a cada dois minutos e ao retomar a Activity, além de consultas manuais.
- `UpdateCheckPolicy.kt` limita consultas automáticas a uma a cada 15 minutos e manuais a uma por minuto. O IME não realiza consultas novas. A Activity avalia a política a cada minuto enquanto aberta, sem acesso de rede se a consulta não for elegível. Estado local de última tentativa e bloqueio sobrevive a reabertura normal; mutex evita consultas simultâneas no processo. Um encerramento abrupto pode perder a última gravação assíncrona das preferências. Ao reiniciar o processo durante o intervalo, o resultado da consulta anterior não é restaurado (downloads existentes continuam sendo restaurados pelo mecanismo original).
- Trata HTTP 403/429 e demais falhas, interpreta X-RateLimit-Remaining, X-RateLimit-Reset e Retry-After (segundos ou data HTTP), respeita o maior prazo aplicável, recua progressivamente até seis horas de atraso local; um prazo maior do servidor tem precedência. 403 sem indicação explícita de cota é apresentado como recusa de acesso. Não repete consulta no bloqueio, nem manualmente. A tela mostra o horário da próxima consulta permitida e abre a página oficial de releases como alternativa manual. Não guarda tokens nem altera validação de URL, SHA-256, pacote, assinatura, ABI ou instalação.
- Validação: oito novos testes da política compilados com adaptador JUnit local, 123 métodos aprovados no conjunto executado (inclui 115 reexecutados de binários anteriores); 16 testes Python aprovados. Não houve compilação Android, lint, CI, APK, teste de rede no aparelho nem confirmação do cabeçalho da falha original. O acesso público ao endpoint não pôde ser verificado pela ferramenta web; a visibilidade do repositório foi confirmada pelo conector. Nenhuma alteração no motor de digitação. Consulte `docs/VALIDACAO-BETA17.md`.

## 0.1.0-beta.16 — Menos consultas de capitalização durante a digitação

- Base beta.15 (73); beta.16 (74). `CapitalizationRules.kt` separa a política de capitalização. Em campos de texto que solicitam maiúscula de início de palavra/frase (não de todos os caracteres), após inserção de uma letra BMP com cursor conhecido e avanço esperado de uma unidade UTF-16, o IME pode baixar Shift imediatamente sem consultar `getCursorCapsMode`. A confirmação com o editor é reagendada para 120 ms após a última letra elegível. A digitação não aguarda esse prazo. Não guarda texto adicional entre teclas.
- Espaço, pontuação, números, edição de seleção, cursor desconhecido, edição rejeitada e demais casos não elegíveis mantêm consulta ao editor quando a capitalização está ativa e a tela é ABC sem Caps Lock. Mudança real de seleção agenda confirmação; callbacks que correspondem à posição esperada não agendam outra consulta. Shift manual, troca de página, abertura de painel, ocultação e finalização do IME cancelam a confirmação pendente. Campos sensíveis, não textuais e sem capitalização solicitada não consultam o modo. Editores que transformam letras ou têm comportamento atípico podem divergir até a próxima confirmação; mudança de cursor também pode aguardar até 120 ms. Não foi medida latência de IPC real.
- Validação: seis novos métodos Kotlin recompilados e aprovados com adaptador JUnit mínimo; 112 métodos de componentes não modificados reexecutados dos binários locais das betas anteriores, total 118 aprovados. 16 testes Python aprovados. O cenário de dez letras testa a política de inferência, não o agendamento Android nem o desempenho físico. Sem Gradle/SDK Android, lint, CI, APK ou teste em aparelho. Layout, autocorreção, aprendizado, Gemini, áudio e vibração da beta.15 preservados. Consulte `docs/VALIDACAO-BETA16.md`.

## 0.1.0-beta.15 — Compatibilidade da vibração e ampliação mais leve

- Base beta.14 (72); beta.15 (73). A leitura da configuração tátil do Android não confunde valor ausente/erro com desativação explícita. Consulta agrupada em cache de até um segundo, atualizada imediatamente no teste de Ajustes. O feedback consulta a preferência atual em vez de confiar na flag antiga da tecla. Permissão VIBRATE existente preservada.
- Modo Sistema passa a ser o padrão quando não há escolha explícita, usando KEYBOARD_TAP e pulso curto como alternativa quando a API nativa rejeita a solicitação. Se a intensidade antiga era zero, a migração mantém modo Ajustável com zero. A intensidade anterior permanece armazenada; Ajustável usa pulsos de 10–24 ms com amplitude controlável ou 15–30 ms sem controle de amplitude. API 33+ usa VibrationAttributes.USAGE_TOUCH; APIs anteriores mantêm AudioAttributes. Respeita a desativação explícita do retorno tátil no Android, sem flags de bypass. O teste apresenta diagnósticos e atalho para ajustes do Android. Solicitação aceita não prova vibração física, especialmente no IME.
- Ampliação de tecla só abre após 50 ms pressionada, cancelando a tarefa ao soltar, cancelar, trocar de tecla, abrir acentos ou reconstruir/fechar o teclado. Toques curtos podem não mostrar a ampliação; inserção de caracteres não aguarda esse prazo. Layout, motor linguístico, memória, som e atualizador preservados.
- Validação local: recompilados FeedbackRules e seus sete métodos de teste com adaptador JUnit; executados junto a 105 métodos não modificados do binário JVM local da beta.14 (112 aprovados). 16 testes Python aprovados. Sem compilação Android, lint, CI, APK, medição de fluidez ou comprovação física da vibração. Consulte `docs/VALIDACAO-BETA15.md`.

## 0.1.0-beta.14 — Persistência agrupada do aprendizado pessoal

- Base beta.13 (71); beta.14 (72). A memória de palavras, pares de contexto, correções, expressões e termos aprendidos continua sendo atualizada imediatamente em RAM. A persistência automática agora usa `LearningWriteBatch.kt` e `LearningPersistence.kt`: uma janela fixa de 750 ms a partir da primeira alteração, com apenas a versão mais recente de cada memória serializada em uma única chamada `SharedPreferences.Editor.apply()`. As operações permanecem no processo do aplicativo e não envolvem rede. Os índices pessoais de contexto e dicionário passam a preparar suas tabelas de consulta sob demanda no worker, a partir de snapshots defensivos.
- As notificações da persistência automática não reiniciam a aprendizagem em andamento nem disparam nova consulta de sugestões; a digitação e a seleção já atualizam as sugestões pelo fluxo normal. Alterações manuais e preferências continuam notificando os listeners. Limpar ou excluir descarta a gravação pendente correspondente antes de atualizar o armazenamento. Desfazer uma correção aprendida publica imediatamente as alterações. Ao ocultar/finalizar o IME e no encerramento do serviço, os dados pendentes são enviados ao armazenamento. Não há garantia de persistência em caso de morte abrupta do processo: o último lote ainda não publicado pode ser perdido, e `apply()` é assíncrono. A serialização agrupada ainda ocorre na thread principal.
- Validação local efetiva: 109 métodos Kotlin em 11 classes, incluindo seis novos testes do agrupador, passaram com adaptador JUnit mínimo, além de 16 testes Python. Em um teste com 40 marcações (20 para cada uma de duas chaves), apenas duas serializações e uma publicação foram realizadas; verificadas exclusão, prazo fixo, estado mais recente, flush e identificação de notificações automáticas. Não é benchmark físico. Sem Gradle/SDK Android, lint, APK, CI ou teste em aparelho. Som, vibração, interface, Gemini e regras de autocorreção não foram alterados intencionalmente. Consulte `docs/VALIDACAO-BETA14.md`.

## 0.1.0-beta.13 — Redução de trabalho durante a digitação

- Base beta.12 (70); beta.13 (71). Revisão motivada por travamentos intermitentes relatados durante a digitação. `EditorReadCache` compartilha leituras do editor somente dentro de uma operação síncrona, invalidando antes de qualquer edição e ao encerrar lote; não mantém texto entre teclas. `TypingController` reutiliza a janela maior da memória de expressões na leitura de sugestões, com fallback para a janela curta se indisponível. Preserva verificação após a edição, autocorreção e aprendizado.
- Solicitações de sugestões são agrupadas em janela fixa de 40 ms (antes 12 ms), sem atrasar intencionalmente a inserção de caracteres; mantém invalidação de resultados obsoletos e worker existente. A primeira sugestão pode levar 28 ms a mais por esse agrupamento. `PhraseMemory.Index` organiza continuações por contexto de forma preguiçosa no worker de sugestões, reaproveitando normalização e ordenação no mesmo snapshot. Mantidos limites, frequência, prioridade por comprimento e recência em empates.
- Validação local: 89 métodos Kotlin em oito classes, incluindo quatro testes novos, passaram com adaptador JUnit mínimo e editor simulado; 16 testes Python de distribuição passaram. No teste de finalização de palavra com ambos os aprendizados, quatro leituras (três antes e uma após edição); no snapshot de expressões, três leituras. Não é benchmark de latência real. Sem Gradle/SDK Android, lint, APK, CI ou teste físico. As causas de travadas no aparelho não foram confirmadas; som/vibração e persistência do aprendizado não foram alterados. Consulte `docs/VALIDACAO-BETA13.md`.

## 0.1.0-beta.12 — Feedback ajustável e telas compactas

- Base beta.11 (69), nova beta.12 (70). Clique sintético próprio, PCM mono de 22 ms, incluído em `res/raw/key_click.wav`; SoundPool carrega uma vez por proprietário e libera no encerramento. Volume de 0–100%, respeitando modo silencioso/vibrar e o roteamento/volume do Android. A reprodução depende do carregamento assíncrono e da saída do dispositivo; não há confirmação acústica local.
- Vibração com controle de 0–100%, zero desliga o pulso, duração limitada a 5–18 ms, amplitude 25–150 (escala Android 1–255) nos motores compatíveis. Migração de leve/padrão/firme para 25/50/75%, sem apagar preferências. Respeita o interruptor global de retorno tátil e o do teclado. A intensidade física depende do aparelho, e motores sem amplitude ajustável usam duração. Testes separados de som e vibração em Ajustes. `FeedbackRules.kt`, `KeyboardFeedback.kt` e `SoundSettings.kt` separam regras, execução e UI.
- Sobre: contatos e informações em grade de três colunas, com ícones e rótulos, preservando destinos, permissões e ações; atualização das informações em ícone acessível. Cabeçalhos menores, vetores próprios para ajustes, digitação e instrução Gemini (evita ícone do app tintado como bloco sólido). Espaçamentos internos reduzidos. Memória de expressões mantém aviso sobre armazenamento local e exclusão.
- Histórico da documentação recuperado da beta.10 e combinado com o registro da beta.11. Sem alteração do motor linguístico, Gemini, posição dos atalhos, assinatura, workflow ou pacote.
- Validação local: quatro métodos Kotlin puros de `FeedbackRulesTest` passaram com adaptador JUnit mínimo; 16 testes Python de distribuição passaram. Recursos e ZIP verificados. Sem Gradle/SDK Android local, teste em aparelho, lint, APK ou novo CI. Consulte `docs/VALIDACAO-BETA12.md`.

## 0.1.0-beta.11 — compactação de telas e controle de feedback

### Ajustes principais
- compactação das telas de **Dicionário pessoal**, **Privacidade**, **Sons e vibração** e **Sobre**;
- correção da duplicação do bloco **Memória de expressões** no Dicionário pessoal;
- inclusão de **controle de volume** do som das teclas;
- inclusão de **níveis de vibração**: leve, padrão e firme;
- inclusão do botão **Testar resposta** para validar som e vibração nas configurações;
- reforço do clique sonoro com carregamento explícito dos efeitos de som do sistema;
- pequenos ajustes de rótulos e organização da tela **Sobre**.

### Validação executada nesta entrega
- `python3 -B scripts/test-auditar-vero.py` → **3 testes OK**.
- `python3 -B scripts/test-preparar-apks.py` → **13 testes OK**.

### Não validado localmente nesta entrega
- compilação Android/Gradle;
- testes Kotlin/JVM;
- lint Android;
- geração de APK;
- GitHub Actions.

Consulte também `docs/VALIDACAO-BETA11.md` e `CONTINUIDADE.md`.

## 0.1.0-beta.10 — Correção da regressão de testes do clipboard

- Base beta.9 (67), nova beta.10 (68). O log fornecido do GitHub Actions nº 50 confirma compilação Debug Kotlin/Java e testes unitários com bibliotecas reais: 298 executados, 297 aprovados e um reprovado em `ClipboardSwipeRulesTest.horizontalBothDirectionsAndThreshold`, linha 18. A expectativa antiga exigia exclusão em ambas as direções, contrariando o novo gesto de fixar/desafixar à direita da beta.8. A assinatura, lint e geração dos APKs não chegaram a executar.
- Mantidas as ações: arraste à direita fixa/desafixa, à esquerda exclui; movimentos insuficientes ou verticais não acionam comandos. A enumeração usa nomes explícitos `TOGGLE_PIN` e `DELETE`; removido o helper antigo `deletes` sem uso em produção. Os quatro testes anteriores foram substituídos/expandidos para seis, verificando ambas as ações, limites, mudança de direção e rolagem. Fixar revalida painel ativo, vínculo à janela e histórico habilitado; texto do gesto usa contraste escuro no fundo claro. Prévia em Ajustes volta a mostrar a barra superior, conforme IME desde beta.8. Nenhuma mudança no motor de autocorreção, aprendizado, Gemini, assinatura ou atualização.
- Validação efetiva local: 291 métodos Kotlin/JVM aprovados, usando adaptador JUnit local e editor simulado; nove métodos que requerem as bibliotecas reais não foram executados. 16 testes Python aprovados. Não houve Gradle/SDK Android local, lint, teste visual, APK ou novo CI. O número esperado de testes do próximo CI é 300 (298 + 2), não um resultado confirmado. Consulte `docs/VALIDACAO-BETA10.md`.
- Restaurado o histórico dos documentos até beta.7, sobrescrito nas versões beta.8 e beta.9, com registro das alterações dessas versões. ZIP completo com os arquivos do projeto diretamente na raiz; workflow único, SDK 36/minSdk 26, cinco APKs, quatro Secrets, applicationId `com.alsistemas.uaiteclado` e prefixo singular mantidos. (Registro histórico; identificadores substituídos na beta.37.)

## 0.1.0-beta.9 — Polimento de ajustes

- Base beta.8, código 66; beta.9, código 67. Cabeçalhos das telas de Aparência, Digitação, Sons e vibração e Privacidade refinados; simplificado helper de ícone Compose. Script do dicionário com mensagem controlada em falha de rede, sem relaxar verificação do hash. 16 testes Python aprovados; download local falhou por DNS. Sem Gradle local. Consulte `docs/VALIDACAO-BETA9.md`.

## 0.1.0-beta.8 — Ajustes, IA e gestos do clipboard

- Base beta.7, código 65; beta.8, código 66. Ajustes com ícones e descrições, Gemini com seções e captura de tela liberada, mantendo chave mascarada por padrão. Privacidade organizada em tópicos. Atalhos compactos acima das teclas; fixar/desafixar à direita e excluir à esquerda, com acessibilidade e indicador de item fixado. Memória de expressões passou a ser exibida no Dicionário pessoal. Sem validação Gradle local. Consulte `docs/VALIDACAO-BETA8.md`.

## 0.1.0-beta.7 — Memória de expressões recorrentes

- Base real: ZIP beta.6, código 64; beta.7, código 65. Implementada memória independente, opcional e desligada por padrão, em Ajustes > Dicionário pessoal > Memória de expressões. Não requer Gemini nem frequência pessoal ativa. Preservada a identidade técnica singular da beta.6.
- Registra sequências de três a oito tokens digitados pelo próprio teclado, verificadas no editor, até 600 registros (inclusive pendentes) com contagens limitadas a 30 e descarte por uso recente. A partir de três ocorrências, usa de duas a cinco palavras anteriores para oferecer de uma a três palavras seguintes, priorizando contexto mais longo, frequência, extensão e recência. Aceita palavras fora do dicionário e números ASCII de um a três dígitos, sem exigir conhecimento linguístico. Mantém maiúsculas/minúsculas do registro mais recente. Aceitação é explícita e revalida prefixo e contexto; não altera autocorreção. Sugestões compostas podem ocupar duas linhas sem alterar a altura da barra. No layout numérico, a barra continua oculta; retornar a ABC permite consultar sugestões em campos textuais comuns.
- O estado de aprendizagem é separado da frequência antiga. Verifica o trecho antes e depois do commit; correções automáticas de uma palavra podem ser aprendidas apenas se a substituição for confirmada e corresponder ao trecho digitado. Colagens, sugestões aceitas, substituições Gemini, exclusão, troca de editor e cursor interrompem a sequência; não captura retrospectivamente texto existente. Espaço, quebra de linha, interrogação/exclamação e ação Enter elegível podem concluir a palavra. Ponto, vírgula e outros caracteres estruturados interrompem; a última palavra antes de ponto pode não ser aprendida. Ações do editor recusadas não contam. Editores com leitura atrasada ou seleção indisponível podem limitar aprendizagem.
- Privacidade: memória desligada por padrão; bloqueada em pesquisas, endereços, senhas sinalizadas, campos que impedem ferramentas linguísticas e no próprio aplicativo. Filtra formas estruturadas, números longos e palavras indicativas de segredos, mas não detecta todos os dados sensíveis. Persiste palavras reais e contagens em SharedPreferences privado sem criptografia adicional, não envia à rede. Consultar registros, excluir uma sequência e suas subsequências/supersequências registradas, ou limpar toda a memória separadamente. Desligar pausa sem apagar. Não guardar informações privadas em campos comuns. Contagens podem incluir sequências sobrepostas da mesma frase; não equivalem ao número de frases distintas.
- Validação: 289 métodos Kotlin/JVM aprovados (9 novos; compilação Kotlin local, adaptador JUnit), incluindo reprodução da frase do usuário, prefixo numérico, inserção explícita, limites, persistência, exclusão, bloqueios, acentuação confirmada e rejeição de contexto obsoleto. 16 testes Python aprovados. Nove métodos de bibliotecas reais fora da suíte local. Sem SDK/Gradle local, compilação Android, lint, CI, APK, teste real de editor Android/Gemini, persistência Android ou medição de latência. Os testes da barra e dos ajustes são apenas inspeção estática. Consulte docs/VALIDACAO-BETA7.md. Próxima etapa: validar digitação real no ChatGPT e estabilidade do recurso opcional antes de ampliar o escopo.
- Preservados layout/cores/posição dos atalhos/vibração, SDK 36/minSdk 26, cinco APKs, assinatura permanente, Secrets, workflow, applicationId `com.alsistemas.uaiteclado`, prefixo `UaiTeclado-v`, AL Sistemas Core e endereço institucional. Sem novas dependências ou permissões. (Registro histórico; identificadores substituídos na beta.37.)

## 0.1.0-beta.6 — Identidade técnica integral no singular

- Base: ZIP beta.5, código 63. A pedido do usuário, alterados applicationId e namespace para `com.alsistemas.uaiteclado`, pacotes e diretórios Kotlin de produção e testes, imports, identificação do IME, configuração Core, benchmark, prefixos de APK, atualizador, empacotamento e nomes técnicos do workflow. O aplicativo agora constitui uma nova identidade Android, sem atualização direta ou migração automática dos dados da instalação anterior. Repositório `drilemoz/UaiTeclado` e endereço institucional preservados. (Registro histórico; identificadores substituídos na beta.37.)
- Cinco APKs com prefixo `UaiTeclado-v`, incluindo universal sem sufixo. As proteções de pacote, versão, assinatura e digest continuam ativas. Chave permanente e quatro Secrets existentes permanecem válidos; nome do arquivo temporário e padrão de alias para novas chaves usam o singular. Não gerar outra chave nem alterar o Secret KEY_ALIAS existente. Não foram alterados Secrets remotos.
- SDK 36, minSdk 26, interface, motor linguístico, Gemini, clipboard e demais funcionalidades preservados. Versão beta.6, código 64. O upload ao repositório deve substituir a árvore de fontes, removendo os antigos diretórios de pacote; não apenas acrescentar os novos.
- Validação: 16 testes Python aprovados, incluindo cinco nomes de APK sintéticos. Verificações estáticas de identidade, XML/JSON, sintaxe Bash e integridade ZIP. Não houve compilação Android, lint, CI, APK real, instalação ou teste em aparelho. Consulte `docs/VALIDACAO-BETA6.md`.

## 0.1.0-beta.5 — Identidade oficial Uai Teclado

- Base real: ZIP-fonte histórico da versão 0.1.0-beta.4 (nome legado), código 62. Nome público oficial no singular: Uai Teclado. O recurso `app_name` alimenta a identificação do aplicativo e do IME no Android, a tela inicial, a seleção do teclado e, indiretamente, a seção Sobre e os diálogos do AL Sistemas Core. O título do release, o projeto Gradle, o User-Agent e a tag de diagnóstico também usam o singular.
- Compatibilidade: `applicationId`, namespace, classe do IME, alias e assinatura permanente, quatro Secrets, cinco variantes, repositório e endereço institucional preservados. O prefixo plural histórico dos APKs permanece deliberadamente, pois atualizadores instalados procuram exatamente esses nomes. Mantidos também os nomes técnicos da chave, do grupo de concorrência do workflow e referências históricas a arquivos reais. O ZIP fonte desta entrega usa o singular. Nenhuma migração de pacote ou geração de chave.
- Sem alteração na interface do teclado, posições dos atalhos, vibração, correção, aprendizado, Gemini ou clipboard; sem novas dependências. Versão 0.1.0-beta.5, versionCode 63.
- Validação local: 16 testes Python existentes e verificações estáticas de identidade, recursos, compatibilidade e ZIP. Sem compilação Android/Gradle, lint, CI, testes em aparelho ou execução da suíte Kotlin nesta rodada. Veja `docs/VALIDACAO-BETA5.md`.

## 0.1.0-beta.4 — Correção do layout dos atalhos e rótulos curtos

- Base real: ZIP beta.3, código 61; beta.4, código 62. Correção de regressão visual introduzida na beta.3: a barra de atalhos volta para a posição inferior, abaixo das teclas, preservando o visual claro já ajustado nas betas recentes. O pedido do usuário era alterar essencialmente a cor/estilo, não mudar a posição dos ícones, por isso a barra inferior foi restaurada no IME real e na prévia de Ajustes.
- Os atalhos agora exibem rótulos pequenos sob cada ícone para reduzir a ambiguidade visual entre ações parecidas. Ordem restaurada: `IA`, `Colar`, `Emoji`, `Área`, `Ajustes`. O rótulo da engrenagem usa explicitamente “Ajustes” para ficar mais curto. A diferenciação entre `Colar` e `Área de transferência` deixa de depender apenas do desenho do ícone. Não houve inclusão de novos atalhos nem retorno do globo.
- Refatoração concentrada na renderização da toolbar. `KeyboardToolbar.kt` passa a construir cada item como coluna com ícone + texto; `SettingsComponents.kt` atualiza a prévia para espelhar o layout corrigido; `UaiImeService.kt` volta a renderizar a toolbar após as teclas, não acima delas. Nenhuma alteração intencional no motor linguístico, Gemini, clipboard histórico, privacidade, feedback tátil, atualizador, assinatura, applicationId, SDK 36/minSdk 26, cinco variantes, Secrets ou endereço institucional.
- Validação efetivamente executada nesta rodada: 16 testes Python aprovados (`test-auditar-vero.py` e `test-preparar-apks.py`) e 4 testes Kotlin/JVM puros aprovados (`KeyboardPaletteTest` e `KeyboardToolbarStateTest`) com runner local mínimo. Não houve build Android/Gradle, lint, teste em aparelho, captura visual do IME real, CI desta versão ou teste Gemini. Consulte `docs/VALIDACAO-BETA4.md`.
- Esta entrega segue como candidata à homologação. O foco da próxima rodada deve ser exclusivamente o ajuste fino do layout após teste real no aparelho, sem ampliar escopo.

## 0.1.0-beta.3 — Ergonomia, barra superior e feedback leve

- Base real: ZIP beta.2, código 60; beta.3, código 61. A barra de ferramentas agora aparece acima das teclas e sugestões no IME real, como na referência e na prévia. Mantidos Gemini, Colar, Emojis, histórico e Ajustes, sem globo. Ícones distribuídos proporcionalmente, inclusive na prévia. Não foram introduzidos microfone, atalhos de números por toque prolongado ou novos serviços.
- Base clara azul-acinzentada, teclas brancas, teclas especiais em azul suave, inclusive o ponto. Margens horizontais por tecla de 4 para 2 dp, verticais de 4 para 3 dp; raio de 12 para 8 dp, sem elevação das teclas e com cor discreta ao pressionar. Altura configurada preservada. Barra de ferramentas de 58 para 48 dp nominais. Área útil das teclas aumenta horizontalmente no mesmo espaço; não houve medição de precisão nem conforto em aparelho.
- `KeyboardGeometry.kt` reúne dimensões do teclado e da prévia e calcula a altura de substituição dos painéis Gemini/clipboard em pixels a partir das mesmas margens das teclas. Ajuste da prévia é ilustrativo, não reprodução pixel a pixel.
- `KeyboardFeedback.kt` deixa de chamar diretamente o vibrador (EFFECT_TICK/one-shot) e usa `View.performHapticFeedback(CLOCK_TICK)` sem flags que ignorem preferências. A intensidade e duração efetivas dependem do Android/fabricante. O som automático das teclas e opções de acento foi desativado; o som opcional segue a preferência existente. O toque prolongado de acentos usa apenas a resposta nativa de long press (se habilitada), evitando a chamada tátil explícita duplicada; escolher o acento gera a resposta opcional usual. Preferência de vibração respeitada nas teclas ao renderizar. Permissão VIBRATE histórica mantida, sem novas permissões.
- Validação local: 280 métodos Kotlin/JVM aprovados (adaptador local JUnit por reflexão, 3 novos em `KeyboardGeometryTest`), 16 testes Python aprovados. Excluídos nove métodos dependentes de JSON/SymSpellKt reais. Commit beta.2 `6470ccadbf5d924ac117323fc68ceebea287edfe` confirmado no GitHub, consulta de status vazia; não confirma build. Sem Gradle/SDK Android local, build, lint, APK, teste visual, vibração medida, Gemini real ou CI desta versão. Consulte `docs/VALIDACAO-BETA3.md`.
- Sem alteração no motor linguístico, privacidade, Gemini, assinatura, applicationId, Secrets, SDK 36/minSdk 26, workflow, cinco variantes de APK e endereço institucional. Próxima versão somente após teste do layout e feedback no aparelho, correção de regressões e confirmação do CI.

## 0.1.0-beta.2 — Visual mais próximo do exemplo e vibração mais suave

- Base real: ZIP beta.1 (versionCode 59); beta.2, código 60. O teclado deixa o branco puro excessivo e passa a usar um visual claro mais próximo do exemplo enviado: base cinza-clara suave, teclas brancas, teclas especiais azuladas, toolbar superior discreta e painéis claros consistentes. O objetivo foi aproximar do estilo visual pedido sem copiar layout ou identidade de outro teclado. A prévia em Ajustes foi alinhada ao novo visual.
- O haptics foi revisado. A resposta padrão por tecla deixou de depender apenas de `performHapticFeedback(KEYBOARD_TAP)` e passa a priorizar um toque curto/leve via `VibrationEffect` (`EFFECT_TICK` quando disponível; fallback curto em APIs menores), preservando a opção de vibração e respeitando a indisponibilidade do vibrador. O som continua opcional e teve volume reduzido para acompanhar a sensação mais suave.
- Refatoração pontual: novo `KeyboardFeedback.kt` centraliza vibração/som; `KeyboardPalette.kt` foi expandido para descrever melhor as superfícies do teclado; `UaiImeService` fica menor no quesito feedback direto. Não houve mudança intencional no motor offline, Gemini, clipboard, atualização, assinatura, applicationId, SDK 36/minSdk 26, cinco variantes, Secrets ou endereço institucional.
- Validação efetivamente executada nesta rodada: 16 testes Python aprovados (`test-auditar-vero.py` e `test-preparar-apks.py`) e 4 testes Kotlin/JVM puros aprovados (`KeyboardPaletteTest` e `KeyboardToolbarStateTest`) por runner local com stubs mínimos de JUnit. Não houve build Android/Gradle, lint, teste em aparelho, validação de sensação real da vibração, chamada Gemini ou benchmark. Consulte `docs/VALIDACAO-BETA2.md`.
- Esta entrega continua candidata à homologação, não uma estável validada. A próxima rodada deve priorizar apenas correções de uso real encontradas em aparelho, principalmente aparência em diferentes telas e percepção da vibração.

## 0.1.0-beta.1 — Primeira beta candidata à homologação

- Base real: ZIP alpha.58 (versionCode 58); beta.1, código 59. Fundo, teclas e superfícies do teclado permanecem brancos, independentemente do tema interno do aplicativo. Separadores da barra de sugestões usam a cor de borda em vez de branco sobre branco; confirmação de exclusão do clipboard usa vermelho escuro sobre branco. Removida a lógica de tema escuro obsoleta do IME e da prévia. Ações de destaque e avisos continuam usando cores funcionais.
- Barra inferior sem globo, com distribuição proporcional entre atalhos visíveis, sem espaço fixo reservado à esquerda. Gemini, Colar, Emojis, Histórico e Ajustes mantêm a ordem e as regras de disponibilidade. Prévia usa a mesma ordem e distribuição proporcional. O XML do IME não declara mais suporte à troca direta para o próximo teclado; o seletor de teclado controlado pelo Android continua disponível conforme o sistema. O vetor antigo sem referências foi conservado no fonte para evitar depender da exclusão de arquivos pelo importador.
- `SuggestionPipeline.kt` concentra os dados imutáveis da consulta e montagem/ranking de sugestões anteriormente no serviço principal. O caminho linguístico usado pela autocorreção permanece separado da personalização; não há alteração intencional de ranking, aprendizado, consentimento ou transações Gemini. Serviço IME de 505 para 489 linhas. Sem dependência ou permissão nova. Mantidos SDK 36, minSdk 26, applicationId, assinatura, quatro Secrets, workflow único, cinco APKs e endereço institucional.
- Validação efetiva: 277 métodos Kotlin/JVM aprovados (adaptador local JUnit, 269 da alpha.57 + 4 da alpha.58 + 4 novos), 16 testes Python aprovados; nove métodos dependentes de JSON/SymSpellKt reais não executados. XML/JSON, YAML, sintaxe Bash do workflow e comparação do ZIP verificados. Commit alpha.58 `253748375b8315e465342934cd0bf2542d16f4d7` encontrado no GitHub, consulta de status sem registros: não confirma build. Sem SDK/Gradle, lint, APK, teste Android, chamada Gemini ou benchmark. Consulte `docs/VALIDACAO-BETA1.md`.
- Esta entrega usa a numeração beta solicitada para testes, não constitui homologação nem lançamento público validado. Antes de distribuir, executar o CI, testar atualização assinada da alpha.58, interface e editores reais. Próxima rodada beta.2 exclusivamente corretiva se necessário.

## Alpha.58 — Teclado branco, sem globo e refatoração pré-beta

- Base real: ZIP alpha.57, versionCode 57; nova alpha.58, código 58. O teclado passa a usar aparência fixa branca: fundo, teclas comuns, teclas especiais, pop-ups de toque e barra inferior compartilham a mesma paleta clara, com borda discreta para manter separação visual. O ajuste de tema continua existindo apenas para as telas internas do aplicativo; a prévia em Ajustes foi alinhada ao visual branco do teclado.
- O botão de globo para troca de idioma deixou de existir na barra inferior. A opção correspondente foi removida dos ajustes e da prévia. A troca de teclado permanece sob controle do Android (seletor do sistema), sem atalho próprio dentro do Uai. IA, colagem rápida, emojis, clipboard e engrenagem permanecem configuráveis.
- Refatoração preparatória para beta: nova `KeyboardPalette.kt` centraliza a paleta visual branca e elimina duplicação entre teclado real e prévia Compose; nova `KeyboardToolbarState.kt` reduz o acoplamento entre `UaiImeService` e `KeyboardToolbar`. Não houve mudança intencional no motor offline de correção/aprendizado, no Gemini, no histórico de área de transferência, no atualizador, na assinatura, no applicationId, no SDK 36, nas cinco variantes de APK ou no Core.
- Validação local desta rodada: 16 testes Python aprovados (`test-auditar-vero.py` e `test-preparar-apks.py`) e 4 testes Kotlin/JVM novos aprovados para os componentes puros `KeyboardPalette` e `KeyboardToolbarState`. Não houve build Android/Gradle, lint, teste em aparelho, renderização real no IME, CI desta versão ou chamada Gemini. Consulte `docs/VALIDACAO-ALPHA58.md`. Beta.1 continua condicionado à homologação manual em aparelho.

## Alpha.57 — Concordância e acentuação contextual

- Base real: ZIP alpha.56, versionCode 56; alpha.57, código 57. Concordância verbal ampliada para a expressão «a gente» no início visível de frase, com alguns advérbios intermediários. Correção de formas de primeira pessoa do plural após sujeito singular explícito (por exemplo, «você precisamos» → «você precisa»). «Eu estao», «ela estao» e «nós estao» recebem a concordância adequada. Regras de concordância permanecem restritas aos modos equilibrado/forte e à opção de ortografia; a opção de acentos continua respeitada.
- Acentuação de «que» → «quê» ao terminar pergunta com «?», depois de «por», «para», «pra» ou «o», sem texto não branco à direita. Preserva «por que» ao digitar espaço. Funciona também no modo seguro com acentos ligados. Não reescreve palavras anteriores nem usa rede; regras de lista fechada, não análise gramatical geral.
- Reconhecimento de «a gente» conservador: exige começo visível ou pontuação seguida de espaço/quebra de linha, rejeita início truncado e não infere sujeito a partir de «com a gente»/«eu e a gente». Mantidos limites do editor, dicionário pessoal e desfazer; frases ambíguas, citações e formas coloquiais ainda podem exigir correção manual ou desativação da concordância.
- Testes locais: 269 métodos Kotlin/JVM aprovados (6 novos, adaptador JUnit por reflexão), 16 testes Python aprovados; 9 métodos dependentes de bibliotecas reais não executados. Sem Gradle/SDK, build Android, lint, CI confirmado desta versão, teste em aparelho, Gemini real ou benchmark. Commits alpha.52–56 encontrados no GitHub, mas execução dos workflows não confirmada nesta rodada. Consulte `docs/VALIDACAO-ALPHA57.md`. Beta.1 somente após homologação, versionCode >=58.

## Alpha.56 — Colagem rápida e precisão ortográfica

- Base real: alpha.55 (código 55), nova alpha.56 (código 56). Atalho Colar conteúdo atual imediatamente após Gemini, antes de Emojis. Reutiliza ícone `ic_clip_paste`, mantém a altura da barra e a opção de área de transferência existente; funciona sem histórico e sem configuração Gemini. Prévia dos ajustes atualizada. O atalho aparece em campos textuais não privados; a ação revalida editor ativo, janela, visibilidade, privacidade e configuração. O painel original permanece disponível.
- `TypingController.pasteCurrent` e `UaiImeService.pasteCurrent` compartilham uma única solicitação nativa `performContextMenuAction(android.R.id.paste)` entre painel e atalho. Sem leitura explícita do clipboard pelo atalho, sem fallback para histórico, sem envio Gemini, sem tentativas automáticas de repetição. Limpa estado de aprendizado, cursor e desfazer da autocorreção antes/depois; invalida sugestões antigas. Se houver painel Gemini ou clipboard aberto, fecha-o e retorna ao teclado; a revisão/desfazer Gemini pendente é descartada. O editor hospedeiro controla colagem, seleção, formatos e resultado; retorno true não comprova inserção. Em rejeição explícita ou exceção, exibe aviso; clipboard vazio pode não produzir alteração mesmo com true. O histórico opcional mantém sua política anterior e não é necessário para a ação. Não há mudança de permissões.
- Seis regras ortográficas explícitas: ortogarfia, dicionairo, trasnferencia, apredizado, sugestoess, confgiuração. Respeitam os níveis/opções e proteções existentes. Sem alegação de ganho de precisão ou desempenho, sem novo modelo de linguagem ou mudanças no ranking.
- Testes locais: 263 métodos Kotlin/JVM aprovados (4 novos; adaptador JUnit por reflexão), 16 testes Python aprovados; 9 métodos dependentes de bibliotecas reais não executados. Sem Gradle/SDK, build Android, lint, CI desta versão, teste no aparelho, Gemini real ou benchmark. Consulte `docs/VALIDACAO-ALPHA56.md`. Beta.1 requer homologação e versionCode >=57.

## Alpha.55 — Precisão ortográfica offline

- Base: ZIP alpha.54, versionCode 54. Nova alpha.55, código 55. Precisão da busca de uma edição: letras duplicadas ou ausentes em uma repetição recebem a mesma penalidade de uma troca entre teclas próximas ou transposição; frequência continua determinante. Conjunto de candidatos e busca de duas edições (incluindo SymSpellKt) preservados.
- Autocorreção aproximada: preservar grafias exatas presentes no dicionário também no modo forte, mesmo com frequência baixa; erros cadastrados explicitamente e regras contextuais/gramaticais continuam ativos. Bloquear a escolha automática quando houver outra grafia com a mesma forma sem acentos, mesmo se omitida da barra. Manter limites de frequência, evidência previamente calculada, proteção de prefixo, configurações e aprendizagem.
- Decisão conservadora: possíveis erros presentes no corpus passam a depender mais de escolha manual quando não há regra explícita. A geometria QWERTY existente é aproximada e não registra coordenadas; não há novo modelo de toque, alteração de layout, nova coleta ou ganho de precisão medido em aparelho.
- Testes locais: 259 métodos Kotlin/JVM aprovados (7 novos; adaptador JUnit por reflexão), 16 testes Python aprovados; 9 métodos dependentes de bibliotecas reais não executados. Sem Gradle/SDK, build Android, lint, CI desta versão, teste real Gemini/aparelho ou benchmark. Consulte `docs/VALIDACAO-ALPHA55.md`. Beta.1 requer homologação e versionCode >=56.

## Alpha.54 — Aprendizado contextual offline

- Base: ZIP alpha.53, versionCode 53. Nova alpha.54, código 54. Aprendizado contextual opcional, com consentimento separado e dependente da frequência ativa, desligado por padrão.
- `PersonalContext.kt`: até 200 pares de palavras conhecidas consecutivas, contagem limitada a 30, previsão a partir de três ocorrências. Persistência privada local, sem histórico de frases completas, horários, apps ou rede. Limpar aprendizado remove também os pares; desligar pausa o uso e a coleta. Os pares contêm palavras reais e podem revelar hábitos; não são criptografados separadamente.
- `TypingController` verifica dois tokens digitados pelo próprio teclado, consecutivos, com espaço confirmado e contexto anterior correspondente. Interrompe sequência por colagem, exclusão, seleção/mudança de cursor, troca de editor, pontuação, autocorreção, sugestões aceitas ou desativação. Não aprende palavras escolhidas na barra nesta fase contextual. Somente campos comuns elegíveis à frequência; pesquisa, senha, endereço e bloqueios preservados. Apps que não sinalizam dados sensíveis permanecem uma limitação.
- Sugestões: prevê próxima palavra e oferece conclusões compatíveis com prefixo, preservando palavra digitada, correções linguísticas e dicionário pessoal. Não usa pares na decisão de autocorreção. Consulta índice imutável no worker existente; sem dependência nova, medição de desempenho ou alegação de ganhos.
- Testes: 252 métodos Kotlin/JVM locais aprovados (7 novos; adaptador JUnit local); 16 testes Python aprovados. 9 métodos dependentes de bibliotecas reais não executados. Sem SDK/Gradle, build Android, lint, CI confirmado desta versão, teste em aparelho ou Gemini real. Consulte `docs/VALIDACAO-ALPHA54.md`. Beta.1 somente após homologação, versionCode >=55.

## Alpha.53 — Sugestões em pesquisas e aprendizado imediato

- Base real: ZIP alpha.52, versionCode 52; nova alpha.53, código 53. Sem novas dependências, permissões, modelos ou serviços externos.
- `EditorLanguagePolicy` separa texto comum, pesquisa/filtro, endereços e bloqueios; `KeyboardEditorLayout` traduz os sinalizadores Android. Campos textuais normais com IME_ACTION_SEARCH e campos TYPE_TEXT_VARIATION_FILTER recebem sugestões manuais por prefixo não vazio se o editor permitir. Não prevê próxima palavra, não usa vocabulário pessoal, não aprende, não autocorrige e não ativa Gemini nesses campos. Campos de pesquisa antes classificados como texto comum passam a ter esse comportamento. A aceitação permanece explícita e revalida o prefixo no editor. Preservados bloqueios NO_SUGGESTIONS, AUTO_COMPLETE, senhas, NO_PERSONALIZED_LEARNING, tipos não textuais e variações desconhecidas. A captura de tela recebida mostra ausência da barra e botão buscar, mas não revela os flags reais; não há garantia de que o campo específico passe a exibi-la.
- Aprendizado opcional da alpha.52: uma escolha elegível já prioriza o par como alternativa manual na próxima digitação idêntica. Três escolhas continuam necessárias para a substituição automática aprendida (equilibrado/forte); o ranking linguístico usado pela autocorreção permanece separado. Revalida origem/destino conhecidos, mantém palavra original e prioridade do dicionário pessoal, respeita as duas opções existentes e não aumenta a capacidade de armazenamento. Sem aprendizado em buscas.
- 245 métodos Kotlin/JVM locais aprovados (7 novos, adaptador JUnit), 16 testes Python aprovados. XML/JSON/YAML verificados; nenhum arquivo anterior removido. Commits alpha.51 `b4dfe6d` e alpha.52 `0763a41` encontrados no GitHub; consulta de status combinada sem registros, não confirma CI. Sem compilação Android/Gradle, lint, APK, teste real no ChatGPT ou desempenho medido. Consulte docs/VALIDACAO-ALPHA53.md. Beta.1 deve usar código 54 ou superior após homologação.

## Alpha.52 — Aprendizado adaptativo offline

- Base: alpha.51, versionCode 51. Nova alpha.52, código 52. Sem mudanças no Gemini, layout do teclado, atualizador, Core, SDK, assinatura ou workflow.
- A frequência opcional agora aprende também palavras conhecidas escolhidas explicitamente após digitação verificada pelo estado do editor. Não aprende automaticamente palavras corrigidas, texto colado ou previsões sem prefixo digitado.
- Nova opção separada, desativada por padrão: Aprender correções recorrentes (requer frequência ativa). Três escolhas do mesmo par erro/correção permitem aplicar a alternativa nos modos equilibrado/forte, ao concluir uma palavra. Não se aplica no modo seguro. A origem deve ser desconhecida, minúscula ASCII de 4 a 20 caracteres; destino conhecido, uma única edição próxima, sem simples conclusão de prefixo nem acentuação isolada. Regras linguísticas e proteção do dicionário pessoal continuam prioritárias. Evidência conflitante reinicia a contagem; desfazer com apagar invalida o par quando a restauração do original é bem-sucedida. O desfazer não desativa regras fixas do motor.
- Até 100 pares locais (inclusive pendentes), sem frases, horários, identificadores de apps ou envio à rede. Contagem máxima 3, armazenamento local em preferências já existentes, validação ao restaurar e usar. A limpeza apaga frequência e pares; desativar pausa o recurso sem apagar. Novas instalações e usuários que já usavam frequência precisam habilitar explicitamente a nova opção. Campos privados, proibidos para aprendizado e endereços não são elegíveis. Como antes, apps podem não sinalizar campos sensíveis.
- Seis novos erros frequentes: mehorias, implrmente, melhrar, corecao, aprendziado, inteligetne. Sem pesquisa pesada na thread de UI ou novas dependências. Não há medição de desempenho.
- Validação local: 238 métodos Kotlin/JVM aprovados (adaptador JUnit, 8 novos), 16 testes Python aprovados. Sem SDK/Gradle, APK, CI desta versão, testes Android ou medições. Consulte docs/VALIDACAO-ALPHA52.md para testes e pendências. A primeira beta deverá ter versionCode 53 ou superior, após confirmação de CI e homologação em aparelho.

## Alpha.51 — Transição para beta

- Base real: ZIP alpha.50, versionCode 50. O GitHub Actions nº 38 (commit `3855def`, 02/12/2026, 3m05s) concluiu com sucesso; a consulta do job `143194085831` confirmou as etapas de testes Python, testes JVM reais, preparação da assinatura, lint/assembleRelease, validação e publicação. Release alpha.50 publicado. A falha de lint da alpha.47 não bloqueia mais essa versão. Não foi executado CI da alpha.51; Gradle 8.13 permanece por compatibilidade com AGP e configurações atuais, apesar do aviso de versão antiga no GitHub.
- `ReleaseVersion.kt` centraliza formato e ordenação compartilhados pelo atualizador e pelo Core: mesma base alpha < beta < final; componentes de 1–4 dígitos e sequência de 1–6 dígitos; ordinal interno não é o versionCode Android. O Core reconhece limites de comunicados e notas beta. `KeyboardLogic.isNewer` preserva sua API; `Updates` usa a mesma validação em descoberta, URL e abertura do release. Mantida a política de consultar pré-releases (alpha/beta), sem criar seleção de canais nesta rodada. A transição alpha.51 → beta.1 deve usar versionCode 52 ou maior; nenhuma beta publicada aqui.
- `scripts/preparar-apks.py` valida formato, código positivo até 2.100.000.000 e metadados de cinco variantes; workflow único aceita beta e publica alpha/beta como pré-release. Preservados nomes de APK, tamanho/digest, verificação de pacote/versão/certificado e instalação confirmada pelo Android. SDK 36/minSdk 26, applicationId, quatro Secrets, assinatura permanente e endereço institucional inalterados.
- Gemini: `WritingTransaction` permite uma única releitura adicional se o primeiro snapshot após seleção/commit for exatamente o estado anterior conhecido. Continua exigindo snapshot integral e não repete seleção/commit para contornar falha. `WritingRules` trata U+FFFC como fronteira de frase/parágrafo, recusa seleção que contenha esse marcador de objeto e impede substituição que o remova ou introduza. Isso não comprova como ChatGPT representa seus anexos. `WritingSession` conserva resultado exclusivamente para cópia se a revisão concluída perdeu o alvo mas a sessão continua autorizada; evita retenção/cópia após revogação e bloqueia edição incompatível. Interface compacta e fluxo de consentimento mantidos. Não houve teste real de integração Android/Gemini/ChatGPT.
- Motor ortográfico offline, regras de autocorreção, dicionários, frequência pessoal, clipboard, temas e UI do IME preservados sem alterações de comportamento intencionais. Sem novas dependências, permissões ou coleta de dados; nenhum benchmark novo. Refatoração restrita à centralização da política de versão e da verificação de leitura da transação.
- Validação local: 230 métodos Kotlin/JVM aprovados (222 anteriores + 8 novos), compilação nova Kotlin 1.9.0/JVM 17 com adaptador local JUnit (não Gradle/JUnit oficial); nove métodos dependentes de JSON e SymSpellKt reais ficaram fora da execução local. 16 testes Python aprovados (3 auditoria VERO + 13 empacotamento sintético). Verificação YAML, sintaxe Bash das nove etapas de execução, oito casos de formato e quatro de pré-release, XML/JSON, comparação de arquivos e integridade ZIP. A primeira execução encontrou defeito nos grupos do comparador, corrigido antes da reexecução integral; um erro inicial no fixture Python também foi corrigido. Sem SDK/Gradle local, APK, lint, teste instrumentado, chamada Gemini ou medição Android da alpha.51.
- Próxima prioridade: CI alpha.51 e checklist de `docs/VALIDACAO-ALPHA51.md`, especialmente ChatGPT com/sem anexos, seleção, desfazer, mudança de editor, atualização e privacidade. Só promover beta quando todos os testes essenciais estiverem aprovados; corrigir falhas antes, incrementando versão quando necessário.

## Alpha.50 — Encerramento da rodada

- Base real: alpha.49. Encerramento do escopo da rodada, sem funcionalidades novas nem alterações em Kotlin, recursos XML ou dependências.
- Dez testes Python de regressão do empacotamento foram incluídos em `scripts/test-preparar-apks.py` e integrados ao workflow existente, junto aos três testes anteriores de auditoria VERO. Testes usam ZIPs sintéticos, não APKs instaláveis: cinco variantes, nome universal legado, metadados de versão, pacote, dicionário, ABI, arquivo ausente e filtro inválido.
- Validação: 13 testes Python aprovados. 222 métodos Kotlin/JVM aprovados na reexecução do JAR compilado na alpha.49 com adaptador JUnit, após comparação byte a byte dos 91 arquivos Kotlin (produção e teste). Nove métodos dependentes das bibliotecas reais não executados. Sem nova compilação Kotlin/Android, lint, APK real, teste em aparelho ou chamada Gemini nesta entrega.
- Consolidado o roteiro `docs/VALIDACAO-ALPHA50.md` e o prompt `docs/PROMPT-PROXIMO-CHAT.md`. O changelog foi reordenado para corrigir inversões alpha.44/45 e alpha.41/42 sem perder texto histórico. Mantidos SDK 36/minSdk 26, assinatura, identidade, quatro Secrets, workflow único e cinco variantes.
- Pendência crítica: resultado do CI e substituição Gemini no aparelho. O último log disponível é da alpha.47 (falha de lint). Atualizador alpha.50 ainda não reconhece beta. Recomenda-se alpha de transição antes da primeira beta ou instalação manual explicitamente documentada, sem reduzir versionCode. A homologação e a migração beta não estão concluídas.

## Alpha.49 — Auditoria e estabilização direcionada

- Base real: ZIP alpha.48. Auditoria direcionada ao ciclo de vida do IME, captura da área de transferência, sessão Gemini, transação de escrita e revisão estática dos fluxos de atualização e assinatura. Nenhum recurso novo.
- `ClipboardCaptureRules` distingue editor desconhecido de editor conhecido não sensível. A captura automática do histórico fica bloqueada até conhecer a classificação do editor. Durante um contexto desconhecido ou privado, o serviço tenta consumir somente o timestamp da descrição do clipboard (sem ler o texto), para evitar reimportar posteriormente a mesma cópia. Preservada a captura com teclado oculto quando o último editor conhecido não é sensível; se o Android negar a descrição, não é possível identificar aquela cópia. A regra não garante detectar conteúdo confidencial não marcado ou copiado fora de um contexto conhecido pelo IME. Nenhuma alteração de TTL, limites, pins ou colagem manual.
- `WritingSession` conserva uma resposta já concluída como resultado somente para cópia quando a seleção muda e a sessão ainda está autorizada. Cancela a requisição, limpa snapshot/alvo/undo e impede substituir até revisão explícita do novo trecho. Não há reenvio automático. Troca de editor, fechamento e perda de autorização continuam bloqueando a sessão; não foi alterada a transação de substituição da alpha.47/48. A recuperação em caso de editor incompatível continua conservadora.
- Validação local: 222 métodos Kotlin/JVM aprovados (219 anteriores + 3 novos), compilados novamente com Kotlin 1.9.0/JVM 17 e adaptador local de JUnit; três testes Python aprovados. Novos testes cobrem estado desconhecido do editor, descarte de timestamp bloqueado e política de retenção somente para cópia. Nove métodos dependentes de JSON/SymSpellKt reais não executados localmente. Não houve build Android, lint, testes instrumentados, chamadas reais ao Gemini ou reprodução do problema de substituição no ChatGPT. O log anterior refere-se à alpha.47; não há confirmação de CI da alpha.48/49. Sem alegação de melhoria de desempenho ou compatibilidade universal.
- SDK 36/minSdk 26, applicationId, assinatura, quatro Secrets, workflow único, cinco APKs, central Gemini, AL Sistemas Core, motor offline e frequência pessoal preservados. A preparação beta exige revisar os formatos de versão aceitos pelo atualizador, notas institucionais, scripts e workflow (ainda reconhecem alpha e versão final, não beta). Adiar mudança de formato para rodada beta.

## Alpha.48 — Correção do Lint Android

- Base real: ZIP alpha.47 e log GitHub Actions `UaiTeclado-Android-APK-Release-36-logs.zip`. O CI passou em `testDebugUnitTest` com dependências reais e executou `compileReleaseKotlin` e `assembleRelease`, mas falhou em `lintRelease` (4 erros, 50 avisos). O log mostra somente o primeiro erro fatal: `WritingEditor.kt:21`, `SurroundingText#getOffset [NewApi]` requer API 31 com minSdk 26. Os quatro acessos a propriedades de `SurroundingText` estavam fora da guarda de SDK; agora a obtenção e todos os acessos permanecem dentro do bloco `SDK_INT >= VERSION_CODES.S`. Preservada a reconstrução por fragmentos em API 26–30 ou quando o snapshot moderno é indisponível/inválido. Não houve supressão de lint, alteração de SDK, assinatura, workflow, dependências ou regras de substituição.
- Validação local: compilação Kotlin de `WritingEditor`, `WritingRules` e `WritingTransaction` com interfaces Android simuladas; oito cenários (API 26, 30, 31 e 36, com snapshot moderno disponível/indisponível) aprovados. Reexecução do JAR local da alpha.47: 219 métodos aprovados; fontes puras e testes correspondentes inalterados. Três testes Python aprovados. XML/JSON e integridade ZIP verificados. Não executado lint/build Android da alpha.48, nem teste em aparelho ou Gemini real. O CI deve confirmar a correção dos quatro erros e eventuais problemas adicionais; a substituição no ChatGPT continua aguardando teste prático.

## Alpha.47 — Compatibilidade da substituição Gemini

- Base real: ZIP alpha.46. Correção prioritária após captura em uso no ChatGPT Android: mensagem de edição recusada antes da substituição. O código anterior verificava a seleção dentro de batch edit; alguns editores podem fornecer estado atrasado. Esta é uma hipótese sustentada pela revisão de código, não uma reprodução no aparelho.
- `WritingTransaction` não abre mais batch edit para uma única mutação. Confirma o snapshot antes/depois de finalizar a composição, seleciona o alvo fora do batch e valida integralmente antes do commit; quando a seleção já corresponde ao alvo, não exige novo setSelection. Continua a não repetir commit incerto, não sobrescrever texto divergente e restaurar seleção apenas se verificável.
- `WritingEditor` usa getSurroundingText (API 31+) quando o offset absoluto é zero e o texto integral corresponde ao ExtractedText. Caso indisponível/incompleto, reconstrói a seleção com os fragmentos antes/selecionado/depois somente quando coincidem integralmente com o texto extraído. Não confia exclusivamente nos índices de seleção possivelmente atrasados do ExtractedText. Preserva limites, conexão e bloqueios de privacidade.
- Em recusa sem commit, se o snapshot original ainda for verificável, mantém o resultado para nova tentativa manual de Substituir, sem rede. Se não for verificável ou a mutação for incerta, mantém o resultado para cópia e bloqueia a substituição até nova revisão. Nenhuma aplicação automática, nova permissão ou dependência. Nenhum log de texto/chave.
- Validação: 219 métodos Kotlin/JVM aprovados (215 anteriores + 4 novos, adaptador local JUnit), três testes Python aprovados. Os quatro novos testes verificam snapshot coerente e seleção invertida, reconstrução integral de fragmentos incluindo emoji, seleção já existente e seleção recuperada antes do commit. Nove testes dependentes de JSON/SymSpellKt reais pendentes. Sem SDK/Gradle local: build, lint, APK, chamadas Android reais, reprodução do erro no ChatGPT e teste em aparelho pendentes. Não garantir compatibilidade universal. Auditoria geral prevista foi adiada para priorizar esta regressão.

## Alpha.46 — Otimização da frequência pessoal

- Base real: ZIP alpha.45. Otimização restrita à frequência pessoal: índice imutável e preguiçoso por dois caracteres normalizados, reutilização da normalização e seleção do maior peso em passagem única com o mesmo desempate lexical. Verifica proteção da segunda alternativa antes da busca. Nenhuma alteração intencional de ranking ou autocorreção.
- A frequência desativada não inicializa mais seu armazenamento pela verificação de elegibilidade no IME. Palavras saturadas (100) que já são as mais recentes não solicitam serialização/gravação; a mudança de ordem de descarte ainda é persistida quando necessária. O snapshot de ranking é reutilizado quando apenas a ordem de descarte muda. Sem adiar gravações reais; nenhum dado novo coletado. O índice adicional limitado pode consumir memória extra; RAM não medida.
- Microbenchmark sintético reproduzível em `benchmarks/PersonalFrequencyBenchmark.kt`: 300 palavras artificiais, 90 consultas, mesmas entradas nas duas versões, mediana de sete rodadas após aquecimento, Kotlin 1.9.0, alvo JVM 17, runtime OpenJDK 21 x86_64. Ranking com snapshot reutilizado: 38,25 → 3,16 µs/consulta; restauração, criação do snapshot e cinco consultas: 419,16 → 189,24 µs/conjunto. Hash de resultados idêntico (516835249) nos 90 exemplos. Em 100 observações repetidas de palavra saturada e mais recente, 100 → 0 solicitações de persistência (contagem lógica, não gravações físicas). São medições locais isoladas, não desempenho Android nem precisão linguística geral. Ver `benchmarks/README.md`.
- Validação: 215 métodos Kotlin/JVM aprovados (213 anteriores + 2 novos, com adaptador local JUnit); três testes Python aprovados; XML/JSON e integridade ZIP verificados. Nove testes dependentes das bibliotecas reais pendentes. Sem SDK/Gradle, build, lint, APK, medições de heap, inicialização, latência ponta a ponta, armazenamento Android ou testes em aparelho. Preservados código Gemini, dicionário, clipboard, Core, identidade, assinatura, workflow único e cinco variantes; sem dependências novas. Próxima etapa: auditoria geral alpha.47, validação CI/aparelho e correções de integração antes de ampliar funcionalidades.

## Alpha.45 — Frequência pessoal offline

- Base real: ZIP alpha.44. Novo aprendizado de frequência pessoal separado do dicionário de termos desconhecidos. Desativado por padrão; configurações em Ajustes > Dicionário pessoal > Sugestões pessoais, com contador, capacidade e confirmação de limpeza independente. Desativar pausa coleta e uso, conservando as contagens até limpeza explícita.
- Apenas palavras isoladas conhecidas pelo dicionário offline, com 2–32 letras, digitadas completamente neste teclado e verificadas no editor ao concluir com espaço, outra tecla branca ou ação Enter confirmada. Não conta autocorreções, texto colado, aceitações de sugestão ou saída Gemini; ignora siglas maiúsculas, endereços e tokens estruturados. Campos de senha, sem aprendizado personalizado, campos não textuais, de endereço e do próprio app são excluídos. Aplicativos que não sinalizam campos sensíveis podem expor palavras isoladas; não é detecção universal de segredos.
- `PersonalFrequency.kt` mantém até 300 palavras e contagem saturada em 100 por palavra, descartando a menos recentemente observada ao atingir o limite. A partir de três observações, pode ocupar a segunda alternativa de conclusão sem retirar o token digitado, a primeira alternativa ou a prioridade do dicionário pessoal; preserva correções compostas e variantes de acento já oferecidas. Sem prefixo, apenas reordena previsões contextuais existentes. Não aprende bigramas pessoais nem registra frases, contextos, horários ou apps. `PersonalFrequencyStore.kt` persiste contagens no SharedPreferences privado (não criptografado; backup desativado no manifest). `PersonalFrequencySettings.kt` reúne os controles Compose. A personalização roda no trabalhador de sugestões com snapshot imutável fora do cache linguístico; o IME mantém separadamente a lista anterior à personalização para que ela não influencie a autocorreção. Alterações das preferências invalidam resultados em trânsito.
- Nenhuma nova dependência, permissão ou chamada de rede. Gemini e seu painel simplificado, dicionário pessoal, SymSpellKt, clipboard, Core, assinatura, SDK 36, workflow e cinco variantes preservados no código. O tamanho e o custo da gravação local por palavra ainda precisam de medição em aparelho.

Validação alpha.45: 213 métodos Kotlin/JVM aprovados (207 anteriores + 6 novos, incluindo limites, persistência lógica, proteção de alternativas, formas inválidas, contexto e snapshot), com adaptador local de JUnit, Kotlin 1.9.0/JVM 17 e dicionário de contingência. Três testes Python de auditoria aprovados; XML/JSON e integridade ZIP verificados. Nove testes dependentes de JSON/SymSpellKt reais permanecem pendentes. Sem SDK Android/Gradle, build, lint, APK, teste em aparelho, SharedPreferences real, integração do IME ou benchmark. Os exemplos são sintéticos; não comprovam ganho real de precisão ou latência. 62 arquivos Kotlin de produção; serviço IME com 480 linhas. Próxima etapa: validar em CI/aparelho e medir memória, latência e custo de gravação antes de otimizar na alpha.46.

## Alpha.44 — Assistente de escrita simplificado

- Base real: ZIP alpha.43. Simplificação solicitada após captura do teclado em uso: cabeçalho fixo com engrenagem, resultado em área rolável e ações fixas compactas. A interface padrão mostra somente a revisão; o original é opcional nas preferências. Corrigir, Melhorar e Traduzir são atalhos diretos; outras operações, idioma, escopo e operação padrão ficam no painel de preferências dentro do teclado (não uma janela Android separada). Gramática é a operação inicial; inglês é o idioma inicial, editável e persistido. Ações não substituem texto automaticamente.
- Consentimento versionado salvo localmente em `gemini_secure` somente após confirmação explícita de 18+, uso profissional/de desenvolvimento e envio ao Google. Remover a chave limpa também essa autorização. Após o aceite, tocar em IA ou em uma ação constitui autorização do envio da seleção ou frase atual; parágrafo apenas por escolha explícita. O botão redundante Enviar ao Gemini foi removido. Não há envio na digitação, renderização, alteração de idioma, troca de escopo ou edição das preferências. O texto integral capturado para validação continua local; só o trecho autorizado e a instrução vão à API. Conservados bloqueios de campos sensíveis, limites, cancelamento e validação antes/depois da rede e do commit.
- Após substituição confirmada, retorna ao teclado normal com faixa temporária Desfazer; invalidada ao mudar seleção/editor, digitar, apagar, pressionar Enter, trocar de painel ou ocultar IME. Sem alteração automática de mensagem nem repetição de commit incerto. O motor offline, central Gemini/Keystore, SymSpellKt, clipboard, AL Sistemas Core, assinatura, SDK 36, workflow e cinco variantes permanecem intactos. Sem dependências novas.

Validação alpha.44: 207 métodos Kotlin/JVM aprovados (204 anteriores + 3 de preferências/escopo), adaptador local de JUnit, Kotlin 1.9.0/JVM 17; três testes Python aprovados. XML/JSON e integridade ZIP verificados. 59 arquivos Kotlin de produção e IME com 466 linhas. Nove testes dependentes de JSON/SymSpellKt reais pendentes. Sem SDK Android/Gradle, build, lint, APK, teste em aparelho, integração real de consentimento/Keystore/rede/undo ou validação de layout; a faixa de desfazer e o painel são alterações Android não exercitadas pelos testes puros. Próxima etapa: validar no aparelho/CI e avaliar aprendizado pessoal opcional na alpha.45, otimização medida na alpha.46.

## Alpha.43 — Precisão ortográfica e regressão

- Base real: ZIP alpha.42. Nova suíte `PortugueseRegressionTest.kt` com 101 casos sintéticos editoriais (37 de correção/preservação, 32 negativos de preservação, 20 de guardas e 12 de sugestões entre as três primeiras). A comparação foi executada com a mesma base de contingência offline nas duas versões, sem a lista FrequencyWords gerada pelo CI.
- `ate`, `agua` e `experiencia` são agora ambíguas, preservadas na ausência de pistas suficientes; acentuação contextual com verbos de movimento selecionados, pistas de consumo de água e determinantes femininos. As alternativas acentuadas permanecem disponíveis nas sugestões verificadas. Siglas maiúsculas que coincidem com as seis abreviações de conversa cadastradas não são expandidas automaticamente; minúsculas mantêm comportamento anterior. Dicionário pessoal, opções, proteção do editor e desfazer preservados. Trata-se de heurística conservadora: formas isoladas que deveriam ser acentuadas podem exigir toque na sugestão, e contextos não previstos podem permanecer ambíguos. Nenhuma alteração em ranking, bigramas, aprendizado, Gemini, UI, dependências, permissões, assinatura ou workflow.
- Resultado comparativo: alpha.42 88/101 e alpha.43 101/101; correções 37/37 em ambas, preservação 20/32 → 32/32, guardas 19/20 → 20/20, sugestões 12/12 em ambas. São exemplos selecionados para regressão, não estimativa da acurácia real. 13 substituições indevidas reproduzidas e corrigidas neste conjunto. Detalhes em `docs/REGRESSAO-PT-BR.md`.

Validação alpha.43: 204 métodos Kotlin/JVM aprovados (200 anteriores + 4 novos, que percorrem os 101 casos), Kotlin 1.9.0/JVM 17 com adaptador local de JUnit; 3 testes Python aprovados; validação sintática de XML/JSON e integridade do ZIP. Nove testes dependentes de JSON/SymSpellKt reais pendentes. Sem SDK Android/Gradle local ou logs novos de CI: build, lint, APK, aparelho, integração Android, base FrequencyWords completa, rede Gemini, precisão representativa, memória e latência ainda não validados. 59 arquivos Kotlin de produção, serviço IME com 461 linhas. Próxima etapa: validação em aparelho/CI e aprendizado de frequência pessoal opcional, limitado e apagável, sem conteúdo de campos sensíveis.

## Alpha.42 — Previsão contextual offline

- Base real: ZIP alpha.41. `ContextWords.kt` ampliado de 297 para 344 contextos editoriais, com 47 novas combinações e alternativas extras para `eu`. O novo `EditorialBigramIndex.kt` pré-calcula um fallback ponderado a partir de contextos de duas palavras, com evidência em pelo menos dois contextos distintos, pesos por posição editorial e desempate determinístico. São pesos heurísticos, não frequências observadas de um corpus. O contexto explícito de duas palavras continua prioritário; o de uma palavra é o segundo nível. Inferências só entram quando não há candidato explícito para o caso; até três sugestões, sem substituir automaticamente pelo fallback. Aliases de uma palavra ambíguos não são inferidos sem acento.
- Correção restrita de `eu vo` para `eu vou` ao inserir espaço, em modo equilibrado/forte, grafia ativada, token minúsculo, sem texto à direita, contexto seguro e sem proteção do dicionário pessoal. Mantido `agente` como palavra válida; nenhuma reescrita retrospectiva para `a gente`. Mantidos o token original no ranking de sugestões, prioridades editoriais, restrições de acentos explícitos, proteções de campos e desfazer já existentes. Não há novo armazenamento de texto, aprendizado de frequência pessoal, dependência, permissão nem chamada Gemini durante a digitação. Aprendizado do dicionário pessoal existente inalterado.
- 59 arquivos Kotlin de produção, IME com 461 linhas. SymSpellKt, motor ortográfico, clipboard, AL Sistemas Core, assistente Gemini, SDK 36, applicationId, assinatura, Secrets, workflow único e cinco variantes preservados. Não alterados os arquivos Android de UI/IME nesta rodada.

Validação alpha.42: 200 métodos Kotlin/JVM aprovados (195 anteriores + 5 novos), com Kotlin 1.9.0 e adaptador local de JUnit, não Gradle/JUnit oficial. Os novos testes cobrem pesos, evidência mínima, prioridade de contexto, ambiguidade, expansão, pontuação e autocorreção restrita. Três testes Python aprovados; 20 XMLs e JSON institucional analisados. Nove testes dependentes de JSON/SymSpellKt reais pendentes. Sem SDK/Gradle, compilação Android, APK, lint, testes em aparelho, chamadas reais Gemini ou benchmark. Não foram medidos acurácia, memória ou latência. A base editorial não constitui um modelo estatístico treinado. Próxima etapa: validar as versões recentes em aparelho e com CI, construir corpus de regressão e avaliar aprendizado local opcional de frequência, com limites e exclusão explícita.

## Alpha.41 — Estabilidade e edição segura

- Base real: ZIP alpha.40. Reforço do fluxo de edição: `WritingTransaction.kt` separa a transação do Android e diferencia edição confirmada, recusada antes do commit e não confirmada após tentativa. Vincula a operação à mesma instância de InputConnection, verifica o snapshot depois de finalizar composição e após seleção, não repete commit e tenta restaurar a seleção somente quando a seleção alterada pela tentativa é verificável. Desfazer recupera também a seleção/cursor anterior quando o editor confirma.
- Eventos de seleção atrasados são confrontados com o snapshot real quando divergem do esperado; mudanças reais invalidam o resultado inclusive depois de aplicar. Resposta idêntica não oferece substituição. Comparação destaca uma região contígua que contém alterações (não diff palavra por palavra); limites de destaque preservam pares UTF-16. Cancelar fica acima do trecho longo durante a revisão, com aviso sobre possível consumo de cota. Botões de views já removidas não executam ações; envio redundante após resultado removido, mas tentativa manual continua disponível.
- Sem novas dependências, permissões ou mudança de modelo Gemini. Motor offline, privacidade experimental/consentimento, clipboard, Core, assinatura, SDK 36, workflow e cinco variantes preservados. 58 arquivos Kotlin de produção; serviço IME permanece com 461 linhas.

Validação alpha.41: 195 métodos Kotlin/JVM aprovados (185 anteriores + 8 de transação com editor simulado + 2 de comparação), com adaptador local de JUnit, não Gradle/JUnit oficial. Três testes Python de auditoria aprovados; 20 XMLs e JSON institucional analisados sintaticamente. Nove testes dependentes de JSON/SymSpellKt reais continuam pendentes. Sem SDK/Gradle, APK, lint, teste instrumentado, editor Android real, renderização, acessibilidade, Keystore ou chamadas Gemini reais. InputConnection não é uma transação atômica; corrida com editor remoto, edição não confirmada e restauração de seleção recusada continuam possíveis. Não repetir alterações incertas. Cancelamento local não garante cancelamento remoto. Próxima versão alpha.42: previsão contextual e bigramas offline, condicionada à validação em aparelho das versões recentes.

## Alpha.40 — Assistente de escrita experimental

- Base real: ZIP alpha.39. Atalho IA abre painel nativo compacto dentro da altura do teclado, com cabeçalho, área rolável, quatro comandos principais e seis adicionais. Seleção tem prioridade; sem seleção, frase ou parágrafo (delimitado por quebra de linha). Original completo do trecho é exibido antes de cada envio. Traduz para seis idiomas; instrução personalizada editável e salva localmente em Ajustes > Inteligência artificial (até 500 unidades, sem incluir dados privados), mostrada no painel. Nenhuma chamada ao digitar ou abrir painel.
- Experimental, restrito a maiores de 18 anos e uso profissional/de desenvolvimento, com confirmação da elegibilidade e aviso de privacidade a cada abertura e envio explícito. A configuração anterior continua opcional, desativada por padrão. Campos privados, com restrição de aprendizado, não textuais e campos do próprio Uai são excluídos da IA. Não há detecção infalível de segredos em campos comuns; não enviar informações pessoais/sigilosas. Revisar termos antes da distribuição pública; fonte oficial consultada em 01/12/2026: https://ai.google.dev/gemini-api/terms e https://ai.google.dev/api/generate-content.
- `WritingRules.kt` (seleção, comandos, limites); `WritingEditor.kt` (snapshot local, conferência do campo e aplicação); `WritingSession.kt` (estado efêmero, cancelamento e integração); `WritingPanel.kt` (renderização). Cliente Gemini envia somente trecho autorizado e instruções de revisão, usa modelo configurado e HTTPS; sem ferramentas externas, sem histórico, sem logs privados, sem retry automático. Exige resposta textual finalizada (STOP), sem partes de pensamento, limite local de saída 8.000 unidades. Até 4.000 unidades por trecho e 24.000 por snapshot do campo para validação; os 100.000 do clipboard não mudaram. Limites locais, não cotas do Google.
- Sessão cancelada/invalida resultados em mudança de seleção, encerramento/troca do editor, ocultação do IME ou fechamento do painel. Verifica snapshot antes de enviar, após retorno e antes de aplicar; confere seleção do alvo após setSelection. Substituir exige toque; desfazer dentro do painel exige snapshot pós-edição idêntico. Copiar resultado é explícito e marca o clip como sensível. Não executa Enter nem envia mensagens. O InputConnection não oferece transação atômica entre validação e commit: editor pode recusar, transformar ou aplicar sem confirmar, e nesses casos não há repetição automática; confira o texto. Editores que não fornecem snapshot verificável ficam indisponíveis. Mudanças mantendo a mesma seleção são detectadas nas verificações, não continuamente. Cancelar interrompe espera local, mas uma requisição já recebida pelo Google pode consumir cota.
- 57 arquivos Kotlin de produção; IME 461 linhas (+29). Sem dependências ou permissões novas. Motor offline, clipboard, AL Sistemas Core, SDK 36, assinatura, applicationId, workflow único e cinco variantes preservados. README, CHANGELOG, CONTINUIDADE e release-notes atualizados.

Validação alpha.40: 185 métodos Kotlin/JVM aprovados (178 anteriores + 7 novos), adaptador JUnit local, não Gradle/JUnit oficial; 3 testes Python de auditoria. Os novos casos verificam prioridade de seleção, frase/parágrafo, limites, pares UTF-16, substituição/desfazer como regras puras e parâmetros. Nove testes dependentes de JSON/SymSpellKt reais continuam pendentes. Sem SDK Android/Gradle, sem build APK, lint, teste instrumentado, Keystore, renderização, acessibilidade, rede Gemini com chave real ou medição de desempenho. Integração Android revisada estaticamente, não testada. Alpha.41: testar comportamento em editores reais, fortalecer sessão, erros/cancelamento, consentimento e interface; revisar disponibilidade conforme termos. Alpha.42: previsão contextual e bigramas.

## Alpha.39 — Central Gemini

- Base real: alpha.38. Nova seção Ajustes > Inteligência artificial, com controle de ativação, campo mascarado, ícones de mostrar/ocultar e colar, teste de geração textual fixa, cancelamento, feedback persistente, modelo e tempo/tokens quando informados. O botão Salvar exige sucesso para exatamente a chave e o modelo em edição; alterar um deles invalida o teste. A configuração anterior permanece disponível se o teste falhar. Salvar uma configuração deixa a preferência de IA desativada até ativação explícita.
- Cliente REST HTTPS do Google, sem dependência nova, cabeçalho x-goog-api-key, redirects desativados, lista paginada via models.list filtrada por generateContent e nomes de modelos textuais, teste via generateContent, resposta limitada, timeout e cancelamento cooperativo/desconexão. Modelo recomendado documentado: gemini-3.5-flash-lite; não há troca silenciosa de modelo ou cobrança automática por chamadas de fundo. Nenhuma suposição de prefixo AIza, pois chaves de autorização também existem. O teste usa a frase fixa “Responda somente OK.”, nunca o editor. A lista não prova que a geração funciona nem garante gratuidade. O painel não está integrado ao IME nesta versão.
- GeminiStore: AES/GCM com chave AES de 256 bits no Android Keystore, IV aleatório, persistência do registro criptografado em preferências privadas sem fallback em texto claro. Sem chave embutida. Remoção local não revoga a chave Google. Campo com KeyboardType.Password e proteção de captura de tela na Activity, sem rememberSaveable. O botão Colar lê explicitamente o clipboard atual e remove a entrada correspondente do histórico local, marcando a versão do clip como consumida; não limpa o clipboard do sistema nem outros apps, nem promete proteção de uma chave já copiada antes de entrar na tela. A proteção em dispositivo comprometido não é garantida.
- Tutorial e atalhos oficiais AI Studio, diagnóstico compacto (último teste salvo, dados da sessão, links de uso e cotas), mensagens HTTP 400/401/402/403/404/408/429/5xx. Não há medidor de saldo remoto ou histórico de tokens acumulado nesta etapa. Os termos do Google limitam a API a usos profissionais/de desenvolvimento e maiores de 18 anos; revisar distribuição/consentimento antes de lançar o assistente a público geral. Serviços gratuitos podem usar conteúdo para melhoria; não enviar informações pessoais/confidenciais. O assistente permanece experimental e sem acesso ao texto real.
- Sem mudanças no motor ortográfico, SDK 36, assinatura, applicationId, workflow, variantes de APK ou Core. Componentes novos GeminiRules, GeminiClient, GeminiStore e GeminiSettings; IME permanece com 432 linhas. 53 arquivos Kotlin de produção. Documentação oficial consultada em 01/12/2026: https://ai.google.dev/api/models, https://ai.google.dev/api/generate-content, https://ai.google.dev/gemini-api/docs/models, https://ai.google.dev/gemini-api/docs/api-key, https://ai.google.dev/gemini-api/docs/rate-limits, https://ai.google.dev/gemini-api/terms.

Validação alpha.39: 178 métodos Kotlin/JVM aprovados (173 anteriores + 5 novos de regras Gemini), adaptador local JUnit e Kotlin/JVM, não execução Gradle/JUnit oficial. Três testes Python aprovados; 20 XMLs e configuração institucional JSON analisados sintaticamente. Nove testes anteriores dependentes de JSON/SymSpellKt real permanecem pendentes. Sem SDK Android/Gradle: compilação, lint, UI, acessibilidade, Android Keystore, clipboard real, rede Gemini, cancelamento de transporte e testes instrumentados não validados. Não foi usada uma chave real e nenhum APK foi gerado. Não há métricas de desempenho medidas. Próxima etapa alpha.40: painel de revisão, somente após revisar termos, privacidade e elegibilidade da distribuição; seleção e consentimento, texto original/resultado, copiar e substituir com validação do editor.

## Alpha.38 — Layout e barra inferior

- Base real: ZIP alpha.36; a alpha.37 mencionada não foi disponibilizada. Numeração avançada diretamente para alpha.38, sem alegar recuperação de alterações exclusivas da alpha.37.
- QWERTY, Shift, Caps Lock, acentos por toque prolongado e exclusão mantidos. Linha final padronizada: `123/ABC | , | espaço | . | ↵/ação`. Emojis transferidos para a toolbar, retorno ABC único e apagar na terceira linha de emojis. Símbolos originais preservados; interrogação mais à direita e números 1–0 na primeira linha da página numérica de texto.
- Campos numéricos, telefone, data, hora e data/hora têm páginas próprias, sem troca para letras/emojis. Sinal e decimal dependem das flags do editor; senha numérica só contém dígitos. Os filtros finais de conteúdo continuam sob controle do editor Android, inclusive colagem. Enter de campo restrito sem ação explícita usa evento de tecla, não inserção literal de quebra de linha.
- Enter comum usa ↵, com descrição acessível. Ações Android ir, pesquisar, enviar, avançar, concluir, anterior e ação personalizada têm texto e despacho coerentes. IME_FLAG_NO_ENTER_ACTION e campos de texto multilinha priorizam nova linha; uma ação explícita recusada não é repetida nem convertida em quebra de linha. Integração em editores reais ainda não validada.
- Barra inferior com globo à esquerda e IA, emoji, clipboard e ajustes à direita, vetores, área de toque 48×44 dp e atalhos configuráveis. Prévia Compose acompanha a ordem. Desativar emojis fecha a página correspondente; campos restritos escondem esse atalho. Altura das teclas continua configurável (38–60 dp).
- IA: somente atalho opcional visível por padrão em campos que aceitam ferramentas linguísticas, com mensagem de recurso em desenvolvimento. Nenhuma leitura de texto pelo atalho, chave, API, chamada de rede ou revisão Gemini nesta versão. O assistente efetivo permanece desativado/inexistente até a infraestrutura e painel das próximas versões.
- `KeyboardLayoutRules.kt` contém regras puras; `KeyboardEditorLayout.kt` traduz flags Android. `KeyboardPages.kt` e `KeyboardToolbar.kt` cuidam de renderização. Motor ortográfico, SymSpellKt, dicionário pessoal, clipboard, atualização, Core, SDK 36, applicationId, assinatura, secrets e workflow único preservados. Configuração local institucional atualizada para https://alsistemas.iguatama.online e notas da versão sincronizadas.

Validação alpha.38: 173 métodos Kotlin/JVM aprovados (166 herdados + 7 novos), Kotlin 1.9.0/JVM target 17 com adaptador local de asserções/anotações JUnit, não execução Gradle/JUnit oficial. Os novos casos cobrem ordem de pontuação, símbolos anteriores, flags de número, páginas de telefone/data/hora, mudança de página, ações contextuais e Enter sem ação. Três testes Python de auditoria aprovados. Seis testes do parser JSON real (incluindo verificação do novo site no caso existente) e três do SymSpellKt real não executados. Sem SDK Android/Gradle: build, lint, APK, testes instrumentados, medidas de toque/renderização, integração com editores reais, TalkBack e desempenho não validados. Não houve teste Gemini porque a API ainda não está implementada.

## Alpha.36 — AL Sistemas Core

- Central institucional local em Ajustes > Sobre e atalho na tela inicial. Pop-ups compactos de boas-vindas e atualização instalada, com frequência persistida e prioridade exclusiva na Activity; nenhum código novo no IME. Aviso de nova atualização existente adiado durante digitação no campo de teste ou diálogo institucional.
- Identidade, contatos e Pix de e-mail centralizados no asset local. Copiar, compartilhar, sites, WhatsApp e e-mail; mural vazio sem nomes inventados, catálogo com acesso ao portal, comunicados, histórico, atualização, sugestões, problemas, privacidade e licenças. Sem cobrança, QR fictício, telemetria ou confirmação de doação.
- Módulo lógico `com.alsistemas.core`: regras, parser JSON v1, armazenamento, cache, HTTPS com limite de resposta/tempo e JobScheduler com intervalo de 24h. Endpoint local vazio até existir API oficial; sem consultas ao portal nesta versão padrão. A identidade, contatos e pagamento remotos não substituem o asset confiável enquanto não houver autenticação assinada. Apenas registros de apoiadores publicados e autorizados são exibidos; cache remove campos não autorizados. Ícones remotos de catálogo e QR/Pix Copia e Cola reservados para configuração futura. `ACCESS_NETWORK_STATE` (permissão normal) adicionada para a restrição de rede do JobScheduler, sem permissões perigosas novas. (Registro histórico; identificadores substituídos na beta.37.)
- Notas reais do GitHub são extraídas pela versão e armazenadas antes da limpeza do download; fallback local específico da versão. Na migração de versões antigas, a versão anterior pode não estar registrada. SDK 36, assinatura, cinco APKs, workflow, clipboard, dicionário pessoal, SymSpellKt e lógica IME preservados.
- Contrato e checklist em `docs/AL-SISTEMAS-CORE.md`. VERO deixa de ser prioridade; scripts experimentais mantidos fora do APK.

Validação alpha.36: 166 métodos Kotlin/JVM aprovados (157 anteriores + 9 novos, adaptador JUnit local), 3 testes Python anteriores aprovados. Validação sintática do JSON local e manifesto, integridade do ZIP. Seis testes de parser JSON real e três testes SymSpellKt real aguardam Gradle/CI; Maven Central inacessível por DNS. Sem SDK Android ou Gradle local, não foram executados build, lint, testes instrumentados, fluxos de UI/contatos, cache/JobScheduler em aparelho nem rede real com a futura API. Dependência `org.json` adicionada exclusivamente aos testes JVM; Android usa o parser da plataforma. Sem benchmark novo.

## Alpha.35 — contexto e estabilidade do editor

- Autocorreção contextual: reconhece sujeito explícito mesmo com advérbios intermediários selecionados (não, já, ainda, nunca, sempre e também). Exemplos: “eles ainda tem” → “eles ainda têm”, “vocês já vem” → “vocês já vêm”, “nós ainda não vai” → “nós ainda não vamos”. Preserva as opções de acentuação, ortografia, nível seguro e proteção do dicionário pessoal. Mantém guardas para preposições, coordenação e contexto incompleto; preserva formas verbais ambíguas após pronomes precedidos de advérbios mesmo sem sujeito explícito. São heurísticas locais, não análise gramatical completa.
- Previsão: não usa fragmentos de hashtags, endereços e identificadores como palavras de contexto; mantém sugestões genéricas quando não há pista válida.
- Editor: operações de digitação, exclusão, consulta e aceitação de sugestões tratam RuntimeException, limpando estado de seleção, aprendizado e desfazer. Não repete automaticamente mutações de resultado incerto. A ação Enter e a leitura de caixa também têm proteção. Se o editor falhar após apagar texto ou antes de confirmar a escrita, a operação pode ficar parcial ou uma tecla pode ser perdida; não há garantia de transação atômica no InputConnection.
- Preservados layout, clipboard (100.000 unidades UTF-16 por item), dicionário pessoal, SymSpellKt, SDK 36, workflow único, assinatura e cinco variantes de APK. Sem novas dependências. 43 arquivos Kotlin de produção, 3.711 linhas físicas; serviço IME com 428 linhas.
- VERO: nova tentativa de acessar pt_BR.dic oficial falhou por DNS; scripts experimentais preservados, sem incorporação de corpus não validado.

Validação alpha.35: 157 métodos Kotlin/JVM aprovados (4 novos), Kotlin 1.9.0/JVM 17 com adaptador JUnit local; 3 testes Python de auditoria aprovados com simulação. Sem falhas locais. Três testes com SymSpellKt real, compilação Android, lint, integração com editor real, migração do clipboard e benchmarks permanecem pendentes. Não foram fornecidos logs novos do CI. Não há ganhos de latência ou RAM medidos nesta rodada.

## Alpha.34 — fixados e índice pessoal

- `ClipboardPinSlots.kt`: fixados em até dez chaves ordenadas do mesmo SharedPreferences privado. Migração automática do JSON anterior em uma única edição com remoção da chave legada. Apenas slots modificados são enviados ao editor; o Android ainda pode regravar o XML inteiro. Texto comum permanece direto; caracteres incompatíveis com XML, CR, tabulações e pares substitutos inválidos usam escape Base64 das unidades UTF-16, sem criptografia. O limite de 100.000 unidades por item, ordem, gestos, TTL dos recentes e limpeza permanecem. Downgrade para versões antigas não lê o novo formato de fixados. Persistência Android/migração em aparelho ainda não testadas.
- Dicionário pessoal: snapshot imutável reutilizado entre consultas; tipo, chave canônica, forma sem acento e prioridade calculados uma vez por alteração. O worker não recebe listas copiadas a cada tecla. Mantidos consentimentos, prioridade manual, busca de endereços e proteção de palavras. O campo de cadastro manual recusa entradas acima de 80 unidades em vez de truncar silenciosamente.
- VERO: `scripts/auditar-vero.py` aceita `--accepted-output` para exportar um TSV experimental com palavras aceitas e frequências originais do corpus fixado. Não sobrescreve arquivos, não escreve nos assets e exige os controles da auditoria. Não é incorporação ao APK, não expande flexões nem inventa frequências. Fonte oficial continua inacessível por DNS; não foi possível executar Hunspell com o VERO real. O workflow e o dicionário de produção não foram alterados.
- 43 arquivos Kotlin de produção, 3.677 linhas físicas; serviço IME com 422 linhas. SDK 36, assinatura e cinco variantes de APK preservados.

Validação alpha.34: 153 métodos Kotlin/JVM aprovados (6 novos), com adaptador JUnit local; 3 testes Python de auditoria aprovados com simulação (1 novo). Três testes SymSpellKt reais, build Android, lint, migração de fixados em aparelho e benchmarks ainda pendentes. Sem logs novos de CI. Ganhos de desempenho são esperados pela redução de trabalho repetido, não medidos.

Exemplo de exportação experimental (fora dos assets):

```bash
python3 scripts/auditar-vero.py --frequency /caminho/pt_br_50k.txt --vero /caminho/pt_BR --accepted-output /caminho/vero-experimental.tsv
```

## Alpha.33 — textos longos e revisão de dicionários

- Corrigido o limite que rejeitava textos com mais de 4.096 unidades UTF-16: agora cada item aceita até 100.000 unidades, incluindo prompts, código e textos com quebras de linha. O texto é guardado e colado integralmente, sem autocorreção. A prévia visual é limitada a 320 unidades (sem separar pares substitutos), com reticências; não é o texto usado para colagem.
- Até 20 recentes, com orçamento total de 500.000 unidades UTF-16 e expiração em até uma hora; itens mais antigos podem sair antes por esse orçamento. Até 10 fixados de até 100.000 unidades cada, preservados em armazenamento privado, sem expulsão por recentes. Limites são de comprimento, não benchmarks de RAM. Desfazer respeita o orçamento e o prazo original. A serialização dos fixados continua em SharedPreferences; custos reais ainda precisam ser medidos.
- Guardar atual agora distingue excesso de tamanho de conteúdo indisponível. Colar atual continua delegando ao editor Android, sem o limite do histórico; a colagem de um item guardado usa uma única operação, sem divisão/repetição automática. Falhas relatadas pelo editor são tratadas; Android e aplicativo de destino ainda podem impor limites próprios ou recusar o conteúdo. Privacidade, gestos e temas preservados.
- Dicionário pessoal: consulta de proteção direta por chave normalizada e seleção preguiçosa com prioridade manual, sem ordenar todos os candidatos. Mantidos os limites e os consentimentos anteriores.
- VERO: preparado `scripts/auditar-vero.py`, auditoria opcional com arquivos locais `.aff`/`.dic`, Hunspell CLI e FrequencyWords na revisão fixada. Reporta cobertura, hashes e rejeições frequentes, sem mudar o corpus, o APK ou o workflow. Testes Python com respostas simuladas. O download do VERO continua indisponível por DNS; o dicionário oficial e o Hunspell real não foram executados, nem há incorporação no APK. Fonte oficial: https://github.com/LibreOffice/dictionaries/tree/master/pt_BR . Antes de distribuir dados derivados, verificar revisão, licença, afixos e impacto no vocabulário.
- 42 arquivos Kotlin de produção, 3.603 linhas físicas; serviço IME com 422 linhas. SDK 36, identidade, assinatura e workflow único com cinco APKs preservados.

Validação alpha.33: 147 métodos Kotlin/JVM aprovados, com adaptador JUnit local; 2 testes Python da auditoria aprovados com simulação. Três testes SymSpellKt reais, compilação Android, lint, persistência de textos longos, comportamento de colagem e memória/latência no aparelho pendentes. Sem benchmark ou logs novos de CI.

### Auditoria opcional VERO (computador de desenvolvimento)

```bash
python3 scripts/auditar-vero.py --frequency /caminho/pt_br_50k.txt --vero /caminho/pt_BR
python3 scripts/test-auditar-vero.py
```

O prefixo indicado deve apontar para os arquivos oficiais `pt_BR.aff` e `pt_BR.dic`; exige Hunspell CLI no PATH. Não modifica nenhum recurso do aplicativo. Os arquivos externos não estão incluídos neste ZIP.

## Alpha.32 — dicionário pessoal

- Dicionário pessoal local, com cadastro manual, busca paginada, exclusão e limpeza confirmada em Ajustes > Dicionário pessoal. Até 500 termos, dos quais até 300 aprendidos automaticamente; até 100 observações temporárias em RAM. Aprendizado automático e aprendizado de endereços desativados por padrão, com consentimentos separados.
- Aprendizado de tokens completos digitados pelo próprio teclado, após duas observações, no espaço/enter; ignora colagem, seleção, senhas e campos sem sugestões ou com proibição de aprendizado. Não armazena frases, códigos exclusivamente numéricos, caminhos ou parâmetros de URLs. Termos pessoais são sugestões explícitas e palavras cadastradas são protegidas da autocorreção. Dados em SharedPreferences privados, sem sincronização ou backup; não são criptografados separadamente.
- VERO adiado: download da fonte oficial falhou por DNS; não foi possível validar dicionário, afixos e licenças. SymSpellKt e pipeline de release preservados.
- 42 arquivos Kotlin de produção, 3572 linhas físicas, serviço IME com 421 linhas.

Validação alpha.32: 141 testes Kotlin/JVM aprovados, 7 novos, com adaptador JUnit local; três testes SymSpellKt reais, compilação Android, lint, persistência e integração IME/Compose em aparelho pendentes. Sem benchmark.

## Alpha.31 — estabilidade e memória do motor híbrido

- `AuxiliaryIndexPolicy.kt` dimensiona o índice SymSpellKt segundo a classe de heap Android: desativa o índice auxiliar em dispositivo low-RAM ou classe de até 64 MB, limita a 6.000 formas até 128 MB e mantém 12.000 acima disso. São limites heurísticos de capacidade, não medições de RAM livre ou garantias de consumo. O dicionário principal e as regras do motor Uai continuam íntegros em todos os casos. A seleção prioriza formas medidas de alta frequência, sem duplicar acentos.
- Quando o provedor retorna menos candidatos válidos que o número de vagas, o motor Uai inicia a busca com esses candidatos e classifica ambos os conjuntos pelo mesmo ranking. Não promove automaticamente uma palavra rara do índice auxiliar. Se já houver candidatos suficientes, mantém o caminho rápido da alpha.30; esse caminho ainda pode omitir formas mais relevantes ausentes do índice auxiliar. A busca Uai também permanece limitada pelo orçamento de nós.
- O verificador de distância de dois erros usa três linhas reutilizáveis por consulta em vez de uma matriz por candidato, com a mesma penalização de geometria QWERTY e transposição. Resultados da biblioteca não são filtrados por igualdade de distância em ponto flutuante: a validação Uai continua exigindo dois erros reais. O fallback de exceção/linkage permanece; não captura OOM. Nenhuma nova permissão, alteração visual ou mudança de política de autocorreção automática.
- Workflow único preservado. O teste JVM Gradle (incluindo a dependência real) foi separado e colocado antes da preparação da chave de assinatura; lint, build, assinatura e publicação dos cinco APKs permanecem obrigatórios. `--stacktrace` melhora o diagnóstico do CI. SDK 36 e identidade do pacote preservados.
- 39 arquivos Kotlin de produção, 3.290 linhas físicas; serviço IME com 378 linhas.

Validação alpha.31: 134 métodos Kotlin/JVM aprovados (130 anteriores + 4 novos), Kotlin 1.9.0/JVM 17 com adaptador JUnit local. Os quatro novos cobrem política de heap, seleção limitada de vocabulário, ranking conjunto e equivalência do verificador com a busca Uai em casos de edição mistos. Três testes com a biblioteca real (dois anteriores e um novo de limite) aguardam execução Gradle. A publicação 3.4.0 foi confirmada no Maven Central (https://central.sonatype.com/artifact/com.darkrockstudios/symspellkt/3.4.0), mas o download local falhou por DNS; Gradle/SDK Android continuam indisponíveis. Não houve build Android, lint, benchmark de latência/RAM nem confirmação de compatibilidade do artefato. Nenhum log novo de CI foi fornecido. VERO/Hunspell continuam pendentes.

## Alpha.30 — integração híbrida SymSpellKt

- Integração inicial do SymSpellKt 3.4.0 (Maven Central, licença MIT incluída nos assets). API conferida no código da tag v3.4.0: `SymSpell`, `SpellCheckSettings`, `createDictionaryEntry` e `lookup`. Fonte: https://github.com/Darkrock-Studios/SymSpellKt/tree/v3.4.0 .
- `SymSpellKtAdapter.kt` cria em segundo plano, durante a carga existente, um índice auxiliar de até 12.000 formas normalizadas de frequência medida, comprimento de 4 a 18 e prefixo de 5 caracteres. Não registra texto digitado, não faz chamadas de rede e não altera o dicionário principal. A carga é única por processo, com publicação atômica do dicionário e do adaptador e invalidação do cache.
- `HybridSpellingSearch.kt` consulta o índice apenas quando as regras editoriais, os prefixos e a busca própria de um erro não preencherem as sugestões. A consulta adicional se limita a tokens sem acento explícito, de 6 a 16 letras, e a dois erros. Candidatos são revalidados no índice Uai, com distância, geometria QWERTY, frequência/ranking, exclusão de duplicados e recuperação dos acentos. Se faltarem candidatos, mantém a busca própria para completar as vagas; se o adaptador falhar com exceção ou erro de linkage, desativa-o e mantém o motor Uai. Não captura OOM. A lista limitada pode alterar o ranking de sugestões de dois erros; não há garantia de equivalência integral.
- Mantidos os mecanismos de correção automática, regras de contexto, níveis, desfazer, privacidade, clipboard alpha.29, temas, atualizador, assinatura, SDK 36, workflow único e cinco APKs. Nenhuma nova permissão. VERO/Hunspell ainda não incorporados.
- 38 arquivos Kotlin de produção, 3.247 linhas físicas; serviço IME com 372 linhas. A separação do adaptador evita acoplar as regras linguísticas à biblioteca.

Validação: 130 métodos Kotlin/JVM aprovados (125 anteriores + 5 novos de lógica híbrida), Kotlin 1.9.0/JVM 17 com adaptador JUnit local. Os novos testes verificam recuperação de acentos, descarte de candidatos inválidos/duplicados, fallback, falha na criação/consulta e proteção do fluxo de tokens acentuados/estruturados. Dois testes adicionais com a dependência real foram incluídos para execução no Gradle CI, mas não foram executados localmente: Maven Central inacessível neste ambiente, sem Gradle/SDK Android. A integração real com o artefato, o build, lint e medições de RAM/latência ainda não foram validados. Não alegar ganho de desempenho ou precisão em aparelho sem benchmark.

## Alpha.29 — área de transferência

- Cabeçalho do clipboard em uma linha: voltar, título de até duas linhas, colar atual, guardar atual e limpar. Ícones vetoriais com áreas de toque de 48 dp, cores dos temas e descrições acessíveis; quando o histórico está desativado, só a colagem e o retorno ficam disponíveis.
- Fixar/desafixar por ícone na esquerda de cada cartão; tocar no texto cola. Removido o botão ×. `ClipboardSwipeRow.kt` e `ClipboardSwipeRules.kt` separam a interação Android da política de gestos testável: arraste horizontal em qualquer direção, eixo escolhido após o touch slop, limiar de 35% da largura (mínimo 72 dp), exclusão ao soltar, fundo vermelho durante o arraste, rolagem vertical/gesto cancelado sem exclusão. A ação acessível de dispensar permite excluir sem gesto físico.
- Desfazer a última exclusão por até cinco segundos, limitado ao prazo restante do item recente. Preserva a condição de fixado e a data de captura original, não ultrapassa os limites de entradas nem restaura duplicados/expirados. A limpeza completa requer segundo toque em quatro segundos, cancela o desfazer e preserva a semântica anterior de apagar recentes e fixados. Liberação do painel cancela callbacks e descarta a referência temporária. Captura, privacidade e preferências permanecem inalteradas.
- 36 arquivos Kotlin de produção, 3146 linhas físicas; serviço IME permanece com 372 linhas. SDK 36, assinatura, cinco APKs, workflow e motor ortográfico mantidos. SymSpellKt/VERO ainda não integrados, conforme prioridade visual aprovada.

Validação: 125 métodos Kotlin/JVM aprovados (117 anteriores + 8 novos), Kotlin 1.9.0/JVM 17 com adaptador JUnit local. Novos testes cobrem eixo, limiar, arrastes curtos, retorno, ambas as direções e restauração sem alterar TTL/limites. Não há SDK Android/Gradle local nem logs novos de CI: compilação, lint, renderização, gesto no aparelho, TalkBack, temas e medições continuam pendentes. A revisão visual é estática; nenhum teste instrumentado foi executado.

## Alpha.28 — configurações, atualizador e autocorreção

- Configurações divididas em `SettingsScreens.kt`, `SettingsComponents.kt` e `UpdateComponents.kt`. `MainActivity.kt` passou de 221 para 127 linhas físicas (-42,5%); mantidos textos, opções, chaves de preferências e layout. Altura das teclas continua com atualização ao arrastar, mas grava apenas quando muda o valor inteiro. Coleta do progresso da transferência respeita o ciclo de vida da Activity; o download continua independente da UI.
- Atualizador: a fase PAUSING substitui o sinal de pausa separado. Transição por compare-and-set decide entre pausa e verificação do APK completo, impedindo que uma pausa tardia sobrescreva a verificação. A retomada compara versão, URL/ABI, tamanho e digest. APK de tamanho incorreto é removido antes de retomar; se falhar a reverificação na instalação, tenta remover o APK inválido. Verificações de hash, pacote, versionCode e certificado continuam obrigatórias. A descoberta de releases não substitui mais a identidade da transferência corrente nem reutiliza o release descartado como resultado da busca. A pausa ainda pode aguardar o timeout da leitura de rede.
- Autocorreção: nove formas de acentuação e cinco erros explícitos adicionais (transferencia, dicionario, establidade, entre outros). A regra contextual de `corrigi` → `corrigir` usa o analisador compartilhado de contexto completo, evitando pistas de tokens estruturados ou truncados. Opções, níveis, caixa, undo e proteção de tokens preservados.
- 34 arquivos Kotlin de produção, 2.939 linhas físicas. Serviço IME permanece com 372 linhas. Nenhuma dependência, permissão, identidade de pacote, assinatura, configuração SDK ou workflow alterado.

Validação: 117 métodos Kotlin/JVM aprovados (113 anteriores + 4 novos), Kotlin 1.9.0/JVM 17 com adaptador JUnit local. Novos testes cobrem 14 regras explícitas, opções/caixa, contexto truncado/estruturado, identidade do artefato e decisão de conclusão com pausa. Os testes da transferência são de regras puras, não simulação de rede/corrida real. Sem SDK Android, Gradle ou logs de CI locais; Compose e integração do atualizador revisados estaticamente, não compilados. Build, lint, assinatura, download/pausa/retomada reais, corpus ampliado e medições de RAM/latência no aparelho pendentes.

## Alpha.27 — páginas de teclas, clipboard e edição segura

- `KeyboardPages.kt` passa a concentrar renderização das páginas alfabética, numérica, símbolos e emojis, atualização visual de maiúsculas, prévia, acentos e repetição de apagar. O serviço conserva a seleção da página, o estado de caixa e as operações de editor. Cancelamento dos gestos e popups ao mudar de sessão ou reconstruir a interface; ações de teclas e popups verificam a sessão ativa e a vinculação da View. Sem mudança intencional de layout, pesos, rótulos ou intervalos de repetição.
- `ClipboardPanel.kt` concentra somente a interface e o temporizador visual de expiração. O listener de captura continua no serviço, independente do painel e da visibilidade do teclado. A lista é reconstruída apenas quando o estado habilitado ou as entradas mudam; renovação de prazo sem alteração visual apenas reagenda a expiração. Liberação do painel cancela callbacks e descarta referências ao snapshot. Botões antigos e painel oculto não devem aceitar operações no editor. Mantidos histórico opt-in, limites, fixados, filtros sensíveis e colagem explícita.
- Exclusão de caracteres: quando `deleteSurroundingTextInCodePoints` é recusado, lê até dois elementos UTF-16 para evitar dividir pares substitutos (como emoji simples). Usa evento de apagar se o editor não expõe texto suficiente ou recusa a exclusão alternativa. Campos privados continuam sem leitura. Não é segmentação completa de grafemas, como emojis compostos.
- Autocorreção e sugestões compartilham a proteção à direita; aspas de fechamento, reticências e dois-pontos delimitados permitem correção, enquanto sufixos estruturados reconhecidos continuam protegidos. Sete erros explícitos novos: `correçao`, `sugestaoes`, `tecllado`, `desenvolvimetno`, `aplicaitvo`, `autocoreção`, `comfiguração`. Preservados opções, caixa, undo e política conservadora. A proteção é heurística.
- 31 arquivos Kotlin de produção, 2.855 linhas físicas. UaiImeService: 542 → 372 linhas (-31,4% nesta rodada). Nenhuma dependência, recurso, permissão, identidade de pacote, assinatura, configuração SDK ou workflow foi alterado.

Validação: 113 métodos Kotlin/JVM aprovados (108 anteriores + 5 novos), via Kotlin 1.9.0/JVM 17 com adaptador JUnit local. Os novos testes cobrem fallback de exclusão Unicode, rejeição de exclusão, início do texto, pontuação/aspas e sete erros explícitos. A extração de interface foi revisada estaticamente; sem SDK Android/Gradle local nem logs de CI, não foi possível compilar o app, executar lint, medir RAM/latência, validar assinatura ou testar a interface no aparelho. O workflow existente continua responsável pela geração de cinco APKs.

## Alpha.26 — estabilidade, memória e precisão de edição

- A fila de sugestões mantém uma consulta em execução, uma pendente e no máximo uma entrega agendada para a interface; invalidar/fechar elimina os dados pendentes. O serviço cancela apenas seus callbacks próprios durante a troca de editor, evitando deixar a entrega do worker bloqueada.
- O dicionário ampliado é carregado com sucesso apenas uma vez por processo, em thread de fundo; falhas permitem nova tentativa. O bloqueio de carregamento é separado do cache de sugestões. A base editorial de contingência continua disponível.
- Sugestões e autocorreção respeitam os tipos de editor de texto livre, as flags de privacidade, NO_SUGGESTIONS e AUTO_COMPLETE. A aceitação de sugestão revalida seleção, prefixo e até 24 caracteres à direita. URLs, identificadores, hashtags, números e sufixos estruturados não são substituídos quando reconhecidos; aspas e pontuação comuns continuam aceitas. A proteção é heurística, não uma análise completa de URLs em texto livre.
- Adicionadas nove grafias de erro explícitas (por exemplo digtiar, aplicatvio, travallho, tecldao, desenvolvimneto), preservando níveis, opções, caixa e reversão. Não foi adicionado modelo externo nem histórico de digitação.
- Repetição de apagar interrompida ao esconder o teclado, trocar editor, reconstruir a interface ou destruir o serviço; popups fechados nesses pontos. Linhas do painel do clipboard removidas no fim da sessão, sem apagar o histórico autorizado; listener de captura permanece ligado ao serviço conforme a configuração anterior.
- Extraídos `KeyboardViews.kt`, `KeyboardToolbar.kt` e `SuggestionStrip.kt`; `LexiconLoadGate.kt` coordena a carga do dicionário. UaiImeService: 576 → 542 linhas físicas; 29 arquivos Kotlin de produção, 2.762 linhas físicas. Não houve mudança intencional no design, no atualizador, nas permissões, assinatura, SDK ou workflow de cinco APKs.

Validação: 108 métodos de teste Kotlin/JVM (99 anteriores + 9 novos), todos aprovados com Kotlin 1.9.0/JVM target 17 e adaptador JUnit local. O teste de fila simulou 1.000 resultados enquanto a UI estava parada e verificou uma única entrega com o resultado mais recente; teste de carga concorrente com 16 chamadas verificou uma única carga bem-sucedida. São testes de lógica, não medições de RAM/latência no Android. Não há logs de CI da alpha.25 anexados, nem SDK/Gradle Android no ambiente local; build, lint, assinatura dos APKs, integração Android, corpus completo e teste no aparelho continuam pendentes. A parte Android extraída após os testes foi revisada estaticamente, mas não compilada. O workflow permanece responsável pela validação oficial.

## Alpha.25 — refatoração do motor ortográfico

`KeyboardLogic.kt` permanece a fachada utilizada pelo serviço, controlador, atualizador e testes. A base editorial, importação e índice ordenado foram extraídos para `LexiconIndex.kt`; `WordForms.kt` concentra normalização e preservação de acentos; `SuggestionRanking.kt` classifica prefixos e candidatos; `SpellingSearch.kt` contém buscas de uma e duas edições e a penalidade QWERTY. O cache e a troca atômica do índice permanecem na fachada, preservando o protocolo de geração e o processamento fora do bloqueio. Não foram alterados os limiares linguísticos, a interface, a autocorreção ou as permissões.

99 métodos Kotlin/JVM anteriores aprovados via adaptador JUnit local. Comparação entre os executáveis JVM da alpha.24 e alpha.25: 7.438 entradas derivadas do dicionário editorial (prefixos, caixa, acentos, erros e contextos), com resultados idênticos tanto na consulta direta quanto na consulta contextual quando disponível. Não é teste do corpus completo nem do Android. KeyboardLogic: 509 → 214 linhas físicas (-58,0%); 25 arquivos Kotlin de produção, 2.643 linhas físicas. O workflow, assinatura, cinco variantes de APK e SDK 36 permanecem inalterados. Build, lint e testes reais pendentes. Consulte `CONTINUIDADE.md` para retomar em outro chat.

## Alpha.24 — controlador de digitação

O `TypingController.kt` encapsula o estado de seleção, edição, autocorreção e reversão, colagem e aceitação de sugestões. O contrato `EditorPort` é independente do Android e pode ser testado com um editor simulado. `AndroidEditorPort.kt` adapta as operações ao `InputConnection` atual, sem armazenar conexões antigas no controlador. `UaiImeService.kt` continua responsável pela interface, atalhos, ciclo de vida, privacidade, configuração, ações IME e agendamento de sugestões.

A aceitação de sugestões confere novamente o contexto antes de alterar o texto, acompanha a posição prevista do cursor e tenta recuperar o prefixo caso o editor recuse a inserção. A recuperação é de melhor esforço, dependente da cooperação do editor. A colagem explícita não aplica autocorreção; troca de campo, movimentação e exclusão invalidam o estado de reversão quando necessário. Nenhum novo histórico de texto é criado. As regras linguísticas e a interface não foram modificadas.

99 métodos de teste Kotlin/JVM aprovados via adaptador JUnit local: 88 anteriores e 11 novos cobrindo correção/desfazer, mudança de seleção, campos privados, rejeição de edição, restauração de prefixo, sugestões antigas, exclusão Unicode e colagem. Não equivale a teste de integração Android; build, lint e comportamento no aparelho permanecem pendentes. Workflow, SDK 36, assinatura, cinco variantes de APK, atualizador e permissões mantidos.

Refatoração: 21 arquivos Kotlin de produção, 2.585 linhas físicas; UaiImeService caiu de 669 para 576 linhas (-13,9%). O projeto continua em um módulo Gradle. Próxima prioridade: separar o dicionário, ranking e correção ortográfica de KeyboardLogic; posteriormente dividir renderização e telas de configurações.

## Alpha.23 — precisão da autocorreção

`CorrectionContext.kt` centraliza a leitura de palavras completas do contexto, as proteções de sujeitos coordenados ou precedidos de preposição, pronomes de objeto precedidos de advérbios e a distinção entre pontuação e sufixos estruturados. As regras de acentuação contextual, concordância e omissão compartilham a extração de contexto. Exemplos preservados: `para eles tem`, `ela não a fabrica`, `eu já o publico`, `eu ainda os arquivo`; `Eles tem` → `Eles têm`, `a fabrica` → `a fábrica`. Não trata fragmentos como `@eles`, `site.eles` ou `id_eles` como sujeitos. Ao editar texto existente, `nao.` admite correção antes do ponto, mas `nao.com` não. As regras são heurísticas e não identificam todos os contextos ambíguos; quando há dúvida, preferem preservar a digitação. Não modifica a arquitetura de processamento, opções ou mecanismo de desfazer.

88 métodos de teste Kotlin/JVM aprovados via adaptador JUnit local (82 anteriores + 6 novos), incluindo contexto truncado, pontuação, pronomes, preposições, proteção de identificadores e desfazer. Build Android, lint e teste no aparelho pendentes. SDK 36, assinatura, workflow de cinco APKs, área de transferência e atualizador preservados; nenhuma nova permissão.

## Alpha.22 — palavras omitidas em frases

`PhraseCorrection.kt` adiciona regras locais e conservadoras para inserir conectivos omitidos, substituindo apenas a última palavra ao finalizar a digitação. Exemplos: `Eu preciso ajuda` → `Eu preciso de ajuda`, `Preciso dinheiro` → `Preciso de dinheiro`, `Eu gosto voce` → `Eu gosto de você`, `Tenho certeza que` → `Tenho certeza de que`, `Em relação isso` → `Em relação a isso`, `De acordo aquilo` → `De acordo com aquilo`. Em início de frase reconhecido, `Isso importante.` → `Isso é importante.` somente quando há pontuação final ou quebra de linha, sem texto não branco à direita. Não é revisão gramatical completa nem inserção livre de palavras; preserva as construções não reconhecidas e evita atuar sobre contexto cortado, tokens estruturados ou final de palavra em maiúsculas. Algumas frases ambíguas podem ainda ser interpretadas incorretamente.

As regras são ativadas nos modos Equilibrado e Agressivo quando a ortografia está habilitada. A opção de acentos é respeitada, incluindo preservação dos acentos já digitados. Desfazer imediatamente restaura a palavra original pelo mecanismo existente. Não foram introduzidos serviços externos, permissões, armazenamento de frases ou novas telas.

82 métodos Kotlin/JVM passaram com adaptador JUnit local (75 anteriores + 7 novos); incluem preposições, cópula em fim de frase, preservação de frases corretas, contexto truncado, opções, sequência de digitação e desfazer. O build Android e a validação com InputConnection no aparelho continuam pendentes. Workflow, SDK 36, assinatura, atualizador, área de transferência e cinco variantes de APK preservados. Refatoração: 18 arquivos Kotlin de produção, com a política de omissões separada do serviço Android.

## Alpha.21 — histórico com teclado fechado e concordância

Em Aparência → Barra de ferramentas → Histórico da área de transferência, habilite o histórico (continua desativado por padrão). O listener acompanha o ciclo de vida do serviço IME em vez da janela de digitação: esconder ou finalizar a visualização não o remove. Cada captura exige Uai como teclado padrão, histórico e atalho ativados, serviço em execução e ausência de editor privado conhecido. O listener é removido ao desativar o histórico/atalho ou destruir o serviço. Ao reabrir o teclado/painel, o último clip simples ainda disponível pode ser importado; a data de cópia fornecida pelo Android limita sua validade a uma hora. Reabrir não duplica nem renova automaticamente o prazo do mesmo clip. Limpar/remover não altera a área de transferência do Android; a deduplicação por timestamp permanece em memória até o processo terminar. Se o sistema encerrar o serviço ou restringir a coleta, não é possível recuperar todos os textos anteriores: o Android expõe somente o clip atual. Recentes em RAM, até 20; fixados locais, até 10. Conteúdos marcados sensíveis, URI/Intent, itens vazios ou acima de 4.096 caracteres continuam excluídos. Dados não marcados como sensíveis por outros apps podem escapar dessa proteção; não guarde senhas/códigos. Nenhum texto enviado à rede, nenhuma permissão adicional ou serviço de acessibilidade.

`AgreementCorrection.kt` contém regras locais de concordância para sujeitos e determinantes imediatamente anteriores: `Nós vai` → `Nós vamos`, `Eles está` → `Eles estão`, `Eu precisa` → `Eu preciso`, `As palavra` → `As palavras`, `Muitas coisa` → `Muitas coisas`. Funciona nos níveis Equilibrado e Agressivo com ortografia ativada; o modo Conservador preserva a política anterior. Respeita as proteções de contexto, opção de acentuação e desfazer. Não infere sujeito omitido, não corrige todas as construções e não altera palavras anteriores. Como regras heurísticas, podem interpretar frases ambíguas incorretamente; apagar desfaz a última correção.

75 métodos de teste Kotlin/JVM aprovados com adaptador JUnit local (66 anteriores + 9 novos). Os testes cobrem regras de concordância, limites, opções, desfazer, elegibilidade da captura, data de cópia, expiração e deduplicação; não simulam o Android ClipboardManager nem validam a entrega de callbacks em aparelhos. Teste manual: definir Uai como padrão, habilitar histórico, fechar o teclado, copiar três textos em sequência em outro app, voltar e conferir recentes; repetir com histórico desligado, outro teclado padrão, conteúdo marcado sensível e serviço encerrado. Build Android, lint e testes no aparelho pendentes. SDK 36, workflow de cinco APKs, assinatura e atualizador preservados. Refatoração: 17 arquivos Kotlin de produção, 2.461 linhas físicas, no mesmo módulo; novas políticas de captura e concordância separadas e testáveis. O serviço IME ainda concentra a interface e o ciclo de vida.

## Alpha.20 — acentos dependentes do contexto

A autocorreção continua ativada por padrão e atua na palavra que está sendo finalizada, não na frase inteira. A política contextual foi extraída para `ContextualCorrection.kt`. Exemplos: `Como voce esta?` → `Como você está?`, `eles tem` → `eles têm`, `ela vem` permanece, `nosso pais` → `nosso país`, `meus pais` permanece, `meu avo` → `meu avô`, `minha avo` → `minha avó`, `o publico` → `o público`, `eu publico` permanece. `estao` → `estão` independentemente de contexto. Para `e` → `é`, exige-se uma pergunta local reconhecida finalizada com `?` (como `O que e?`) ou texto já existente à direita com predicado confiável; `isso e aquilo` não é reescrito. A regra de `esta` considera sujeito e texto à direita quando disponível (por exemplo, preserva `ele esta semana` ao editar texto existente); enquanto a frase está sendo digitada, ainda não conhece palavras futuras. Não garante correção gramatical geral. A tecla apagar continua disponível para desfazer. A opção Corrigir acentuação desativa essas regras, inclusive no modo Conservador. A leitura do texto à direita para autocorreção e desfazer passou de 8 para 24 caracteres; não há armazenamento nem transmissão do contexto.

66 métodos Kotlin/JVM aprovados com adaptador JUnit local (60 anteriores + 6 novos). Testes abrangem maiúsculas, acentos combinantes, campos textuais simulados, palavras ambíguas, limites, preferências, pontuação e desfazer. A compilação Android e os testes de editor/IME no dispositivo permanecem pendentes (SDK/Gradle indisponíveis). Sem novas permissões. SDK 36, cinco APKs, assinatura e atualizador preservados.

## Alpha.19 — autocorreção local

Em **Digitação → Correção automática**, a autocorreção está ligada por padrão, com acentos e ortografia habilitados e nível Equilibrado. As substituições são avaliadas ao finalizar uma palavra com espaço, pontuação ou Enter; o teclado não reescreve a frase inteira. Exemplos: `nao` → `não`, `tambem` → `também`, `essa propra` → `essa própria`, `travalhe` → `trabalhe`, `concerteza` → `com certeza`. A regra contextual para `ele poderia atuar e corrigi` propõe `corrigir`; `ontem eu corrigi` é preservado. Algumas formas ambíguas, como `esta`, `e`, `secretaria` e `sabia`, não são convertidas indiscriminadamente. O contexto simples de artigo/possessivo resolve alguns substantivos (`uma duvida` → `uma dúvida`). Não há inserção de palavras omitidas nem revisão gramatical completa.

Conservador usa regras editoriais explícitas; Equilibrado acrescenta abreviações selecionadas, acentos únicos confiáveis do dicionário e correções aproximadas de uma edição com evidência forte; Agressivo relaxa limiares de frequência. Correções aproximadas só aproveitam candidatos já disponíveis da consulta de sugestões exatamente correspondente ao contexto atual, com checagem de frequência e distância, sem esperar o worker nem executar busca ortográfica nova na thread principal. Se a consulta não estiver pronta ou a barra estiver desativada, permanecem as regras explícitas e, conforme o nível, o índice de acentos. A palavra parcial não é completada automaticamente. A escolha pode ser imperfeita, sobretudo em nomes e vocabulário raro; desative a autocorreção ou use Conservador se necessário.

Desfazer: toque em apagar imediatamente após uma correção para restaurar a grafia original e remover o separador; o próximo separador preserva essa grafia se o cursor e os textos adjacentes permanecerem compatíveis. A restauração depende do editor e dos callbacks de seleção, não funciona após envio de ação e é descartada ao mudar de campo, mover cursor, editar ou ocultar o teclado. A autocorreção só ocorre em campos de texto elegíveis com seleção conhecida e recolhida; campos privados, senha, e-mail, URL, número, sem sugestões ou com autocompletar próprio são excluídos. Tokens com caracteres de estrutura à esquerda e palavra/identificador à direita são evitados; não é possível reconhecer todo endereço ainda incompleto digitado em campo comum. A substituição usa batch edit e valida o contexto, com recuperação de melhor esforço se um editor rejeitar a inserção depois de aceitar a exclusão. Sem histórico persistente de digitação, sem rede e sem novas permissões.

60 métodos Kotlin/JVM passaram com adaptador JUnit local (51 anteriores + 9 novos), incluindo frase simulada, acentuação, caixa, regras ambíguas, configurações, frequência sintética, limites e validação do conteúdo para desfazer. A integração Android não foi compilada nem testada neste ambiente (SDK/Gradle indisponíveis). Verificar no aparelho: WhatsApp/editor comum, envio via ação IME, digitação rápida, apagar imediatamente e redigitar espaço, mudança de cursor/seleção, campos privados e URLs, desativar opções e comparar os três níveis. Os cinco APKs continuam previstos no workflow existente.

Refatoração: `AutoCorrection.kt` concentra política linguística independente do Android; o serviço IME ainda coordena edição, ciclo de vida e estado temporário de desfazer. Próximo passo estrutural recomendado: extrair controlador de edição/autocorreção do serviço e adicionar testes de integração com InputConnection.

## Publicação
1. Extraia o ZIP do código-fonte e envie os arquivos à raiz do repositório público `drilemoz/UaiTeclado` (inclusive `.github`).
2. Execute `bash scripts/gerar-assinatura.sh` uma única vez em uma máquina privada com JDK e Python 3. Guarde o JKS e os secrets em backup seguro. Nunca envie esses arquivos ao GitHub. Os arquivos `secrets.example.*` são apenas modelos.
3. No GitHub, Settings > Secrets and variables > Actions > New repository secret, cadastre os quatro valores dos secrets locais.
4. Execute Actions > Android APK Release > Run workflow. O workflow também roda em alterações relevantes na main/master. Ele usa Ubuntu 26.04, provisiona Gradle 8.13, verifica o SDK 36 e Build Tools 36.0.0 já instalados (instala apenas os componentes faltantes), roda testes e lint, compila, valida a assinatura e publica diretamente cinco APKs no Release (sem artifact ZIP). Uma versão já publicada não é sobrescrita; incremente versionName e versionCode somente em `version.properties`, sincronize `app/src/main/assets/alsistemas/release-notes.txt` e atualize README, CHANGELOG e CONTINUIDADE. O Gradle lê as propriedades diretamente.
5. Baixe o APK do Release, instale, abra o aplicativo, habilite e selecione o teclado.

## Compilação local
JDK 17, Android SDK 36 e Gradle 8.13 instalados: `gradle :app:assembleDebug :app:testDebugUnitTest`. O workflow provisiona o Gradle diretamente; esta entrega não inclui o binário do Gradle Wrapper. Para releases locais, configure SIGNING_KEYSTORE_PATH, KEYSTORE_PASSWORD, KEY_ALIAS e KEY_PASSWORD.

## Atualizações
O app consulta releases públicas (inclusive alpha e beta) a cada 120 segundos em primeiro plano, sem token. Escolhe o APK pela ordem de ABIs suportadas do Android, com fallback para o universal. Exige nome e URL exatos do APK compatível, tamanho de até 100 MiB e SHA-256 do asset do GitHub. O download é interno, manual por padrão; a opção automática pode ser ativada nos ajustes. O popup mostra tamanho, percentual, velocidade e estado, e pode ser minimizado. A tela de atualizações permite pausar, retomar, excluir (desativa o download automático para evitar reinício imediato) e instalar. O arquivo parcial e a identidade do release persistem em armazenamento privado. A retomada exige HTTP 206 com Content-Range exato; se o servidor responder 200, o download recomeça. Se a rede falhar, o arquivo parcial é mantido. O trabalho continua enquanto o processo estiver vivo, inclusive ao fechar o popup; o Android pode encerrar o processo em segundo plano. Nesse caso, retome manualmente quando reabrir o aplicativo. Não há serviço de primeiro plano, instalação silenciosa ou reinício automático após morte do processo.

## Segurança e Play Protect
A permissão REQUEST_INSTALL_PACKAGES foi restaurada para solicitar a instalação por confirmação do usuário. O APK é validado por tamanho, SHA-256, pacote, versionName, versionCode e certificados iguais aos da instalação atual. O FileProvider é privado e expõe somente o diretório de APK verificado; a instalação continua sob controle do Android. Esta permissão pode influenciar a análise do Play Protect; não desative a proteção. Se houver classificação incorreta, use https://developers.google.com/android/play-protect/warning-dev-guidance. Preserve a mesma assinatura permanente. O código exato do atualizador do Uai Cortes não estava disponível; esta é uma implementação independente do fluxo solicitado, baseada na alpha.8 e na validação que existia na alpha.3.

Teste em aparelho: verifique release novo, pause no meio, feche popup, retome, interrompa rede, reabra o app após encerramento do processo, confira recomeço se HTTP 200, recuse APK inválido, teste autorização de instalação e confirme no instalador Android. A primeira instalação da alpha.9 precisa ser feita a partir do release publicado; versões anteriores não contêm o novo atualizador.

## Teste da área de navegação
Em Android 15/16, abra o teclado em um editor com navegação por três botões e por gestos, alterne letras, símbolos e emojis, e gire a tela. Confirme que a última linha e os ícones não ficam atrás da barra e que não há espaço duplicado. O padding utiliza os insets recebidos pela própria view IME, sem somar o inset do teclado do app hospedeiro.

## Alpha.18 — pontuação e espaçamento

As sugestões após vírgula, ponto e vírgula e dois-pontos passam a usar continuidades editoriais de oração, por exemplo `Olá, ` → tudo, como, bom; `Bom, ` → então, vamos, eu. O contexto anterior é interrompido por pontuação final e quebras de linha. Não sugere uma nova palavra imediatamente após símbolos ou números sem separador. Não há inserção automática de pontuação nem correção automática. Ao escolher uma sugestão, a regra preserva espaços e pontuação já existentes à direita do cursor; não altera caracteres posteriores. Maiúsculas são recalculadas ao apagar e retornar à página de letras, respeitando a configuração e as flags do editor.

51 métodos Kotlin/JVM passaram com adaptador JUnit local. No Android, verificar aceitação antes de vírgula/ponto/espaço já existente, retorno de símbolos após ponto, exclusão no início de frase, Caps Lock, campos privados e digitação rápida. Compilação e teste de integração pendentes.

### Estado da refatoração

13 arquivos Kotlin de produção, 2.035 linhas físicas, sem contar recursos, scripts ou testes. `UaiImeService.kt` (544 linhas) concentra montagem de teclas, popups, clipboard, ciclo de vida, entrada e sugestões. `KeyboardLogic.kt` (454) concentra índice, cache, normalização e busca ortográfica, além de utilidades de versão. `MainActivity.kt` (202) concentra telas e coordenação de atualizações; `UpdateTransfer.kt` (187) concentra a transferência. Já foram separados `EditorTextRules`, `ContextWords`, `LatestSuggestionWorker`, `ClipboardLogic`/`ClipboardHistory`, `TransferRules`, `ReleaseAssets`, `Updates` e `Prefs`. A divisão é por arquivos no mesmo pacote/módulo Gradle, não por módulos independentes. Prioridades: separar UI do IME e controlador de entrada/clipboard; dividir índice, ranking, correção e comparação de versões; decompor as telas Compose e a coordenação de atualizações. Manter testes de regressão antes de movimentações maiores; não há percentual objetivo de refatoração concluída.

## Alpha.17 — precisão das sugestões

O ranking conserva as frequências absolutas do corpus além da posição relativa. Quando todas as correspondências de prefixo medidas são raras (menos de 1.000 ocorrências), sem correspondência no vocabulário editorial nem regra de correção explícita, a busca de uma edição pode propor uma alternativa próxima com pelo menos 1.000 ocorrências e 20 vezes a maior frequência encontrada. A regra vale apenas para 5–20 letras sem acento explícito e penalidade de proximidade até 1 (teclas vizinhas, inserção, remoção ou transposição). A palavra original continua na primeira posição; a sugestão nunca altera texto automaticamente. Os limiares são heurísticos iniciais, não uma garantia de ortografia correta.

As completações por prefixo do dicionário e do contexto respeitam acentos já digitados, inclusive em representação Unicode combinante. As posições não acentuadas continuam flexíveis; regras de correção explícitas e a busca ortográfica mantêm seu funcionamento. Normalização NFC evita sugestões equivalentes ao original e preserva maiúsculas. 45 testes Kotlin/JVM aprovados, com cinco novos métodos para acentos, contexto, grafias raras e evidência insuficiente. Teste em aparelho com corpus completo: confira `café`, `CAFÉ`, `teclaso`, `mensagwm` e `café da má`; compare precisão e latência em uso real. A compilação completa permanece pendente.

## Alpha.16 — processamento de sugestões em segundo plano

A leitura do trecho atual do editor permanece na thread principal; somente o processamento do motor é enviado a uma thread dedicada. A fila guarda no máximo uma consulta em execução e uma pendente, substituindo a pendente pela mais recente. A consulta em execução pode terminar, mas seu resultado é descartado se outra consulta ou alteração de ciclo de vida o invalidar. A barra é limpa quando a palavra muda e o resultado ainda não está disponível; aceitar sugestão continua exigindo revalidação do editor. O cache mantém 128 entradas e usa bloqueio curto, sem manter o bloqueio durante a pesquisa no índice imutável. Gerações impedem uma consulta antiga de repor texto no cache após sua limpeza ou a troca de dicionário. Não há aprendizado de histórico nem transmissão de texto pelo motor.

40 métodos de teste Kotlin/JVM passaram usando adaptador JUnit local; seis novos métodos cobrem descarte de resultados em trânsito, troca de campo, fila limitada, encerramento, recuperação de falhas e invalidação do cache. Em cenário simulado de 1.000 solicitações antes da execução do worker, somente a última foi calculada. Não mede a velocidade real do teclado. Testes Android pendentes: digitar e apagar rapidamente, mover cursor, selecionar texto, alternar apps e campos de senha, ocultar/reabrir teclado, trocar layout e abrir/fechar clipboard. Verificar se a barra não exibe resultados antigos, se a digitação não trava e medir latência/consumo de memória no aparelho. O build completo depende do SDK Android e do dicionário preparado no workflow.

## Alpha.15 — proximidade das teclas

A correção local de uma ou duas edições combina a posição no ranking de frequência com penalidades baseadas na geometria aproximada do QWERTY. A matriz de vizinhança é pré-calculada em unidades de meia tecla; por exemplo S/D e X/C são próximas, S/P não. Transposições também recebem menor penalidade. O ranking de frequência continua relevante, inclusive para palavras mais distantes. A geometria é estática e não utiliza coordenadas de toque. A palavra original e as regras de prioridade anteriores foram preservadas. Os limites de busca da alpha.13 permanecem.

34 métodos Kotlin/JVM aprovados com adaptador JUnit local. A comparação isolada de 1.000 consultas sem cache e 50.782 entradas sintéticas, após aquecimento, obteve mediana de 1,627 ms (alpha.14) e 1,003 ms (alpha.15); p95 de 2,222 e 1,369 ms, respectivamente. Uma única medição por versão não garante o mesmo ganho em outras máquinas. Teste no Android: digite `teclaso`, `texlaso`, `biccleta`, `mensgaem` e `voce`; confira a posição das sugestões, caixa, acentos e aceitação manual. O corpus real pode produzir alternativas diferentes. Build Android e teste visual/latência no aparelho pendentes. Nenhuma nova permissão ou função de interface; atualizador e cinco APKs preservados.

## Alpha.14 — barra de ferramentas e área de transferência
Em Aparência → Barra de ferramentas, é possível ocultar/exibir independentemente o globo, o atalho da área de transferência e a engrenagem. O ícone de clipboard aparece por padrão. O painel substitui a área de teclas e sugestões, mantendo a altura correspondente ao layout ativo e preservando os insets e a barra inferior. O botão Voltar ou o ícone permite voltar à digitação.

Colar atual delega a operação ao editor Android sem capturar o conteúdo para o histórico. O histórico opcional vem desligado. Na alpha.14, o teclado guardava apenas textos simples copiados enquanto estava visível em campo não privado e com o atalho ativo; a alpha.21 amplia a captura conforme descrito acima. Guardar atual permite adicionar explicitamente um texto já copiado, inclusive quando o teclado estava fechado. Recentes ficam apenas em RAM (máximo 20, uma hora a partir da última captura, ou até o processo terminar); até 10 textos fixados ficam em SharedPreferences privadas, sem criptografia adicional, até desafixar/remover/limpar. Limite de 4.096 caracteres por item; itens maiores, vazios, URI/Intent e clips marcados como sensíveis são ignorados. A proteção depende das marcações do Android e dos apps de origem; não guarde senhas ou códigos. Em campos privados, painel e coleta são desativados. Desativar o histórico elimina recentes e fixados. Limpar o histórico não altera a área de transferência do sistema. Nenhum conteúdo copiado é enviado à rede.

Teste no aparelho: confira altura com navegação por gestos/três botões, modo escuro e claro; alterne os três atalhos, abra o painel com histórico desligado, teste Colar atual em vários editores, ative histórico, copie textos com teclado visível, use Guardar atual após copiar com teclado fechado, verifique duplicação, fixação após reinício, exclusão e expiração; desative o histórico e confirme limpeza. Teste campo de senha e clips com a marca de sensibilidade; confira que não há captura/preview. Os 30 métodos de teste JVM (7 novos da lógica de histórico e 23 anteriores) passaram; a integração Android, a compilação completa e o comportamento visual ainda dependem de teste real.

## Alpha.13 — correção de dois erros

- Busca aproximada de distância dois (Optimal String Alignment) percorrendo grupos de prefixos do índice existente e reutilizando linhas de distância. Não gera todas as combinações de duas alterações e não cria um segundo dicionário.
- Somente palavras desconhecidas de 6 a 16 letras e somente quando sobram posições após as alternativas anteriores. Limite de 12.000 grupos visitados por consulta; resultados podem ser incompletos quando o limite é atingido. Palavras curtas, conhecidas ou com sugestões suficientes não acionam essa etapa. O ranking de uma edição permanece prioritário.
- Exemplos na base local: `biccletx` → bicicleta; `menssagme` → mensagem; `computdorx` → computador; `atualizcxo` → atualização. Aceitação manual, caixa e acentos preservados. O corpus pode conter grafias informais, e as alternativas reais podem variar por frequência.
- 23 métodos de teste Kotlin/JVM passaram com adaptador JUnit local. Medição isolada: 1.000 consultas de dois erros, cache limpo, índice sintético de 50.782 entradas e JVM aquecida: mediana 1,557 ms; p95 2,096 ms; máximo 6,874 ms. Não é uma medida de latência no celular. O motor ainda executa as consultas na thread do IME; a busca é limitada, mas o desempenho no aparelho ainda deve ser validado.
- Sem alterações de permissões, interface, atualizador, assinatura, SDK 36 ou workflow de cinco APKs. Gradle/SDK Android indisponíveis localmente; compilação e teste real pendentes.

## Alpha.12 — expansão contextual

- `ContextWords.kt` contém 297 regras editoriais de português brasileiro (antes 48), cada uma com três possíveis continuidades. São regras manuais, não probabilidades treinadas em corpus de frases.
- Exemplos: `preciso de` → ajuda, tempo, dinheiro; `fim de` → semana, ano, mês; `café da` → manhã, tarde, padaria; `estou com` → fome, sono, dúvida.
- Contextos sem acento são reconhecidos por chaves normalizadas únicas quando não existe correspondência exata. Para prefixos, considera primeiro o contexto de duas palavras e depois o de uma palavra; preserva correções explícitas e acentos, sem substituir automaticamente.
- 20 métodos de teste Kotlin/JVM aprovados com adaptador local de asserções JUnit. Build Android e medição no aparelho pendentes. Atualizador, cinco APKs, workflow e assinatura não foram alterados.

## Alpha.11 — contexto local e APKs por arquitetura

- Sugestões por até duas palavras anteriores: regras editoriais de combinações frequentes, não um modelo treinado em corpus de frases. O contexto vem de até 96 caracteres antes do cursor, sem armazenamento ou transmissão. Mantém correções de ortografia e acentos e não substitui automaticamente. Contexto e prefixo são revalidados ao tocar na sugestão; troca de editor e campos privados mantêm as proteções anteriores.
- O Gradle gera cinco APKs independentes: universal (`UaiTeclado-v<VERSÃO>.apk`, nomenclatura a partir da beta.6), `-armeabi-v7a.apk` (ARM 32 bits), `-arm64-v8a.apk` (ARM 64 bits), `-x86.apk` (Intel 32 bits), `-x86_64.apk` (Intel 64 bits). Até a beta.5 eram utilizados nomes legados; a beta.6 adota o prefixo singular e uma nova identidade Android. Todos usam a mesma identidade, assinatura e versionCode, adequados para distribuição direta pelo GitHub, não publicação de múltiplos APKs no Google Play.
- O script `scripts/preparar-apks.py` usa o metadado de saída do AGP e exige as cinco variantes, verifica versões, dicionário e bibliotecas por ABI. O workflow verifica a assinatura de cada APK antes de publicar. Como o app é predominantemente Kotlin/Compose, não há promessa de economia de tamanho ou aumento de velocidade por ABI; o efeito depende das bibliotecas nativas presentes no build.
- O atualizador escolhe a primeira variante válida conforme `Build.SUPPORTED_ABIS`, ou o universal; continua exigindo SHA-256, pacote, versão e assinatura. Instalação confirmada pelo Android. Mesmos quatro Secrets e SDK 36.
- Validação local: 17 métodos Kotlin/JVM com adaptador JUnit, mais testes sintéticos do empacotamento. Compilação AGP, publicação, testes reais dos APKs e desempenho no dispositivo continuam pendentes.

## Correção ortográfica local (alpha.10)
- Expansões editoriais de abreviações e erros comuns do português brasileiro, inclusive expressões com espaços (vc → você, tbm → também, concerteza → com certeza).
- Busca de candidatos a uma edição de distância (inserção, remoção, substituição e transposição adjacente) para palavras normalizadas de 4 a 20 letras, somente quando não há correspondência exata normalizada e sobram vagas na barra. Consultas binárias ao índice já existente, classificação por frequência e cache LRU mantido; sem índice adicional ou busca recursiva.
- A palavra digitada permanece na primeira célula; sugestões de prefixo e acentos continuam disponíveis; a correção editorial tem prioridade. Nenhuma substituição automática, alteração de permissões ou transmissão de texto.
- A base de frequência não é um léxico ortográfico revisado: erros já presentes no corpus podem limitar a busca aproximada. Não há correção genérica de duas ou mais edições nesta versão.
- Validação local em Kotlin/JVM: 13 métodos de teste do projeto executados com adaptador local de asserções JUnit, inclusive regressões de atualização e dicionário. Medição de 2.000 consultas com cache limpo e JVM aquecida, índice sintético de 50.783 entradas: mediana 0,056 ms, p95 0,140 ms. Não representa a latência do IME no Android nem a base real do corpus. Gradle/SDK Android indisponíveis neste ambiente; build e testes no aparelho pendentes.
- Teste no aparelho: digite vc, tbm, menssagem, mensgem, mensgaem, mensagwm, coracoa e concerteza; confira as alternativas e aceite manualmente. Teste maiúsculas, cursor no meio de uma palavra, senhas e seleção de texto.

## Dicionário por frequência (alpha.8)

- Base FrequencyWords pt_br (OpenSubtitles 2018), revisão fixa `525f9b560de45753a5ea01069454e72e9aa541c6`, licenciada CC BY-SA 4.0. A lista original tem 50.000 registros; 49.919 passam pelo filtro de caracteres, comprimento e duplicatas na inspeção da fonte. Não é um dicionário ortográfico revisado: pode conter nomes, estrangeirismos e grafias informais.
- O GitHub Actions executa `python3 scripts/preparar-dicionario.py` antes da compilação, confere o SHA-1 do objeto Git e valida a quantidade, gera `app/src/main/assets/lexicon/pt_br.tsv` e verifica se o APK contém o arquivo exato. Não há download no dispositivo. O arquivo integral não está no ZIP-fonte; é obtido durante o build. Para build local, execute o mesmo script (ou use `--source` com a cópia original exata). Sem o asset, a versão usa o vocabulário básico anterior.
- Carregamento do dicionário em thread de trabalho; o índice anterior fica disponível enquanto carrega. Frequências reais ordenam as alternativas de prefixo, mantendo prioridade para correspondências exatas e correções de acento. O vocabulário editorial anterior é preservado como complemento. Cache é invalidado na troca de índice. Sem autocorreção, novos recursos ou permissões.
- Créditos e licença da base em `app/src/main/assets/lexicon/NOTICE.txt` (incluído no APK).
- A preparação integral e a compilação Android ainda precisam ser verificadas no GitHub Actions. Os testes locais usam amostras e uma base sintética de grande volume, não o arquivo integral.

## Otimização de digitação (alpha.7)
- Índice por prefixo normalizado, ranking editorial preservado e seleção dos dois melhores candidatos sem ordenar a lista de resultados. Cache LRU de 128 consultas, em memória apenas, limpo ao iniciar/encerrar a sessão de entrada. A pesquisa continua na thread do IME; não há tarefas de rede ou escrita em disco para sugestões.
- Agrupamento de chamadas de atualização com janela de 12 ms, sem adiamento indefinido; três células da barra reutilizadas e revalidação do editor ao aceitar uma sugestão. Mudanças de caixa atualizam apenas os rótulos e a ação de cada letra consulta a caixa vigente.
- Prévia de tecla reutilizada; libera popups e callbacks quando o teclado termina a sessão. Sem novas permissões, recursos ou vocabulário.
- Validação local: Kotlin/JVM, 8.151 entradas comparadas com alpha.6 (prefixos, variantes de caixa e acento), resultados idênticos; limite e limpeza do cache verificados. Teste comparativo aquecido, 12.500 consultas repetidas, mediana de três rodadas: alpha.6 83,33 ms; alpha.7 1,19 ms. Mede somente motor em JVM de desktop, não latência Android nem busca fria. Build Android, lint e testes no aparelho pendentes.
- Teste no aparelho: digitar rapidamente, apagar mantendo pressionado, trocar maiúsculas/acentos/símbolos, conferir prévia, tocar sugestões durante digitação rápida, mover cursor, selecionar texto, alternar editores e senhas e reabrir o teclado. Conferir também navegação por gestos e três botões.

## Limitações da alpha
Sugestões por prefixo com vocabulário ampliado, busca tolerante a acentos, correções manuais e automáticas e opções de capitalização; emojis em painel inicial; com área de transferência opcional, sem voz, swipe, dicionário personalizado ou modo de uma mão. O teclado não registra histórico de digitação nem transmite texto digitado ou copiado. O serviço usa um pequeno trecho antes do cursor e verifica o caractere seguinte e a seleção para sugestões, exceto em campos de senha ou sem aprendizado. A interface é inspirada no iOS, não uma cópia exata; precisa de teste em dispositivo para validar insets, popups e compatibilidade com editores.

## Identidade e assinatura

Aplicativo: Uai Teclado. Pacote: `alsistemas.uaiteclado`. Repositório previsto: `drilemoz/UaiTeclado`. Preserve os quatro Secrets já gerados, inclusive o alias real da chave existente. O padrão para geração de uma chave nova é `uai-teclado`; não regenere a chave permanente. Caso tenha instalado uma compilação com o pacote antigo, o Android reconhecerá este pacote como outro aplicativo.