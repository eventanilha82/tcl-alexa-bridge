# Central Alexa 0.5.1 — teste controlado

Build local; sem promoção a estável. APK 0.5.1 (versionCode 14) e APK de recuperação baseado na 0.4.1 (versionCode 15), assinados com o mesmo certificado oficial. O APK de recuperação tem código e recursos idênticos aos da 0.4.1 fora do manifesto e da assinatura. Sua instalação sobre a candidata ainda não foi exercitada numa TV.

- Preparação: somente AppOps opcionais TCL explicitamente não reconhecidos deixam de bloquear. Erros de transporte, de permissão e de outras operações ainda bloqueiam.
- Energia: a recuperação de uma tentativa falha usa o valor ativo antes daquela tentativa. A gravação é conferida separadamente da aplicação da política pelo Android. O assistente explica a permissão usada em Android 13 ou superior.
- Diagnóstico: componentes e executor local têm verificação própria. O resumo inclui a última família testada, recebimento, retorno e efeito informado, sem guardar a frase completa nem o número do canal.
- Espera: se o serviço reiniciar no meio da observação, não atribuir a duração a um teste contínuo. Origem do despertar depende da confirmação da pessoa.

## Primeira rodada na C6K, após autorização

1. Confirmar TV, firmware, versões instaladas, certificado, vínculo e comandos na instalação atual.
2. Pausar a ponte e aguardar a conclusão da renovação e do salvamento. Se não confirmar a pausa, cancelar a atualização.
3. Atualizar por cima, sem desinstalar, limpar dados, refazer o pareamento ou alterar as configurações de energia.
4. Confirmar vínculo, conexão, executor e volume, desligar e ligar pelo Echo após 60 segundos. Conferir reconexão após reinício sem abrir o app.
5. Se houver regressão, usar a recuperação assinada no mesmo pacote, preservar os dados e retestar os controles básicos. Se a recuperação não confirmar o vínculo, não limpar dados.

Espera prolongada, restauração de energia, instalação do zero e P635 são rodadas separadas. Não afirmar que foram validadas com a aprovação do teste inicial.
