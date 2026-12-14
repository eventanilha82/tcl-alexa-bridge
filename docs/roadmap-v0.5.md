# Proposta para a 0.5

A ponte deve parecer parte da experiência da TV. A configuração acontece pelo controle remoto, a tela inicial diz se a Alexa está pronta, e o diagnóstico mostra o que fazer quando algo falha.

| Iniciativa | Primeira entrega |
|---|---|
| 1. Diagnóstico guiado | “Diga o comando agora”: distinguir comando recebido, resposta do SmartAlexa e efeito observado na TV. Compartilhar apenas versões e resultados. |
| 2. Despertar confiável | Testar após 1 minuto, 30 minutos e uma noite, por Wi-Fi e Ethernet. Mostrar o ajuste ativo e validar a restauração do valor original. |
| 3. HDMI, apps e reprodução | Medir HDMI 1/2, YouTube/Netflix, mudo, pausa e reprodução antes de escrever novos adaptadores. Separar voz, rotinas e controles no app Alexa. |
| 4. Canal favorito | Validar TV aberta por número inteiro e subcanal, como 30.1. Só oferecer o atalho quando a troca tiver efeito repetível. |
| 5. Mais modelos | Começar pela P635 com Android 11; separar falta de componente, incompatibilidade do Core e falha no vínculo. |
| 6. Interface profissional para TV | Redesenhar painel, configuração, teste de voz, erros e energia para navegação inteiramente pelo controle. Usar os mesmos componentes nas outras cinco iniciativas. |

## Direção: Central Alexa

- **Painel:** “Alexa pronta nesta TV” somente enquanto o estado atual sustentar a afirmação. Ação principal “Testar com Alexa”; configurações e detalhes técnicos ficam em segundo plano. Se a conexão cair, a ação principal passa a ser “Reconectar”, e a tela distingue conexão perdida de vínculo perdido.
- **Configuração:** quatro etapas — verificar componentes, preparar a TV, vincular no celular e testar por voz. Uma decisão principal por tela. O código ocupa o centro da etapa de vínculo, com validade e ação para gerar outro. Quem já está vinculado vai direto ao painel.
- **Teste de voz:** frase curta para ler do sofá, seguida de três resultados separados: “Comando chegou”, “SmartAlexa respondeu” e “Efeito na TV”. Quando o efeito não puder ser medido, pedir confirmação ao usuário. Na falha, oferecer uma ação concreta antes dos detalhes técnicos.
- **Energia:** explicar o que muda ao habilitar o despertar, mostrar se o ajuste está aplicado e disponibilizar a restauração do valor original. Mostrar o maior intervalo efetivamente testado, sem confundir configuração ativa com despertar comprovado.

## Como deve parecer e funcionar

Tela 16:9, grafite com azul frio como destaque, título grande e poucos elementos. Verde e âmbar reforçam estados com texto; a cor nunca é o único sinal. O foco do controle usa contorno de alto contraste e se mantém previsível quando a tela atualiza. Setas, OK e Voltar completam todos os fluxos; o celular entra somente no vínculo pela Alexa. Prever margens seguras, leitura do sofá, texto ampliado sem cortes e animação discreta.

O primeiro protótipo deve mostrar painel pronto, vínculo e diagnóstico com falha. Depois, verificar navegação e legibilidade na TV, inclusive retorno de foco, perda de rede e retomada de uma sessão já vinculada. Implementar a interface em etapas, separada do fluxo de registro, armazenamento e executor nativo.
