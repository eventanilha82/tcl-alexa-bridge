# TCL Alexa Bridge 0.5.2 — Central Alexa

A Central Alexa ganha a interface Aurora, um novo ícone para o Google TV e diagnóstico direto na televisão. Esta versão corrige uma regressão da 0.5.1: após reiniciar, a TCL podia voltar ao modo de baixo consumo e deixar de acordar pelo Echo. Quando a opção de despertar já está autorizada, a ponte volta a aplicar o ajuste de espera após o boot.

- **Interface de TV:** painel e assistente Aurora, foco para o controle remoto, novo ícone e banner.
- **Idioma automático:** interface, nome e banner seguem o idioma do Google TV. O nome é **Central Alexa** em português do Brasil e **Alexa Hub** em inglês. Inglês é o idioma padrão quando o sistema não seleciona português.
- **Diagnóstico guiado:** mostra se o comando chegou, se o SmartAlexa respondeu e se o efeito foi confirmado. Traz de volta o teste local do executor de volume e inclui o último resultado no resumo para suporte.
- **Energia:** restaura o valor ativo antes de uma tentativa que falhou e distingue ajuste gravado de política efetiva. Uma observação interrompida pelo reinício do serviço não conta como medição contínua.
- **Compatibilidade:** Android 11 é o mínimo de instalação. O assistente ignora apenas opções TCL de início automático explicitamente desconhecidas pelo firmware. TTVSCore e SmartAlexa compatíveis continuam necessários. HDMI, apps, reprodução e canal favorito têm roteiro de teste; isso não adiciona controles à skill Alexa.

## O que passou na TV

Em uma **C6K/G15 BR, Android 14, TCSCore 10.65.12 e SmartAlexa 6.13.25**, a ponte preservou o vínculo ao atualizar por cima, voltou sozinha após reiniciar e reaplicou a política de espera. Desligou pelo Echo e acordou depois de **93 segundos**, sem abrir a ponte. O teste físico usou o build funcional anterior à localização e à troca de ícone e banner. O APK final assinado foi verificado localmente e ainda aguarda um teste na TV.

Ainda faltam revalidar **volume nesta versão**, espera prolongada, primeira instalação e outros modelos, incluindo a **P635**. O APK usa a assinatura da 0.4.1; não desinstale a ponte para tentar voltar de versão, pois isso remove o vínculo salvo. Consulte o [QA da 0.5.2](qa-v0.5.2.md).

## English

Alexa Hub adds the Aurora TV interface, a new Google TV launcher icon and banner, and on-TV diagnostics. The UI, launcher name and banner follow the TV language automatically. The app is called **Central Alexa** in Brazilian Portuguese and **Alexa Hub** in English, which is the fallback. It also fixes a 0.5.1 regression in which low-power standby could return after reboot and prevent Alexa wake. On an already linked Brazilian TCL C6K/G15 with Android 14, TCSCore 10.65.12 and SmartAlexa 6.13.25, the functional build preserved the link during the update, recovered after reboot without opening the app, and woke via Echo after 93 seconds in standby. The physical test used the functional build before localization and the artwork update. The final signed APK was verified locally and is pending a TV check. Android 11 is the installation floor; the P635, overnight standby and fresh linking have not been validated.
