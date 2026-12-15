package local.tclbridge;

final class UiMessages {
  static String translate(android.content.Context c,String message){
    switch(message){
      case "Não foi possível preparar a TV. Tente novamente.":return c.getString(R.string.ui_2e98fd423122);
      case "Código expirado":return c.getString(R.string.ui_ffe7ddc96090);
      case "Não foi possível verificar os componentes da TV. Tente novamente.":return c.getString(R.string.ui_649c19dc59ec);
      case "A TV não confirmou o ajuste de espera por rede":return c.getString(R.string.ui_46f9c4844825);
      case "Estado anterior da espera por rede indisponível":return c.getString(R.string.ui_492d8588f2a5);
      case "Não foi possível salvar a restauração":return c.getString(R.string.ui_5f832cce8e87);
      case "Estado de espera por rede não reconhecido":return c.getString(R.string.ui_457376581e9f);
      case "Não foi possível salvar a espera anterior":return c.getString(R.string.ui_91033073e442);
      case "Não foi possível preparar o download":return c.getString(R.string.ui_c584153029e4);
      case "Não foi possível salvar o instalador verificado":return c.getString(R.string.ui_a40dea546c63);
      case "Não foi possível verificar o SmartAlexa":return c.getString(R.string.ui_14c9036b0491);
      case "Não foi possível identificar o ciclo atual do Android nesta TV.":return c.getString(R.string.ui_65843ff599f0);
      case "O núcleo TCL não iniciou nesta configuração.":return c.getString(R.string.ui_55b97024d671);
      case "Não foi possível iniciar os controles TCL.":return c.getString(R.string.ui_2bea4c3beab1);
      case "A TCL não conseguiu gerar o código. Tente novamente.":return c.getString(R.string.ui_b23df2bec733);
      case "O núcleo TCL não conseguiu iniciar o vínculo nesta TV.":return c.getString(R.string.ui_d56a6a823973);
      case "Não foi possível preparar o vínculo. Revise a configuração da TV e tente novamente.":return c.getString(R.string.ui_b5c519d2130f);
      case "A TCL não forneceu um código. Confira a rede e tente novamente.":return c.getString(R.string.ui_de7f28199504);
      case "Código expirado. Gere outro para continuar.":return c.getString(R.string.ui_2d9c4435cd31);
      case "O registro TCL não foi concluído. Confira a rede e tente novamente.":return c.getString(R.string.ui_11b95d3dff08);
      case "Não foi possível salvar o estado do vínculo.":return c.getString(R.string.ui_3955596dd72d);
      case "Código expirado. Gere outro em Vincular.":return c.getString(R.string.ui_c15a4a391469);
      case "A TV não confirmou a política de espera":return c.getString(R.string.ui_4bd5d9600011);
      case "Não foi possível salvar o estado de energia":return c.getString(R.string.ui_7c3b875d37fd);
      case "Permissão ADB de energia ainda não concedida":return c.getString(R.string.ui_2ac0c86ffed5);
      case "Não foi possível salvar a configuração anterior":return c.getString(R.string.ui_2f5f752f03d1);
      case "Não foi possível confirmar a recuperação da energia":return c.getString(R.string.ui_9852ba37af38);
      case "Configuração de energia recusada":return c.getString(R.string.ui_e72a36aa66fb);
      case "Não foi possível confirmar a restauração. Tente Restaurar ajuste anterior.":return c.getString(R.string.ui_683217511759);
      case "Preparando autorização desta TV…":return c.getString(R.string.ui_51e5b5bb3c0f);
      case "Autorização confirmada":return c.getString(R.string.ui_4b199981335c);
      case "Resposta de autorização incompatível":return c.getString(R.string.ui_72e1123c9571);
      case "Na mensagem do Android, selecione Permitir. A chave será descartada ao terminar.":return c.getString(R.string.ui_8a50156f71f9);
      case "Autorização recusada. Tente novamente e confirme na TV.":return c.getString(R.string.ui_a09bd43818f3);
      case "Autorização não concluída":return c.getString(R.string.ui_16307ba1b7fc);
      case "A TV recusou uma etapa da preparação":return c.getString(R.string.ui_64ea6fe126e0);
      case "Sessão encerrada":return c.getString(R.string.ui_d6b624938bc1);
      case "Resposta inesperada ao preparar a TV. Tente novamente.":return c.getString(R.string.ui_4338a2f0e1b0);
      case "Resposta de configuração muito longa":return c.getString(R.string.ui_f4a341a6e6b6);
      case "Resposta de configuração sem estado de saída":return c.getString(R.string.ui_17df2ec03f38);
      case "Resposta de configuração inesperada":return c.getString(R.string.ui_36fb82a49545);
      case "Pacote de configuração inválido":return c.getString(R.string.ui_9019d1408080);
      case "Integridade da resposta inválida":return c.getString(R.string.ui_ac2e83e8bd59);
      default:return message;
    }
  }
}
