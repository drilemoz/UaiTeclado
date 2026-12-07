# Validação — 0.1.2 (120)
Base: ZIP 0.1.1 (119), commit 40132172acf32a49099531e025908e9ab15f752d.

- Ditado pt-BR por SpeechRecognizer; sessão única de até 60 segundos, resultados parciais conforme serviço, inserção explícita do resultado final. Reconhecimento local quando disponível no Android 12+, sem fallback automático para rede se o modelo local falhar. Nos demais casos, serviço padrão pode usar rede.
- Primeiro toque solicita autorização em Activity privada; após voltar ao editor, tocar novamente. Sem gravação automática ou armazenamento de áudio pelo Uai. Campos privados, pesquisa, endereços e outros campos não elegíveis não recebem o atalho.
- Cancelamento e invalidação de callbacks na troca de editor, mudança de seleção, ocultação, desativação do recurso e encerramento. Painel substitui temporariamente as teclas. Não envia ao Gemini. Pontuação depende do reconhecedor; comandos personalizados, intensidade visual e ditado contínuo não implementados.
- SDK, dependências e workflow inalterados. Metadados sincronizados; 51 testes Python existentes aprovados. Novo teste JUnit do atalho incluído; build Android e suíte JUnit não executados por ausência de Gradle/SDK.

## Homologação no aparelho
1. Abrir campo de mensagem, tocar em Voz, autorizar, voltar ao campo e tocar novamente.
2. Ditar em português, conferir parcial e final, concluir e inserir uma única vez; testar cancelar, silêncio, timeout e ausência de serviço.
3. Testar negar/revogar permissão, mudar campo/cursor, fechar teclado durante fala, senhas, PIN, campos sem aprendizado e desativar atalho em Aparência.
4. Testar Android 12 com e sem modelo pt-BR instalado; conferir comportamento offline e disponibilidade do microfone; validar Android 8–11 com serviço padrão.
5. Verificar oito atalhos em telas estreitas, regressões de autocorreção e publicação dos cinco APKs no CI.
