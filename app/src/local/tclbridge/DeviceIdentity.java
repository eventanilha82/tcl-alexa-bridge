package local.tclbridge;
import android.content.Context;
import android.os.IBinder;
import android.provider.Settings;
import java.io.IOException;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.*;
import org.json.JSONObject;

/** Collects this TV only. Never copies another installation's identifiers or credentials. */
final class DeviceIdentity {
  // Native client type reported by the Semp 50S62 (G09).
  static boolean isSemp50S62(String client){
    return "SEM-LA-TC8000-S1".equals(client == null ? null : client.trim());
  }

  static boolean missingCountry(String country){
    return country==null||country.trim().isEmpty();
  }

  static boolean isBrazil(String country){
    return country!=null&&"BR".equalsIgnoreCase(country.trim());
  }

  static final class Detected {final JSONObject profile;final String source;Detected(JSONObject p,String s){profile=p;source=s;}}
  static Detected collect(Context context,LocalAdb adb)throws Exception{
    boolean legacy=TvPreparation.isLegacyG07();
    String country=Settings.System.getString(context.getContentResolver(),"tcl_sys_country_code");
    String client=adb.shell("getprop ro.product.clientType");
    if(legacy&&client.trim().isEmpty())client=adb.shell("getprop persist.tcl.client_type");
    if(isSemp50S62(client)&&missingCountry(country)){
      country=adb.shell("getprop ro.odm.tcl.countrycode");
    }
    if(legacy&&missingCountry(country)){
      country=context.getResources().getConfiguration().getLocales().get(0).getCountry();
      if(country.isEmpty()&&TimeZone.getDefault().getID().matches(
          "America/(Sao_Paulo|Bahia|Fortaleza|Recife|Manaus|Rio_Branco|Belem|Araguaina|Campo_Grande|Cuiaba|Maceio|Porto_Velho|Boa_Vista|Santarem|Noronha)"))country="BR";
    }
    if(!(isSemp50S62(client)?isBrazil(country):"BR".equalsIgnoreCase(country)))throw new IOException("Este assistente está validado para TVs TCL configuradas para Brasil. Não altere o país para continuar.");
    String firmware=adb.shell("getprop ro.software.version_id");
    Matcher match=Pattern.compile("(?i)\\bMAC:\\s*([0-9a-f]{2}(?::[0-9a-f]{2}){5})").matcher(legacy?optionalShell(adb,"cmd wifi status"):adb.shell("cmd wifi status"));
    String wifi=match.find()?match.group(1).toLowerCase(Locale.ROOT):null;
    String wire=null;
    if(legacy){
      wifi=usableMac(wifi);
      if(wifi==null)wifi=usableMac(optionalShell(adb,"cat /sys/class/net/wlan0/address"));
      wire=usableMac(optionalShell(adb,"cat /sys/class/net/eth0/address"));
      if(wire==null)wire=usableMac(optionalShell(adb,"ip -o link show eth0"));
    }
    if(wifi==null&&wire==null)throw new IOException("Conecte esta TV à rede para identificar seu endereço e tente novamente.");
    String macField=wire==null?"wireless="+wifi:
        wifi==null||wire.equals(wifi)?"wire="+wire:"wire="+wire+"-wireless="+wifi;
    String id="",source="tcl";
    try{
      Class<?> sm=Class.forName("android.os.ServiceManager");IBinder binder=(IBinder)sm.getMethod("getService",String.class).invoke(null,"deviceinfo");
      Class<?> stub=Class.forName("com.tcl.os.ITclDeviceInfoManager$Stub");Object service=stub.getMethod("asInterface",IBinder.class).invoke(null,binder);
      id=(String)Class.forName("com.tcl.os.ITclDeviceInfoManager").getMethod("getDeviceID").invoke(service);
    }catch(Exception|LinkageError unavailable){id="";}
    if(legacy&&(id==null||id.trim().isEmpty())){
      try{
        Class<?> factory=Class.forName("com.tcl.factory.FactoryManager");
        Object manager=factory.getMethod("getInstance",Context.class).invoke(null,context);
        Object value=factory.getMethod("doGetDeviceID").invoke(manager);
        if(value instanceof String){String candidate=((String)value).trim();if(candidate.matches("[A-Za-z0-9:_-]{8,128}")){source="tcl_factory";id=candidate;}}
      }catch(Exception|LinkageError ignored){}
    }
    if(id==null||id.trim().isEmpty()){
      source="tcl_native_diagnostic";
      for(int attempt=0;attempt<10;attempt++){
        String nativeId=adb.shell((legacy?"logcat":"logcat --uid=0")+" -d -v raw -t 400 -s thal_mid_key:D '*:S' | grep -a -E 'thal_read_deviceId.*(dev_id=|p_buf=)' || true");
        Matcher values=Pattern.compile("(?:dev_id|p_buf)\\s*=\\s*([0-9a-fA-F]{40})(?![0-9a-fA-F])").matcher(nativeId);
        java.util.Set<String> unique=new java.util.HashSet<>();while(values.find())unique.add(values.group(1).toLowerCase(Locale.ROOT));
        if(unique.size()>1)throw new IOException("A identificação TCL retornou dados inconsistentes. Não foi criado um perfil.");
        if(unique.size()==1){id=unique.iterator().next();break;}
        Thread.sleep(1000);
      }
      if(id==null||id.isEmpty())throw new IOException("A TCL ainda não disponibilizou a identificação desta TV. Abra o SmartAlexa e tente novamente. Nenhum identificador foi inventado.");
    }
    JSONObject profile=new JSONObject().put("city","").put("client_type",client).put("country","52").put("dev_desp","").put("device_id",id).put("mac",macField).put("netWork_standby","on").put("software_version",firmware).put("tv_name",Settings.Global.getString(context.getContentResolver(),"device_name"));
    return new Detected(RegistryClient.validateProfile(profile),source);
  }
  private static String optionalShell(LocalAdb adb,String command)throws IOException{
    try{return adb.shell(command);}
    catch(LocalAdb.ShellRejected rejected){if(adb.isClosed())throw rejected;return "";}
  }
  private static final Pattern MAC_VALUE=Pattern.compile("(?i)(?<![0-9a-f:])[0-9a-f]{2}(?::[0-9a-f]{2}){5}(?![0-9a-f:])");
  static String usableMac(String value){
    if(value==null)return null;
    Matcher match=MAC_VALUE.matcher(value);
    if(!match.find())return null;
    String mac=match.group().toLowerCase(Locale.ROOT);
    return mac.equals("02:00:00:00:00:00")||mac.equals("00:00:00:00:00:00")
        ||(Integer.parseInt(mac.substring(0,2),16)&1)!=0?null:mac;
  }
}
