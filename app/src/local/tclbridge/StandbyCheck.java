package local.tclbridge;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.provider.Settings;

/** One explicitly armed, private observation. It never turns the TV off or on. */
final class StandbyCheck {
  private static volatile String observer="";
  static void observerStarted(){observer=java.util.UUID.randomUUID().toString();}
  static void observerStopped(){observer="";}
  private static boolean sameObserver(SharedPreferences p){return !observer.isEmpty()&&observer.equals(p.getString("observer",""));}
  private static SharedPreferences state(Context c){return c.getSharedPreferences("standby_check",0);}
  private static int boot(Context c){return Settings.Global.getInt(c.getContentResolver(),Settings.Global.BOOT_COUNT,-1);}
  static synchronized void arm(Context c){state(c).edit().clear().putLong("armed",SystemClock.elapsedRealtime()).putInt("boot",boot(c)).putString("observer",observer).apply();}
  static synchronized void cancel(Context c){state(c).edit().clear().apply();}
  static synchronized void screen(Context c,boolean interactive){
    SharedPreferences p=state(c);long now=SystemClock.elapsedRealtime();long armed=p.getLong("armed",0);
    if(!sameObserver(p)||boot(c)<0||armed<=0||now<armed||p.getInt("boot",-2)!=boot(c)||p.contains("duration"))return;
    if(!interactive&&!p.contains("off"))p.edit().putLong("off",now).apply();
    else if(interactive&&p.contains("off"))p.edit().putLong("duration",Math.max(0,now-p.getLong("off",now))).apply();
  }
  static boolean canConfirm(Context c){
    SharedPreferences p=state(c);return boot(c)>=0&&p.contains("duration")&&!p.getBoolean("alexa_confirmed",false)&&p.getInt("boot",-2)==boot(c);
  }
  static synchronized void confirm(Context c){if(canConfirm(c))state(c).edit().putBoolean("alexa_confirmed",true).apply();}
  static String summary(Context c){
    SharedPreferences p=state(c);
    if(!p.contains("armed"))return "Nenhum teste de espera registrado.";
    if(boot(c)<0)return "Não foi possível identificar o ciclo atual do Android nesta TV.";
    if(p.getInt("boot",-2)!=boot(c))return "A TV reiniciou durante ou após o teste. Comece uma nova medição.";
    if(!p.contains("duration")&&!sameObserver(p))return "O serviço interrompeu a observação. Comece uma nova medição.";
    if(p.contains("duration"))return "Intervalo observado: "+(p.getLong("duration",0)/1000)+" s. "+
      (p.getBoolean("alexa_confirmed",false)?"Despertar pela Alexa confirmado por você.":"Origem do despertar ainda não confirmada.");
    return p.contains("off")?"Tela entrou em espera. Agora experimente ligar pela Alexa.":"Desligue a TV e tente ligar pela Alexa após o intervalo escolhido.";
  }
}
