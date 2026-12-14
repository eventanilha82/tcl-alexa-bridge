package local.tclbridge;
import android.content.*;import android.os.PowerManager;import android.os.Build;import android.provider.Settings;

/** Global standby change is opt-in; preserve the user's original value. */
final class PowerCompatibility {
 static boolean hasLowPowerStandby(){return Build.VERSION.SDK_INT>=33;}
 static boolean exempt(Context c){PowerManager pm=(PowerManager)c.getSystemService(Context.POWER_SERVICE);
  if(Build.VERSION.SDK_INT>=34)return pm.isExemptFromLowPowerStandby();
  return !hasLowPowerStandby()||!pm.isLowPowerStandbyEnabled();}
 static String policy(Context c){if(!hasLowPowerStandby())return "legacy";return ((PowerManager)c.getSystemService(Context.POWER_SERVICE)).isLowPowerStandbyEnabled()?"restricted":"open";}
 static boolean enabled(Context c){return c.getSharedPreferences("bridge",0).getBoolean("standby_compatibility",false);}
 static synchronized void setEnabled(Context c,boolean enabled){
  SharedPreferences p=c.getSharedPreferences("bridge",0);PowerManager pm=(PowerManager)c.getSystemService(Context.POWER_SERVICE);
  if(!hasLowPowerStandby()){p.edit().putBoolean("standby_compatibility",enabled).commit();return;}
  if(enabled){
   if(c.checkSelfPermission("android.permission.WRITE_SECURE_SETTINGS")!=android.content.pm.PackageManager.PERMISSION_GRANTED)throw new SecurityException("Permissão ADB de energia ainda não concedida");
   int original=p.contains("standby_original")?p.getInt("standby_original",1):(pm.isLowPowerStandbyEnabled()?1:0);
   if(!p.contains("standby_original")&&!p.edit().putInt("standby_original",original).commit())throw new IllegalStateException("Não foi possível salvar a configuração anterior");
   if(!Settings.Global.putInt(c.getContentResolver(),"low_power_standby_enabled",0))throw new IllegalStateException("A TV não aceitou a configuração de energia");
   if(!p.edit().putInt("standby_original",original).putBoolean("standby_compatibility",true).commit())throw new IllegalStateException("Não foi possível salvar o estado de energia");
  }else{
   if(p.contains("standby_original")&&!Settings.Global.putInt(c.getContentResolver(),"low_power_standby_enabled",p.getInt("standby_original",1)))throw new IllegalStateException("Não foi possível restaurar a energia");
   p.edit().putBoolean("standby_compatibility",false).remove("standby_original").commit();
  }
 }
 static synchronized void apply(Context c){if(hasLowPowerStandby()&&enabled(c)&&((PowerManager)c.getSystemService(Context.POWER_SERVICE)).isLowPowerStandbyEnabled()){
  if(!Settings.Global.putInt(c.getContentResolver(),"low_power_standby_enabled",0))throw new IllegalStateException("Configuração de energia recusada");
 }}
}
