# Uai Teclado — próxima rodada (homologação do aprendizado e beta)

Continue exclusivamente do ZIP `UaiTeclado-v0.1.0-beta.6-source.zip` (versionCode 64). Leia CONTINUIDADE.md, README.md, docs/VALIDACAO-BETA6.md, docs/VALIDACAO-BETA5.md, docs/VALIDACAO-BETA4.md, docs/VALIDACAO-BETA3.md, docs/VALIDACAO-BETA2.md, docs/VALIDACAO-BETA1.md, docs/VALIDACAO-ALPHA58.md, docs/VALIDACAO-ALPHA57.md, docs/VALIDACAO-ALPHA56.md, docs/VALIDACAO-ALPHA55.md, docs/VALIDACAO-ALPHA54.md, docs/VALIDACAO-ALPHA53.md, docs/VALIDACAO-ALPHA52.md, docs/VALIDACAO-ALPHA51.md e este documento. Analise arquivos reais, não recrie. Confirme CI da beta.1, alpha.58, alpha.57 e das versões anteriores ainda sem confirmação e teste no aparelho o aprendizado adaptativo, seleção explícita, desfazer, privacidade, modo seguro, dicionário pessoal e limpeza. Não aumente o escopo antes da homologação. Beta.1 é candidata à homologação, não validada no Android. Beta.7, se necessária, deve usar versionCode 65 ou superior e focar regressões. A beta.2 ajustou o visual para ficar mais próxima do exemplo e suavizou a vibração, mas isso ainda não foi homologado em aparelho.

Prioridade absoluta: validar substituição Gemini no ChatGPT com e sem anexo, texto selecionado, frase, copiar resultado sem nova rede, desfazer, cancelamento, mudança de editor e privacidade. A alpha.51 permite uma releitura estritamente condicionada a snapshot anterior conhecido, sem repetir commit; trata marcador U+FFFC como objeto que não pode ser enviado/substituído. Não afirme que isso representa anexos reais do ChatGPT sem teste. Se falhar, analise evidências reais e não relaxe proteção. Preserve interface compacta, consentimento de primeiro uso e IA desativada por padrão. Motor offline e clipboard independentes.

Preserve SDK 36, minSdk 26, applicationId `com.alsistemas.uaiteclado`, assinatura permanente, quatro Secrets, workflow único, cinco variantes, `https://alsistemas.iguatama.online`, todos os recursos existentes e segurança do atualizador. Não introduza funções novas antes de estabilizar. Mantenha versão/código, README, CHANGELOG, CONTINUIDADE, release-notes e ZIP integral. Apresente testes efetivos e limitações; consulte os resultados efetivos em docs/VALIDACAO-BETA5.md e docs/VALIDACAO-BETA3.md; nove testes com bibliotecas reais ficaram pendentes no ambiente local. Não alegue compilação Android, desempenho, chamadas reais Gemini ou testes de aparelho não executados.

Verificar o campo de pesquisa da captura: identificar sinais reais do EditorInfo sem registrar texto, testar buscas compatíveis e bloqueadas, ausência de autocorreção/aprendizado/Gemini e seleção manual. Validar priorização após uma escolha e auto após três em texto normal. Não ignorar bloqueios explícitos ou privacidade.

Homologar aprendizado contextual: opção desligada por padrão, requer frequência ativa; três ocorrências, persistência local, limpeza e bloqueios. Confirmar que não aprende colagens, sugestões aceitas, correções automáticas ou pares entre editores. Preservar prioridade linguística e não usar previsão pessoal na autocorreção.

Homologar precisão da alpha.55: testar duplicações, omissões, inversões e letras vizinhas; comparar correção aproximada no modo forte com grafias raras do corpus e alternativas de acentos. A busca de duas edições não mudou. Priorizar build real e medir falsos positivos em amostras representativas antes de ampliar o motor.

Homologar o novo botão Colar à direita do Gemini: testar texto copiado com teclado fechado, histórico desligado, seleção, clipboard vazio, campos privados, rejeição, temas e telas estreitas. Verificar que não aprende conteúdo colado nem repete a ação. O retorno nativo confirma solicitação, não inserção. Validar as seis regras ortográficas novas.

Homologar concordância de «a gente» no início visível de frase, com/sem advérbios, proteção de contexto truncado, sujeitos coordenados e palavras protegidas. Conferir «por quê?» versus «por que ...», modo seguro, acentos, ortografia, desfazer e amostras de texto coloquial. Não ampliar regras antes de validar falsos positivos.


Homologar a beta.1 visualmente: teclado totalmente branco, sem globo, contraste suficiente entre teclas, bordas visíveis, painéis Gemini/clipboard também claros e prévia de Ajustes idêntica à aparência do IME. Confirmar que a remoção do globo não deixou espaços, preferências órfãs ou regressões na barra inferior.

Confirmar separadores cinza visíveis, contraste da confirmação de exclusão e distribuição dos atalhos em telas estreitas e largas. O seletor na navegação do Android não pertence ao teclado. Validar as cinco variantes e atualização alpha.58 → beta.1 sem perder configurações, aprendizado ou assinatura. Não publicar como estável sem homologação.


Homologar especificamente a beta.2 no aparelho: verificar se o teclado está menos exagerado, visualmente mais próximo do exemplo enviado, com base cinza-clara suave, teclas brancas e especiais azuladas. Validar se a toolbar está discreta, se os painéis Gemini/clipboard combinam com o teclado e se a vibração ficou mais curta e macia; se ainda estiver dura, ajustar apenas a intensidade/duração, sem aumentar escopo.

Homologar beta.3: toolbar superior em todos os painéis, teclas mais largas, cor de pressão, sugestões e altura de painel sem salto, som desligado sem clique nativo, vibração desligada e ligada (inclusive acentos), configuração global de haptics e aparelhos diferentes. CLOCK_TICK usa ajuste do fabricante; não alegar duração/amplitude medida.


Homologar especificamente a beta.4: a barra de atalhos deve aparecer abaixo das teclas, não acima. Conferir a ordem IA, Colar, Emoji, Área, Ajustes, e validar se os rótulos pequenos estão legíveis e se Colar/Área ficaram suficientemente distintos no uso real. Não ampliar escopo antes de confirmar isso.


Nome público oficial: Uai Teclado (singular). A beta.6 já migrou integralmente para o singular: manter applicationId e namespace `com.alsistemas.uaiteclado`, prefixo `UaiTeclado-v`, assinatura permanente e quatro Secrets existentes. Instalar como novo aplicativo, configurar novamente e validar seleção do IME, Core e atualização futura dentro do novo pacote. Não tentar atualizar diretamente a instalação anterior.
