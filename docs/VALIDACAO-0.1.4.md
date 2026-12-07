# 0.1.4 (122)

Base: 0.1.3 (121). Sem novas dependências, mudanças de identidade, assinatura ou workflow.

- Reconhecimento em segmentos, reinício automático após resultado final (350 ms), até duas novas tentativas por silêncio, máximo de 60 s por pedido e cinco minutos por sessão. Não é captura ininterrupta: pode haver lacunas entre pedidos.
- Resultados parciais em composição Android com cursor conhecido; em cursor desconhecido, prévia no painel e inserção final. Editor que rejeita composição encerra o ditado, sem repetir uma operação possivelmente aplicada.
- Parar solicita resultado final; fechar, editar manualmente ou trocar de campo encerra o reconhecimento e preserva texto já visível. Se houver falha/reinício após parcial, o parcial visível é preservado; não há recuperação de áudio perdido.
- A intensidade usa RMS fornecido pelo serviço. Pontuação desligada por padrão, preservada entre sessões. Fallback para reconhecedor padrão quando idioma local indisponível; esse serviço pode usar rede.
- 51 testes Python executados individualmente, 10 verificações Kotlin isoladas de normalização e espaçamento. Não equivalem à compilação Android nem testam os callbacks do reconhecedor.

## Homologação pendente

1. Compilar no GitHub Actions; verificar cinco APKs e instalação sobre 0.1.3.
2. Em Android 12, testar permissão, voz local/padrão, pausas, silêncio, falha de rede e recuperação.
3. Digitar várias frases; confirmar que revisões parciais não duplicam texto, inclusive com cursor e seleção existentes. Testar editores que rejeitam composição e callbacks atrasados.
4. Parar durante fala, durante conversão e entre pedidos. Fechar teclado, trocar aplicativo/campo, pressionar tecla ou mover cursor durante parcial. Conferir ausência de inserções tardias, proteção de senha e campos privados.
5. Alternar pontuação durante ditado, testar números decimais e palavras compostas. Conferir interface em retrato/paisagem, contraste e escala de fontes.
6. Testar duração máxima, lacunas entre segmentos e consumo de bateria. Comandos de voz e integração opcional com IA ficam para versões posteriores.
