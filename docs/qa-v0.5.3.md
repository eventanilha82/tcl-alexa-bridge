# Validação do candidato 0.5.3

**Português (Brasil)** | [English](#english)

- O candidato mantém o fluxo existente na C6K/G15. As alternativas de configuração, de carregamento do núcleo e de SmartAlexa de sistema aplicam-se à plataforma G07 no Android 11. A assinatura TCL continua sendo verificada no assistente.
- Na configuração inicial da G07, o perfil pode incluir Ethernet e Wi-Fi, conforme as interfaces detectadas. Perfis existentes são preservados. O candidato não migra automaticamente um vínculo que tenha apenas o endereço Wi-Fi.
- A verificação de ordenação do DEX continua ativa em todas as versões. O candidato ainda precisa demonstrar tempo aceitável de inicialização no TTVSCore 10.49.01 da P635.
- O [PR #4 do Higor](https://github.com/eventanilha82/tcl-alexa-bridge/pull/4) relata volume, desligamento e despertar via Ethernet na P635 com a adaptação original. O despertar via Wi-Fi não funcionou naquela unidade.
- Falta testar este APK na P635. Na C6K, o proprietário confirmou o despertar após mais de um minuto. O [teste da 0.5.2 na C6K](qa-v0.5.2.md) é a referência.

## Semp 50S62 / G09

- A [issue #5](https://github.com/eventanilha82/tcl-alexa-bridge/issues/5) relata Android 12, build `STT2.230203.001.AS23` e SmartAlexa 6.13.25.
- O build com versionCode 18 aceita o `client_type` original `SEM-LA-TC8000-S1` na preparação e no carregamento do perfil. Se a configuração de país estiver vazia, consulta `ro.odm.tcl.countrycode` para esse modelo. A preparação continua exigindo que o país seja Brasil.
- Falta testar na TV se a preparação passa, se aparece o código e se o vínculo funciona. Se o teste parar, registrar a etapa, o erro exato, as versões da ponte, firmware, SmartAlexa e TTVSCore e se a TV usa Wi-Fi ou cabo. O teste de HDMI por ADB relatado na issue é independente da Alexa.

## Verificação local do build anterior (versionCode 17)

APK 0.5.3 (versionCode 17), assinado com o mesmo certificado da 0.5.2. SHA-256: `226ef6f2ef408d796c63b5ae893c63bd658f90da1473a61b6d2abcbb6e14de45`.

Passaram os testes locais de seleção G07, rejeição de MACs inválidos, contratos de comandos, reflexão, ADB e rollback de energia. A ordenação foi verificada com TTVSCore 10.49.08, 10.60.03 e 10.65.12. A amostra 10.49.01 da P635 ainda precisa ser testada no aparelho.

## C6K em 20 de dezembro

- Atualização por cima, sem reler o código de vínculo. O hash instalado conferiu, a ponte retomou em segundo plano e manteve o vínculo, a persistência e a conexão com a nuvem e o SmartAlexa.
- Dois comandos de volume e um desligamento receberam código de sucesso do SmartAlexa. A TV entrou em espera às 15:17:47 e recebeu o pacote de despertar às 15:18:12, **25 segundos** depois. A TV voltou a ficar ativa.
- Em um segundo teste, o proprietário confirmou que a TV ligou pelo Echo após mais de um minuto em espera. Os logs disponíveis registraram o ciclo de 25 segundos, sem eventos que permitam medir o segundo. O ADB confirmou o hash da candidata, o vínculo, a nuvem e o SmartAlexa ativos após os testes.
- O diagnóstico HDMI-CEC mostrou roteamento para HDMI 1 e HDMI 2. O SmartAlexa registrou cinco respostas de sucesso e uma de erro para a família HDMI. O PS4 e o firmware do Jhon dependem do teste dele.

## English

- The experimental build (versionCode 18) accepts the Semp 50S62 client type `SEM-LA-TC8000-S1`. Setup, activation code generation and Alexa linking still need on-device verification. The C6K evidence below applies to versionCode 17.
- G07 workarounds apply to Android 11. The setup wizard still verifies the SmartAlexa signing certificate.
- New G07 setup can include both Ethernet and Wi-Fi in the device profile. Existing profiles and links are preserved. An existing Wi-Fi-only profile is not migrated automatically.
- DEX string ordering checks still run for all versions. Startup time on the P635 with TTVSCore 10.49.01 still needs to be measured.
- The contributor reported working volume, power-off and Ethernet wake on a P635 with the original patch. Wi-Fi wake did not work on that unit.
- The in-place update preserved the link on the C6K. Two volume requests and a power-off request received successful SmartAlexa callbacks. The TV woke 25 seconds after the power-off callback. The owner reported a second successful Echo wake after more than one minute in standby. The logs confirm the 25-second cycle and do not provide a separate timed record for the second one. ADB confirmed the candidate checksum, account link, cloud connection and executor after testing. HDMI-CEC reported routing to HDMI 1 and HDMI 2, with five successful HDMI callbacks and one error. Physical testing of this candidate on the P635 is pending.
