package local.tclbridge;

import java.io.IOException;
import java.util.Locale;
import java.util.regex.Pattern;

final class PowerAttempt {
  interface Step {void run() throws Exception;}
  static void run(Step change,Step rollback)throws Exception{
    try{change.run();}
    catch(Exception failure){
      try{rollback.run();}
      catch(Exception recovery){
        IOException incomplete=new IOException("Não foi possível confirmar a restauração. Tente Restaurar ajuste anterior.",failure);
        incomplete.addSuppressed(recovery);throw incomplete;
      }
      throw failure;
    }
  }
  static boolean unsupportedVendorOp(String op,String output){
    if(!"AUTO_START".equals(op)&&!"ASSOC_START".equals(op)&&!"APP_AUTO_START".equals(op)&&!"TURN_SCREEN_ON".equals(op))return false;
    String message=output.toLowerCase(Locale.ROOT);
    return Pattern.compile("(?m)^(?:error:\\s*)?(?:unknown|unrecognized) (?:operation|op)(?: string)?(?::|\\s)+['\"]?"
      +Pattern.quote(op.toLowerCase(Locale.ROOT))+"['\"]?\\.?\\s*$").matcher(message).find();
  }
}
