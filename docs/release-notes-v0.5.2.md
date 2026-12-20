# TCL Alexa Bridge 0.5.2 — Central Alexa

A Central Alexa ganha a interface Aurora, um novo ícone para o Google TV e diagnóstico direto na televisão. Esta versão corrige uma regressão da 0.5.1: após reiniciar, a TCL podia voltar ao modo de baixo consumo e deixar de acordar pelo Echo. Quando a opção de despertar já está autorizada, a ponte volta a aplicar o ajuste de espera após o boot.

- **Interface de TV:** painel e assistente Aurora, foco para o controle remoto, novo ícone e banner.
- **Idioma automático:** interface, nome e banner seguem o idioma do Google TV. O nome é **Central Alexa** em português do Brasil e **Alexa Hub** em inglês. Inglês é o idioma padrão quando o sistema não seleciona português.
- **Diagnóstico guiado:** mostra se o comando chegou, se o SmartAlexa respondeu e se o efeito foi confirmado. Traz de volta o teste local do executor de volume e inclui o último resultado no resumo para suporte.
- **Energia:** restaura o valor ativo antes de uma tentativa que falhou e distingue ajuste gravado de política efetiva. Uma observação interrompida pelo reinício do serviço não conta como medição contínua.
- **Compatibilidade:** Android 11 é o mínimo de instalação. O assistente ignora apenas opções TCL de início automático explicitamente desconhecidas pelo firmware. TTVSCore e SmartAlexa compatíveis continuam necessários. HDMI, apps, reprodução e canal favorito têm roteiro de teste; isso não adiciona controles à skill Alexa.

## O que passou na TV

Em uma **C6K/G15 BR, Android 14, TCSCore 10.65.12 e SmartAlexa 6.13.25**, a ponte preservou o vínculo ao atualizar por cima, voltou sozinha após reiniciar e reaplicou a política de espera. Desligou pelo Echo e acordou depois de **93 segundos**, sem abrir a ponte. O teste físico usou o build funcional anterior à localização e à troca de ícone e banner. Instalei o APK final localizado na mesma C6K. A interface apareceu em português, o vínculo foi preservado e a ponte voltou a conectar após a atualização. Em 20 de dezembro, confirmei pelo Echo volume, desligamento e despertar após um minuto no APK final.

Ainda faltam validar espera prolongada, primeira instalação e outros modelos, incluindo a **P635**. O APK usa a assinatura da 0.4.1; não desinstale a ponte para tentar voltar de versão, pois isso remove o vínculo salvo. Consulte o [QA da 0.5.2](https://github.com/eventanilha82/tcl-alexa-bridge/blob/main/docs/qa-v0.5.2.md).

## English

TCL Alexa Bridge 0.5.2 fixes a regression introduced in 0.5.1. After a reboot, TCL could restore Low Power Standby and prevent the Echo from waking the TV. The bridge reapplies the standby setting when the owner has enabled network wake.

- **TV interface** — Aurora dashboard and setup wizard, remote-friendly navigation, and a new launcher icon and banner.
- **Automatic language selection** — The interface, launcher name and banner follow the Google TV system language. The app appears as **Central Alexa** in Brazilian Portuguese and **Alexa Hub** in English. English is the fallback.
- **Guided diagnostics** — See whether the command reached the bridge, whether SmartAlexa responded and whether the TV action was confirmed. The local volume test is back, and the support summary includes the latest test result.
- **Standby recovery** — The bridge restores the previous setting after a failed attempt, shows whether the saved setting took effect and flags observations interrupted by a service restart.
- **Compatibility** — The APK installs on Android 11 or later. The setup wizard skips TCL autostart options only when the firmware explicitly reports them as unknown. Compatible TTVSCore and SmartAlexa are required. The guided checks cover HDMI, apps, playback and a favorite TV channel using the controls already exposed by the Alexa skill.

### What I tested on the TV

- **Test device** — Brazilian TCL C6K/G15 running Android 14, TCSCore 10.65.12 and SmartAlexa 6.13.25.
- **Functional build before localization** — An in-place update preserved the Alexa link. After reboot, the bridge recovered automatically and reapplied the standby policy. The Echo turned the TV off and woke it **93 seconds later** with the bridge screen closed.
- **Final localized APK** — I installed it on the same C6K and verified the Portuguese dashboard, preserved account link and automatic reconnection after the update. On December 20, I confirmed volume, power off and wake after one minute via Echo with the final APK.
- **Still to test** — Overnight standby, first-time linking and other models including the P635.

The APK uses the same signing certificate as 0.4.1. Install it over your existing bridge and keep its app data to preserve the Alexa link. See the [English QA report](https://github.com/eventanilha82/tcl-alexa-bridge/blob/main/docs/en/qa-v0.5.2.md).

[Setup em português](https://github.com/eventanilha82/tcl-alexa-bridge/blob/main/docs/setup.md) · [English setup](https://github.com/eventanilha82/tcl-alexa-bridge/blob/main/docs/en/setup.md)
