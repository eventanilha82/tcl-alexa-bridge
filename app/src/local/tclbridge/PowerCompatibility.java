package local.tclbridge;
import android.content.*;import android.os.PowerManager;import android.os.Build;import android.provider.Settings;

/** Global standby change is opt-in; preserve the user's original value. */
final class PowerCompatibility {
 static boolean hasLowPowerStandby(){return Build.VERSION.SDK_INT>=33;}
 static boolean exempt(Context c){PowerManager pm=(PowerManager)c.getSystemService(Context.POWER_SERVICE);
  if(Build.VERSION.SDK_INT>=34)return pm.isExemptFromLowPowerStandby();
  return !hasLowPowerStandby()||!pm.isLowPowerStandbyEnabled();}
 static String policy(Context c){if(!hasLowPowerStandby())return "legacy";boolean effective=((PowerManager)c.getSystemService(Context.POWER_SERVICE)).isLowPowerStandbyEnabled();
  int stored=Settings.Global.getInt(c.getContentResolver(),KEY,-1);
  if((stored==0||stored==1)&&effective!=(stored==1))return "pending";
  return effective?"restricted":"open";}
 static boolean enabled(Context c){return c.getSharedPreferences("bridge",0).getBoolean("standby_compatibility",false);}
 private static final String KEY="low_power_standby_enabled";
 private static void writeAndCheck(Context c,String value){
  boolean written=value==null?Settings.Global.putString(c.getContentResolver(),KEY,null)
    :Settings.Global.putInt(c.getContentResolver(),KEY,Integer.parseInt(value));
  if(!written||!java.util.Objects.equals(Settings.Global.getString(c.getContentResolver(),KEY),value))
    throw new IllegalStateException("A TV não confirmou a política de espera");
 }
 static synchronized void setEnabled(Context c,boolean enabled)throws Exception{
  SharedPreferences p=c.getSharedPreferences("bridge",0);
  if(!hasLowPowerStandby()){
   if(!p.edit().putBoolean("standby_compatibility",enabled).commit())throw new IllegalStateException("Não foi possível salvar o estado de energia");
   return;
  }
  PowerManager pm=(PowerManager)c.getSystemService(Context.POWER_SERVICE);
  boolean wasEnabled=p.getBoolean("standby_compatibility",false),hadOriginal=p.contains("standby_original");
  String rawBefore=Settings.Global.getString(c.getContentResolver(),KEY);
  int before="0".equals(rawBefore)?0:"1".equals(rawBefore)?1:pm.isLowPowerStandbyEnabled()?1:0;
  int original=p.getInt("standby_original",before);
  if(enabled&&c.checkSelfPermission("android.permission.WRITE_SECURE_SETTINGS")!=android.content.pm.PackageManager.PERMISSION_GRANTED)
   throw new SecurityException("Permissão ADB de energia ainda não concedida");
  if(!enabled&&!hadOriginal){
   if(!p.edit().putBoolean("standby_compatibility",false).commit())throw new IllegalStateException("Não foi possível salvar o estado de energia");
   return;
  }
  if(enabled&&!hadOriginal&&!p.edit().putInt("standby_original",original).commit())
   throw new IllegalStateException("Não foi possível salvar a configuração anterior");
  PowerAttempt.run(()->{
   int target=enabled?0:original;
   if(!String.valueOf(target).equals(rawBefore))writeAndCheck(c,String.valueOf(target));
   SharedPreferences.Editor edit=p.edit().putBoolean("standby_compatibility",enabled);
   if(!enabled)edit.remove("standby_original");
   if(!edit.commit())throw new IllegalStateException("Não foi possível salvar o estado de energia");
  },()->{
   // Keep a valid baseline if the device refuses the recovery write.
   if(!java.util.Objects.equals(Settings.Global.getString(c.getContentResolver(),KEY),rawBefore))
    writeAndCheck(c,rawBefore);
   SharedPreferences.Editor edit=p.edit().putBoolean("standby_compatibility",wasEnabled);
   if(hadOriginal)edit.putInt("standby_original",original);else edit.remove("standby_original");
   if(!edit.commit())throw new IllegalStateException("Não foi possível confirmar a recuperação da energia");
  });
 }
 static synchronized void apply(Context c){if(hasLowPowerStandby()&&enabled(c)&&((PowerManager)c.getSystemService(Context.POWER_SERVICE)).isLowPowerStandbyEnabled()){
  if(!Settings.Global.putInt(c.getContentResolver(),KEY,0))throw new IllegalStateException("Configuração de energia recusada");
 }}
}
