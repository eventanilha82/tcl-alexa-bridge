# Validação — Central Alexa 0.5.2

**Português (Brasil)** | [English](en/qa-v0.5.2.md)

TV de referência em 14 de dezembro de 2026: TCL C6K/G15 brasileira, Android 14, TCSCore 10.65.12 e SmartAlexa 6.13.25.

| Teste | Resultado |
|---|---|
| Build funcional anterior à localização | Preservou o vínculo ao atualizar. Depois de reiniciar, recuperou a sessão sozinho e reaplicou a política de espera. |
| Despertar pelo Echo | No build funcional, o Echo desligou a TV e a ponte recebeu o pacote de despertar 93 segundos depois, com a interface fechada. |
| APK final localizado | Instalado por cima na mesma TV. O checksum instalado corresponde ao APK da release. A interface apareceu em português e o evento de atualização iniciou a ponte, com vínculo, estado privado, nuvem e executor ativos. |
| Echo no APK final, 20/12/2026 | O proprietário confirmou volume, desligamento e retorno após um minuto em espera pelo Echo. O ADB confirmou o hash do APK, o vínculo e o executor ativos. Os logs disponíveis não mostraram os três eventos desse ciclo. |
| Validação pendente | Espera durante a noite, primeiro vínculo, sintonia de canais e outros modelos, incluindo a P635. |

SHA-256 do APK funcional: `cc2c8716d8be20d25f747cf9a278ccd1de3eff6a4fa01f3d20d7f883cf780fb0`. SHA-256 do APK final: `5b6c93c6b6036c8d0344d454a0904dace14efba22b4321f7cb1c3f550ded0663`.

[Notas da versão](release-notes-v0.5.2.md)
