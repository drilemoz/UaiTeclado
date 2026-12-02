# Validação beta.17 — Atualizador

## 0.1.0-beta.17 — Atualizador com controle de consultas

- Base beta.16 (74), versão beta.17 (75). Repositório `drilemoz/UaiTeclado` confirmado público e ativo via conector GitHub em 02/12/2026. A captura da beta.12 mostra HTTP 403; não permite confirmar cota esgotada. A API pública permite 60 consultas/hora por IP sem autenticação; a política anterior tentava a cada dois minutos e ao retomar a Activity, além de consultas manuais.
- `UpdateCheckPolicy.kt` limita consultas automáticas a uma a cada 15 minutos e manuais a uma por minuto. O IME não realiza consultas novas. A Activity avalia a política a cada minuto enquanto aberta, sem acesso de rede se a consulta não for elegível. Estado local de última tentativa e bloqueio sobrevive a reabertura normal; mutex evita consultas simultâneas no processo. Um encerramento abrupto pode perder a última gravação assíncrona das preferências. Ao reiniciar o processo durante o intervalo, o resultado da consulta anterior não é restaurado (downloads existentes continuam sendo restaurados pelo mecanismo original).
- Trata HTTP 403/429 e demais falhas, interpreta X-RateLimit-Remaining, X-RateLimit-Reset e Retry-After (segundos ou data HTTP), respeita o maior prazo aplicável, recua progressivamente até seis horas de atraso local; um prazo maior do servidor tem precedência. 403 sem indicação explícita de cota é apresentado como recusa de acesso. Não repete consulta no bloqueio, nem manualmente. A tela mostra o horário da próxima consulta permitida e abre a página oficial de releases como alternativa manual. Não guarda tokens nem altera validação de URL, SHA-256, pacote, assinatura, ABI ou instalação.
- Validação: oito novos testes da política compilados com adaptador JUnit local, 123 métodos aprovados no conjunto executado (inclui 115 reexecutados de binários anteriores); 16 testes Python aprovados. Não houve compilação Android, lint, CI, APK, teste de rede no aparelho nem confirmação do cabeçalho da falha original. O acesso público ao endpoint não pôde ser verificado pela ferramenta web; a visibilidade do repositório foi confirmada pelo conector. Nenhuma alteração no motor de digitação. Consulte `docs/VALIDACAO-BETA17.md`.

## Testes manuais pendentes

- Instalar APK assinado da beta.17 sobre a versão antiga, preservando os dados.
- Verificar consulta bem-sucedida e consulta repetida dentro de um minuto.
- Conferir retomada de Activity e de processo dentro do intervalo automático.
- Em ambiente de teste, simular HTTP 403 com e sem cota zero, 429 com Retry-After e 404; confirmar que a consulta manual não ultrapassa o bloqueio.
- Validar download, pausa, retomada, cancelamento, digest e assinatura.
- Confirmar compilação e lint no CI, cinco APKs e teste em dispositivo.
