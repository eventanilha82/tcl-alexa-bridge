package local.tclbridge;
import android.content.*;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import java.io.File;
import java.util.function.Consumer;

final class TvPreparation {
  static boolean hasProfile(Context c){try{RegistryClient.profile(c);return true;}catch(Exception e){return false;}}
  static boolean isLegacyG07(){return isLegacyG07(Build.VERSION.SDK_INT,Build.PRODUCT);}
  static boolean isLegacyG07(int sdk,String product){
    return sdk==30&&product!=null&&(product.equals("G07")||product.startsWith("G07_"));
  }
  private static boolean supportedVersion(PackageInfo info){
    return info.getLongVersionCode()>=613250000L||isLegacyG07()&&info.applicationInfo!=null
        &&(info.applicationInfo.flags&(ApplicationInfo.FLAG_SYSTEM|ApplicationInfo.FLAG_UPDATED_SYSTEM_APP))!=0;
  }
  private static boolean trustedSmartAlexa(PackageInfo info)throws Exception{
    if(info.signingInfo==null)return false;
    android.content.pm.Signature[] signers=info.signingInfo.getApkContentsSigners();
    return signers.length==1&&SmartAlexaInstaller.CERT.equals(SmartAlexaInstaller.hex(
        java.security.MessageDigest.getInstance("SHA-256").digest(signers[0].toByteArray())));
  }
  static org.json.JSONObject components(Context c){org.json.JSONObject result=new org.json.JSONObject();try{
    try{c.getPackageManager().getApplicationInfo("com.tcl.ttvs",0);}catch(PackageManager.NameNotFoundException e){return result.put("ready",false).put("message",c.getString(R.string.ui_5dd945ce5baf));}
    try{if(!NativeSigner.dryRun(c).optBoolean("verified"))throw new Exception();}catch(Exception e){return result.put("ready",false).put("message",c.getString(R.string.ui_b9d820cbfde0));}
    android.content.pm.PackageInfo smart;
    try{smart=c.getPackageManager().getPackageInfo("com.tcl.smartalexa",PackageManager.GET_SIGNING_CERTIFICATES);}catch(PackageManager.NameNotFoundException e){return result.put("ready",false).put("can_install_smartalexa",true).put("message",c.getString(R.string.ui_b1a259098056));}
    if(!trustedSmartAlexa(smart))return result.put("ready",false).put("message",c.getString(R.string.ui_6d0bf08902a1));
    if(!supportedVersion(smart))return result.put("ready",false).put("can_install_smartalexa",true).put("message",c.getString(R.string.ui_2abf7fef056f));
    return result.put("ready",true).put("message",smart.applicationInfo!=null&&!smart.applicationInfo.enabled?c.getString(R.string.ui_351c6f99e1d1):c.getString(R.string.ui_47ba07345a54));
  }catch(Exception e){try{result.put("ready",false).put("message",c.getString(R.string.ui_649c19dc59ec));}catch(Exception ignored){}return result;}}
  static void verifyNetworkStandby(LocalAdb adb,String value)throws Exception{
    if(!value.equals(adb.shell("settings get system tcl_sys_network_standby_enabled")))throw new java.io.IOException("A TV não confirmou o ajuste de espera por rede");
  }
  static void restoreNetworkStandby(LocalAdb adb,String original)throws Exception{
    if(!original.matches("0|1|null"))throw new java.io.IOException("Estado anterior da espera por rede indisponível");
    adb.shell(original.equals("null")?"settings delete system tcl_sys_network_standby_enabled":"settings put system tcl_sys_network_standby_enabled "+original);verifyNetworkStandby(adb,original);
  }
  static synchronized void restorePower(Context c)throws Exception{
    SharedPreferences p=c.getSharedPreferences("bridge",0);
    if(p.contains("network_standby_original_value")||p.contains("network_standby_original")){
      LocalAdb adb=new LocalAdb();
      try{adb.connect(message->{});restorePower(c,adb,p);}
      finally{adb.close();}
    }else restorePower(c,null,p);
  }
  private static void restorePower(Context c,LocalAdb adb,SharedPreferences p)throws Exception{
    String original=p.getString("network_standby_original_value",
      p.contains("network_standby_original")?String.valueOf(p.getInt("network_standby_original",0)):null);
    if(original!=null){
      String before=networkStandby(adb);
      PowerAttempt.run(()->{
        if(!before.equals(original))restoreNetworkStandby(adb,original);
        if(PowerCompatibility.enabled(c)||p.contains("standby_original"))PowerCompatibility.setEnabled(c,false);
      },()->restoreNetworkStandby(adb,before));
    }else if(PowerCompatibility.enabled(c)||p.contains("standby_original"))PowerCompatibility.setEnabled(c,false);
    if(!p.edit().remove("network_standby_original_value").remove("network_standby_original").commit())throw new java.io.IOException("Não foi possível salvar a restauração");
  }
  private static String networkStandby(LocalAdb adb)throws Exception{
    String value=adb.shell("settings get system tcl_sys_network_standby_enabled");
    if(!value.matches("0|1|null"))throw new java.io.IOException("Estado de espera por rede não reconhecido");
    return value;
  }
  static synchronized void run(Context c,LocalAdb adb,boolean standby,boolean saveProfile,Consumer<String> progress)throws Exception{
    if(!"local.tclbridge".equals(c.getPackageName()))throw new IllegalStateException(c.getString(R.string.ui_323b01dce186));
    adb.connect(progress);
    DeviceIdentity.Detected detected=null;
    if(!hasProfile(c)){progress.accept(c.getString(R.string.ui_c2c827bddd13));detected=DeviceIdentity.collect(c,adb);}
    progress.accept(c.getString(R.string.ui_e32d39981094));
    String[] commands={
      "pm enable com.tcl.smartalexa",
      "cmd appops set local.tclbridge RUN_ANY_IN_BACKGROUND allow","cmd appops set local.tclbridge SYSTEM_ALERT_WINDOW allow",
      "cmd appops set local.tclbridge TURN_SCREEN_ON allow","cmd appops set local.tclbridge WRITE_SETTINGS allow",
      "pm grant local.tclbridge android.permission.POST_NOTIFICATIONS","cmd deviceidle whitelist +local.tclbridge","cmd appops write-settings"};
    for(String command:commands){
      if(Build.VERSION.SDK_INT<33&&command.contains("POST_NOTIFICATIONS"))continue;
      try{adb.shell(command);}
      catch(LocalAdb.ShellRejected rejected){
        if(!isLegacyG07()||!command.contains("TURN_SCREEN_ON")
            ||!PowerAttempt.unsupportedVendorOp("TURN_SCREEN_ON",rejected.output))throw rejected;
      }
    }
    for(String op:new String[]{"AUTO_START","ASSOC_START"})for(String uid:new String[]{"","--uid "})try{
      adb.shell("cmd appops set "+uid+"local.tclbridge "+op+" allow");
    }catch(LocalAdb.ShellRejected rejected){
      if(!PowerAttempt.unsupportedVendorOp(op,rejected.output))throw rejected;
      if(isLegacyG07()&&"AUTO_START".equals(op))try{
        adb.shell("cmd appops set "+uid+"local.tclbridge APP_AUTO_START allow");
      }catch(LocalAdb.ShellRejected aliasRejected){
        if(!PowerAttempt.unsupportedVendorOp("APP_AUTO_START",aliasRejected.output))throw aliasRejected;
      }
      progress.accept(c.getString(R.string.ui_a48636d134b9)+op+c.getString(R.string.ui_ac7a89b1a4b0));
    }
    if(adb.isClosed())throw new java.io.IOException(c.getString(R.string.ui_b198b7fbe277));
    SharedPreferences settings=c.getSharedPreferences("bridge",0);
    if(standby){progress.accept(c.getString(R.string.ui_578fe295214a));if(PowerCompatibility.hasLowPowerStandby())adb.shell("pm grant local.tclbridge android.permission.WRITE_SECURE_SETTINGS");
      String before=networkStandby(adb);
      if(!settings.contains("network_standby_original_value")){
        String original=settings.contains("network_standby_original")?String.valueOf(settings.getInt("network_standby_original",0)):before;
        if(!original.matches("0|1|null")||!settings.edit().putString("network_standby_original_value",original).commit())
          throw new java.io.IOException(c.getString(R.string.ui_91033073e442));
      }
      PowerAttempt.run(()->{
        if(!"1".equals(before)){restoreNetworkStandby(adb,"1");}
        if(adb.isClosed())throw new java.io.IOException(c.getString(R.string.ui_b198b7fbe277));
        PowerCompatibility.setEnabled(c,true);
      },()->{if(!"1".equals(before))restoreNetworkStandby(adb,before);});
    }else restorePower(c,adb,settings);
    if(adb.isClosed())throw new java.io.IOException(c.getString(R.string.ui_b198b7fbe277));
    if(detected!=null&&saveProfile)RegistryClient.installDetected(c,detected);
    c.getSharedPreferences("bridge",0).edit().putBoolean("autostart",true).putInt("setup_permissions_version",1).commit();
    progress.accept(c.getString(R.string.ui_5fd0a6ec5beb));
  }
}
