# 0.5.0 — o que já atende à comunidade

A 0.5.0 é uma pré-release. A referência de funcionamento completo na TV continua sendo a [0.4.1 na C6K/G15 BR](qa-v0.4.1.md).

| Pedido | O que a 0.5.0 entrega | O que falta para fechar |
|---|---|---|
| Vincular na C6K com bloqueio de região ou erro de código | Assistente redesenhado e triagem de núcleo ausente, incompatível e SmartAlexa ausente. A 10.60.03 passou nos contratos estáticos e tem evidência isolada anterior. | Novo pareamento com 10.60.03 ativa, em TV e firmware identificados. O caso público inicial vinculou após voltar à 10.58.16. |
| Energia funciona por rotina, mas não aparecem volume ou canal no app Alexa | Diagnóstico observa se a ponte recebeu a família de comando e separa retorno do SmartAlexa de efeito real. | Teste de voz no modelo relatado. Os botões da Alexa dependem da skill; a ponte não anuncia novas capacidades. |
| 50C6KS: chamar canais como 30.1 e evitar falso erro | Número salvo localmente e frase para testar; diagnóstico ajuda a mostrar quando a TV mudou mesmo com retorno de erro. | Sintonizar canal real e repetir por rotina. Não corrige timeout da TCL nem oferece sintonia local independente. |
| P635/Android 11: instalar, ligar e usar comandos em português | APK com API mínima 30 e tratamento de APIs de energia por versão. A tela e as frases de exemplo estão em português. | Validar componentes, primeira instalação, vínculo, volume e energia. O idioma de reconhecimento é do Echo/Alexa; a ponte não o altera. |
| HDMI, apps, mudo e reprodução | Roteiro de teste por voz, usando a rota nativa existente. | Confirmar por entrada, app, firmware e método (voz, rotina ou app Alexa). |
| Acordar depois de horas | Medição de espera e tentativa de restaurar o ajuste de energia anterior. | 30 minutos e uma noite, Wi-Fi e Ethernet, com efeito e restauração observados na TV. |
| Alexa CLI | Exemplos em português incorporados a [Thorsten #197](https://github.com/thorsten-gehrig/alexa-remote-control/pull/197) e [Buddyh #17](https://github.com/buddyh/alexa-cli/pull/17). | Confirmar volume, desligar e ligar na TV com cada CLI autenticado. |

Fontes comunitárias: [Automação Residencial](https://www.reddit.com/r/AutomacaoResidencial/comments/1xetpjw/alexa_na_tcl_c6k_brasileira_ponte_gratuita_com/) e [r/tcltvs: 50C6KS](https://www.reddit.com/r/tcltvs/comments/1v71dkt/frustrated_with_google_tv_alexa_integration/). Para testar e reportar, veja o [roteiro de QA](qa-v0.5.0.md). TV sem componentes TCL compatíveis fica fora do alcance desta arquitetura.
