# TCL Alexa Bridge 0.5.3 — Central Alexa / Alexa Hub

## Português (Brasil)

- **P635 / G07 com Android 11** — incorpora a contribuição do HigorSC-Dev para carregar o núcleo TCL de fábrica e aceitar o SmartAlexa de sistema nessa plataforma com a assinatura verificada.
- **Ethernet na G07** — na configuração inicial, o perfil pode incluir os endereços Ethernet e Wi-Fi detectados. A atualização preserva perfis existentes. Perfis que só têm Wi-Fi não são migrados automaticamente.
- **Semp 50S62 / G09 (experimental)** — a etapa de preparação aceita o identificador original `SEM-LA-TC8000-S1`. Se a configuração de país estiver vazia, consulta o país declarado pelo firmware da Semp. A geração do código e o vínculo com Alexa ainda precisam ser testados na TV.
- **C6K/G15** — no teste com o build anterior da 0.5.3, a atualização sobre a 0.5.2 preservou o vínculo. O proprietário confirmou volume, desligar e despertar pelo Echo após mais de um minuto em espera. Na mesma TV, a troca para HDMI 1 e HDMI 2 foi observada.

A validação desta candidata na P635 por Ethernet está pendente. O port original funcionou por cabo na TV do Higor. O despertar por Wi-Fi nessa unidade continua em aberto.

[QA da 0.5.3](https://github.com/eventanilha82/tcl-alexa-bridge/blob/fix/p635-compatibility/docs/qa-v0.5.3.md) · [Contribuição do Higor](https://github.com/eventanilha82/tcl-alexa-bridge/pull/4)

## English

- **P635 / G07 on Android 11** — incorporates HigorSC-Dev's contribution for loading TCL's built-in core and using the system SmartAlexa on this platform after verifying its signature.
- **G07 Ethernet** — initial setup can include the detected Ethernet and Wi-Fi addresses in the profile. Upgrades preserve existing profiles. Wi-Fi-only profiles are kept as configured.
- **Semp 50S62 / G09 (experimental)** — setup accepts the original `SEM-LA-TC8000-S1` client type. If the country setting is empty, setup reads the country declared by the Semp firmware. Activation code generation and Alexa linking still need to be tested on the TV.
- **C6K/G15** — in the test with the previous 0.5.3 build, updating over 0.5.2 preserved the link. The owner confirmed volume, power-off and Echo wake after more than one minute in standby. Switching to HDMI 1 and HDMI 2 was observed on the same TV.

Ethernet validation of this candidate on the P635 is pending. The original port worked over Ethernet on Higor's TV. Wi-Fi wake on that unit remains unresolved.

[0.5.3 QA](https://github.com/eventanilha82/tcl-alexa-bridge/blob/fix/p635-compatibility/docs/qa-v0.5.3.md) · [Higor's contribution](https://github.com/eventanilha82/tcl-alexa-bridge/pull/4)
