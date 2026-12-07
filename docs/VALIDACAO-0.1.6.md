# Validação 0.1.6 (124)

Base: ZIP 0.1.5 (123). SDK 36 e minSdk 26 preservados.

- 51 testes Python executados individualmente e aprovados. A primeira execução revelou dois testes de estrutura da tela de aparência; a nova seção foi extraída em componente próprio, preservando a estrutura original. Nova execução aprovada.
- 12 verificações Kotlin isoladas executadas com kotlinc: seleção de modo, elegibilidade, limites e fallback. Testes JUnit equivalentes adicionados; execução Gradle pendente.
- Verificação de versão, integridade ZIP e workflow original.
- Não há SDK/Gradle configurado neste ambiente; sem compilação Android ou acesso real ao Gemini nesta validação.

## Homologação necessária

1. Natural: confirmar composição parcial, pontuação ligada/desligada e comandos.
2. Corrigido/Inteligente: habilitar Gemini e consentimento de escrita, selecionar modo, ditar uma frase; conferir inserção automática e estatísticas de uso.
3. Desligar rede ou usar chave inválida: confirmar texto original quando o editor permanecer estável; em campo sem snapshot confiável, revisão não é enviada.
4. Mudar cursor/campo, fechar teclado ou cancelar durante revisão: nenhuma resposta tardia deve ser inserida. A frase pendente pode ser descartada.
5. Parar enquanto revisa: aguardar o resultado e finalizar. A captura pausa durante a revisão (até 12 s), portanto não falar até voltar a ouvir. Verificar lacunas e consumo em uso real.
6. Confirmar bloqueios de privacidade e que comandos não passam por IA. O modelo pode alterar sentido mesmo com instruções restritivas; revisar antes de enviar a mensagem.
