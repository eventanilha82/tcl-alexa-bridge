# TCL Alexa Bridge 0.5.0 — Central Alexa

Candidata para testes, sem promoção a estável. A recomendação para quem depende da instalação funcionando continua sendo a 0.4.1. O pacote tem versionCode 13; a volta ao APK de código 11 normalmente não é uma atualização direta. Não desinstale para forçar o downgrade, pois isso apaga dados da ponte.

| Iniciativa | Entregue nesta candidata | Ainda precisa ser comprovado |
|---|---|---|
| Interface Aurora | Painel e assistente nativos em paisagem, tipografia de TV, foco por controle, ícones de conta e conexão. | Legibilidade e fluxo completos num controle físico, inclusive após atualizar. |
| Diagnóstico | Teste guiado distingue comando recebido, retorno do executor e efeito confirmado pela pessoa. Resumo sem tokens, código de vínculo, identificadores ou logs brutos. | Comando por voz e resultado real na TV. O diagnóstico associa a primeira mensagem da família esperada depois de armar a escuta: teste um comando por vez. |
| Despertar | Medição da transição da tela durante a escuta do serviço; confirmação de que foi a Alexa que ligou. Restauração do ajuste anterior, com leitura de volta da espera por rede. | 1 min, 30 min, uma noite, Wi‑Fi/Ethernet e restauração na TV. Se o serviço não observar as duas transições, não há medição. |
| HDMI, apps, reprodução | Testes guiados de volume, mudo, HDMI, abertura de app e reprodução pelo fluxo nativo já existente. | Matriz com efeito observado na TV; nenhum novo controlador ou capacidade anunciado pela skill. |
| Canal favorito | Número salvo localmente como texto, incluindo subcanal como 30.1, com frase para testar por voz. | Sintonia real na TV aberta; a função não cria uma rotina Alexa nem simula um teclado numérico. |
| Mais modelos | APK instalável a partir do Android 11/API 30. Tratamento separado de políticas de espera e ausência/incompatibilidade dos pacotes TCL. | P635/Android 11 e demais modelos não confirmados. Sem TTVSCore e SmartAlexa compatíveis, o bridge não substitui a skill nem o firmware. |

## Evidência desta rodada

Build e verificação de assinatura, certificado igual ao da 0.4.1, manifesto com API mínima 30 e destino 34. Testes locais de seleção de família e preservação de subcanal, reflexão, ordem DEX e contratos estáticos. Os APKs do TTVSCore 10.58.16, 10.60.03, 10.60.17 e 10.65.12 usados nesse teste não são fornecidos com a candidata. Teste estático do Core não valida pareamento nem comandos.

## Próxima rodada, por modelo e firmware

1. C6K/G15: instalação de teste autorizada e confirmação de que conta e renovação persistem. Validar volume, ligar e desligar pelo Echo com a interface fechada.
2. HDMI, YouTube/Netflix, mudo, pausa/retomada: separar voz, rotina, retorno do executor e efeito observado.
3. TV aberta: canal inteiro e subcanal como 30.1, a partir do sintonizador e de HDMI. Anotar o que a Alexa respondeu e o que a tela fez.
4. Espera: 1 min, 30 min e uma noite em Wi‑Fi e Ethernet; testar restauração. Anotar se o comando veio do Echo ou se foi preciso usar o controle.
5. P635/Android 11: repetir instalação, vínculo e comandos básicos antes de testar despertar. Usar a mesma sequência com outros modelos TCL Google TV que tenham os componentes necessários.

Consulte também a [matriz dos pedidos da comunidade](coverage-v0.5.0.md) e o [roadmap](roadmap-v0.5.md). Para reportar, inclua modelo, firmware, Android, Core/SmartAlexa e ações que executou. Não anexe credenciais ou dados privados.
