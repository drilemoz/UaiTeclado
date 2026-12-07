# Segunda fase — motor de escrita (0.7.1–0.8.0)

Cada entrega incrementa versionCode, conserva SDK 36, assinatura, workflow e recursos anteriores, executa testes disponíveis e entrega ZIP completo. O Gemini permanece opcional e a digitação cotidiana local. Não confundir metas com homologação real.

| Versão | Etapa | Estado |
|---|---|---|
| 0.7.1 (174) | Dicionário editorial com pelo menos 10 mil entradas | Implementada; homologação pendente |
| 0.7.2 (175) | Espaçamento: palavras separadas e coladas, espaços duplicados, proteção de números, URLs e códigos, ambiguidades manuais | Implementada; homologação pendente |
| 0.7.3 (176) | Pontuação contextual: vírgulas, perguntas, vocativos, conectivos, aspas, parênteses, reticências, dois-pontos e desfazer | Implementada; homologação pendente |
| 0.7.4 (177) | Autocorreção: caminhar para 3 mil regras, acentos, inversões, omissões e duplicações, falsos positivos | Implementada; homologação pendente |
| 0.7.5 (178) | Precisão dos toques: coordenadas, bordas, vizinhança, adaptação e rapidez | Implementada; homologação pendente |
| 0.7.6 (179) | Previsão de frases: caminhar para 5 mil contextos, combinações e menu expandido | Implementada parcialmente quanto à meta editorial (2.850/5.000); homologação pendente |
| 0.7.7 (180) | Gramática: concordância, conjugação, subjuntivo, regência, crase, homófonos, repetição e sugestões sem mudar significado | Implementação inicial por regras manuais; homologação pendente |
| 0.7.8 (181) | Aprendizado contextual: aceitação/rejeição, frequência, padrões locais, limpeza, importação e exportação | Implementada para frequência, pares e correções; homologação pendente |
| 0.7.9 (182) | Desempenho: RAM/CPU, índices, cache, carregamento, cancelamento, cintilação, conflitos e benchmarks | Implementação inicial; homologação e RAM no aparelho pendentes |
| 0.8.0 (183) | Consolidação: arquitetura, integração, regressões, estabilidade, desempenho e documentação | Consolidação implementada; homologação pendente |

Preservar voz, emoticons, clipboard, temas, tradução, IA, deslize, modo flutuante, modo de uma mão, dicionário pessoal, atualizações, barra de sugestões e privacidade. Antes da próxima etapa, conferir regressões da expansão editorial e logs do CI.

## Fechamento da fase

As dez etapas receberam implementação; não significa conclusão de todos os objetivos. Permanecem 2.150 contextos para a meta de 5 mil, ampliação e revisão independente de gramática, cobertura integral de aprendizado, corpus real de frequência, validação Android, medições no aparelho e revisão de precisão. A terceira fase ainda não foi definida. Prioridade recomendada: validar APK e estabilidade no dispositivo antes de ampliar as bases novamente. Consulte VALIDACAO-0.8.0.md e HOMOLOGACAO-0.8.0.md.


**Atualização posterior:** a etapa complementar 0.8.1 atingiu 5.135 contextos; 0.8.2 ampliou a gramática. Os números e pendências do fechamento acima são históricos. Acompanhe o ciclo complementar em `PLANEJAMENTO-COMPLEMENTAR.md`.
