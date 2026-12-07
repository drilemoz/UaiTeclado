# Homologação do motor de escrita — 0.8.0 (183)

Estado: **não executada no Android**. Este roteiro amplia o de 0.7.0, que permanece válido para regressões. Use dados sintéticos e registre versão do Android, aparelho, aplicativo, configurações e resultado observado. Não use senhas reais.

## Build, atualização e distribuição

- Rodar o workflow Android APK Release (Gerar APK), com corpus real, testes JVM reais, lint, build e assinatura permanente; conferir os quatro ABIs e universal, versão 0.8.0 e código 183.
- Instalar sobre a versão já utilizada sem apagar dados; confirmar preferências, temas, dicionário pessoal, atalhos, aprendizado, histórico e área de transferência. Fazer backup voluntário antes de testar importação.

## Matriz funcional (todos pendentes em aparelho)

| Área | Cenário | Esperado |
|---|---|---|
| Dicionário | Digitar palavras regionais e técnicas sem internet | Sugestões locais; não exigir Gemini |
| Autocorreção | `nao`, `computdaor`, grafias válidas e nomes | Respeitar modos; variantes manuais não viram correções silenciosas; desfazer |
| Espaçamento | `tele fone`, `naofunciona`, `bom   dia` | Escolher correção e pressionar Apagar: restaurar original e preservar texto à direita |
| Espaçamento e cursor | Selecionar, digitar depois da correção ou mover cursor | Não desfazer uma edição anterior; comportamento normal de Apagar |
| Pontuação | `Olá amigo`, `Como você está`, `Lembrete`, `Não sei... ` | Sugestão manual, aceitação e desfazer |
| Gramática | `Vou a escola`, `Eles vem`, `Espero que você está` | Sugestão manual contextual; preservar uso válido e significado |
| Conflitos | Sugestões gramaticais, espaçamento, dicionário pessoal e autocorreção em mesmo contexto | Só aplicar a escolha correta; nenhuma aprendizagem indevida |
| Toques | Teclas vizinhas, bordas, acentos e deslize | Sem mudança automática de tecla; alternativa manual e latência aceitável |
| Frases | `eu pretendo comprar `, `vou tomar um cafe` | Menu expandido apresenta continuações; três slots e 13 opções totais |
| Aprendizado | Habilitar, escolher/rejeitar previsões, exportar, limpar, importar | Dados locais; importação validada; arquivo não criptografado; correções importadas começam manuais |
| Retenção | Digitar rapidamente, mudar campo ou contexto durante consulta, alterar configurações | Nada obsoleto é inserido; barra limpa em contexto incompatível; medir cintilação |
| Privacidade | Senha, número, endereço, pesquisa, modo sem aprendizado | Respeitar políticas de cada campo; sem gravação indevida |
| Recursos anteriores | Voz, emojis, clipboard, temas, tradução, IA, atualização, modos flutuante/uma mão e deslize | Teste de fumaça; comparar versão anterior |

## Medições

Comparar 0.7.9 e 0.8.0 no mesmo dispositivo, mesmo APK/ABI, corpus e preferências; incluir 0.7.0 como referência histórica se disponível. Registrar carregamento frio, memória após estabilização, CPU, latência visual p50/p95, bateria e cintilação, com sequências sintéticas idênticas. Separar medições com aprendizagem ativada e desativada e com teclado flutuante e padrão. Não extrapolar microssegundos de JVM para a latência Android. Não declarar homologação sem logs e observações reais.
