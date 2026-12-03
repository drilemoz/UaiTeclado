# AL Sistemas Core — contrato v1 e integração

## Projeto e arquitetura

Uai Teclado (`alsistemas.uaiteclado`), Kotlin/Android, Compose Material 3 na Activity e Views nativas no IME. O módulo lógico reutilizável `alsistemas.core` não importa o serviço de teclado nem seus dados. Continua no módulo Gradle `app`, sem dependências Android novas em produção. `CorePolicy` contém regras puras; `CoreConfig` contém modelos e parser; `CoreRepository` contém armazenamento, HTTPS e JobScheduler; `CoreUi` contém a interface Compose e um adaptador de metadados recebido do host. Aplicativos Flutter, Java e web podem usar o mesmo contrato JSON, mas não este código Compose diretamente.

A configuração local autoritativa está em `app/src/main/assets/alsistemas/config.json`. O `applicationId` é a chave estável. Nome/ícone vêm do manifesto instalado, versão/código/tipo de build vêm de BuildConfig. A lista de ABIs exibida refere-se ao dispositivo, não constitui inspeção de bibliotecas nativas do APK. O atualizador mantém seu próprio limite de confiança para o repositório GitHub já existente; ao trocar o repositório de um projeto, revisar também a política do atualizador.

## Contrato JSON v1

Documento UTF-8, máximo 256 KiB. Campos adicionais são ignorados. Objetos e arrays conhecidos precisam ter tipos corretos; os limites abaixo são máximos. Datas são instantes ISO 8601 (por exemplo `2026-12-01T00:00:00Z`). `schemaVersion` é inteiro, atualmente 1; `configVersion` é inteiro crescente, de 1 a 1.000.000.000; `updatedAt` não deve retroceder. Uma resposta remota representa um snapshot completo das listas; omissão de uma lista equivale a vazia. IDs estáveis ASCII: letras, números, ponto, hífen e sublinhado, até 100 caracteres. Não reutilizar IDs para comunicados diferentes.

| Campo | Estrutura |
|---|---|
| `schemaVersion`, `configVersion`, `updatedAt` | Obrigatórios. |
| `organization` | `name`, `country`. Institucional, congelado no local enquanto não houver assinatura. |
| `developer` | `name`, `description`. Local confiável. |
| `contacts` | `email`, `whatsapp`, `whatsappUrl`, `website`, `developerWebsite`. Local confiável. |
| `donations` | `enabled` (bool), `pixKey`, `pixKeyType`. Campos futuros reservados: `pixCopyPaste`, `qrCode`, `signature`, `keyId`. Dados de pagamento remotos são ignorados e não persistidos. |
| `supporters` | Array até 200 registros: `id`, `published` (bool), `name`, `nameAuthorized`, `message`, `messageAuthorized`, `date`, `dateAuthorized`, `projectId` (opcional; ausência = apoio geral). O servidor **não deve enviar dados sem consentimento**, inclusive valores ou dados bancários. O cliente filtra a exibição e o cache; somente `published: true` é usado. |
| `applications` | Array até 100: `id`, `name`, `description`, `platform`, `version` (opcional), `url`, `downloadUrl` (opcional), `iconUrl` (opcional, reservado para renderização futura; usa ícone genérico nesta versão). Não há download automático. |
| `announcements` | Array até 100: `id`, `title` (até 120), `message` (até 2.000), `type`, `priority` (0–3), `publishedAt`, `expiresAt` (opcional), `targets` (array de IDs; vazio = todos), `minVersion`, `maxVersion` (opcionais), `link` (opcional), `dismissible` (padrão true), `repeatHours` (0 = uma vez, até 720). Tipos: `information`, `news`, `launch`, `maintenance`, `important`, `known_issue`, `fix`, `support`, `new_projects`, `promotion`. Status de leitura e dispensa são **locais**, nunca enviados à API. |
| `appConfig` | Objeto por applicationId: `repository` (local), `welcomeEnabled`, `welcomeMessage` (texto adicional até 500), `updateNoticeEnabled`, `announcementsEnabled`, `catalogEnabled`. Flags são booleanas. A ausência de flag usa o padrão local. |
| `preferences` | `refreshHours` (24 inicialmente; fixo no cliente v1), `donationReminders` (false; reservado para expansão). Campanhas promocionais só entram na lista/aviso se o usuário ativar a preferência local. |

Datas de apoio só devem ser fornecidas com autorização. O cliente exibe a data sem hora. Versões compatíveis usam `major.minor.patch`, `major.minor.patch-alpha.N` ou `major.minor.patch-beta.N` neste aplicativo (componentes de 1–4 dígitos, N de 1–6 dígitos; alpha < beta < final na mesma base). O ordinal de comparação do Core não é o versionCode Android e não deve ser persistido como valor externo. Links externos exigem HTTPS, host válido, sem credenciais, espaços, caracteres de controle ou porta diferente de 443. Abertura sempre mediante toque; não há WebView nem execução de código remoto. E-mail usa ação `mailto:` construída exclusivamente a partir da configuração local.

## Configuração do portal futuro

O endereço institucional não é presumido como endpoint da API. Deixe `app/src/main/assets/alsistemas/endpoint.txt` vazio até a publicação. Em uma versão assinada futura, coloque nele a URL HTTPS **real** do documento JSON (uma linha, sem fragmento). Não há credenciais. O GET retorna um snapshot completo; incremente `configVersion` sempre que publicar, atualize `updatedAt`, preserve os campos e IDs. A resposta deve ser pública, sem dados particulares. O módulo não envia identificadores pessoais, conteúdo do teclado, clipboard, telemetria ou dados de doação.

Com endpoint válido, a Activity consulta em IO ao voltar ao primeiro plano, com limite de uma tentativa a cada 24 h; atualização manual tem intervalo mínimo de um minuto. JobScheduler solicita verificação aproximadamente a cada 24 h com rede disponível, sujeita a adiamentos do Android; não é persistido após reinicialização, e é rearmado na abertura do app. Nenhum job é agendado com endpoint vazio. Não abre interface em segundo plano. Timeout de conexão/leitura de 8 s e limite adicional de leitura, sem redirecionamentos, sem respostas acima de 256 KiB. Um mutex evita requisições concorrentes. Cache persistente `al_core` recebe apenas configuração validada, com redução de campos de apoiadores e remoção de dados institucionais e de pagamento remotos. Falhas preservam o último snapshot válido; quando não existe, usa o asset local. O trabalho do sistema não garante horário exato e pode ser interrompido pelo Android.

## Pagamentos e segurança

A chave Pix fornecida pelo desenvolvedor é uma chave de e-mail, não um BR Code. Nenhum QR Pix nem código Copia e Cola foi fornecido ou validado; a UI não inventa nenhum. Não há confirmação de pagamento nem exigência de valores. Até implementar verificação de assinatura digital com chave pública fixada no app, todos os dados de pagamento e contatos oficiais são exclusivamente locais; o parser rejeita o uso de alterações remotas para esses campos. A API deverá implementar publicação assinada e rotação verificável de chaves antes de ativar alterações de pagamento. Não incluir dados sensíveis mesmo em campos desconhecidos. HTTPS protege o transporte, mas não substitui verificação de assinatura dos dados. Textos e links de comunicados/catálogo dependem da integridade do servidor autorizado; não devem conter instruções de pagamento alternativas.

## Apresentação e atualização de versão

Apenas `MainActivity` usa o Core. Aviso de boas-vindas para instalação nova; aviso da versão instalada para atualização, preferindo metadados guardados durante o download e, se ausentes, `release-notes.txt` com primeira linha igual à versão instalada. A primeira migração de versão sem Core pode não ter a versão anterior registrada (mostra aviso explícito, não presume alpha.35). O histórico registrado é a última versão aberta na Activity, não necessariamente a imediatamente anterior. Atualizações fora do app são detectadas pelo histórico ou datas do PackageManager. Registro local é feito ao apresentar o aviso, não repetido na mesma versão. Rotação após apresentar pode fechar o aviso; histórico e Sobre continuam acessíveis. Um pop-up por vez; avisos automáticos apenas no início da Activity e sem campo de teste focado/IME visível. Comunicado automático usa o cache disponível no início, nunca aparece no meio da digitação quando uma consulta termina; novas mensagens ficam na central até a próxima abertura segura. Apoio voluntário sempre disponível na versão local; campanhas opcionais desativadas. O pop-up de nova atualização existente é adiado enquanto há diálogo institucional ou digitação no campo de teste.

A cada versão, atualizar `version.properties`, `README.md`, `CHANGELOG.md`, `CONTINUIDADE.md` e a primeira linha/conteúdo de `app/src/main/assets/alsistemas/release-notes.txt`. Gradle lê as propriedades diretamente; o workflow publica as notas desse asset no GitHub Release. O atualizador também reconhece notas em formato de changelog. Caso notas não estejam disponíveis, informa isso sem inventar correções. O APK continua sujeito à validação de assinatura e digest existentes.

## Testes no aparelho (pendentes)

1. Instalação limpa: popup único de boas-vindas, Continuar, reabrir, testar teclado, temas e rotação. Conferir acessibilidade, textos e botões em telas pequenas.
2. Instalar manualmente beta.37 e, quando existir, atualizar para beta.38 ou posterior com a mesma identidade e assinatura; verificar notas corretas, histórico, versão anterior quando disponível e apenas um aviso. Testar download, pausa, retomada, instalação e assinatura.
3. Modo avião: abrir Sobre, doações, apoiadores vazios e comunicados. Copiar chave Pix, compartilhar, abrir os contatos, verificar tratamento quando nenhum app consegue abrir um link/e-mail. Não efetuar pagamento de teste.
4. Em build de desenvolvimento com endpoint HTTPS controlado: snapshot válido, tentativa imediata, cache após reinício, erro HTTP, JSON inválido, downgrade, timeout, URL perigosa, comunicado expirado, público-alvo, leitura e dispensa; validar que Pix remoto nunca substitui o local. Não publicar dados de teste no portal.
5. Conferir ausência de pop-up dentro do teclado e durante a digitação; verificar licença, performance, build e lint, e cinco APKs pelo workflow.

Desde beta.37, comunicados e configurações destinados ao teclado devem usar `alsistemas.uaiteclado`. O Core interno usa `alsistemas.core`. A troca não migra dados da instalação anterior; um endpoint futuro deverá usar o novo identificador.
