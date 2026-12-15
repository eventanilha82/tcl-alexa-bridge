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
    if(!p.contains("armed"))return c.getString(R.string.ui_392b3095fed2);
    if(boot(c)<0)return c.getString(R.string.ui_65843ff599f0);
    if(p.getInt("boot",-2)!=boot(c))return c.getString(R.string.ui_3d41e36ea5da);
    if(!p.contains("duration")&&!sameObserver(p))return c.getString(R.string.ui_207710fe6e7a);
    if(p.contains("duration"))return c.getString(R.string.ui_b57acb05718e)+(p.getLong("duration",0)/1000)+" s. "+
      (p.getBoolean("alexa_confirmed",false)?c.getString(R.string.ui_a31b8405a370):c.getString(R.string.ui_7f8dc73f3860));
    return p.contains("off")?c.getString(R.string.ui_e62f50ceddeb):c.getString(R.string.ui_64e09ecf5ef7);
  }
}
