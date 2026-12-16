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
  static final class Detected {final JSONObject profile;final String source;Detected(JSONObject p,String s){profile=p;source=s;}}
  static Detected collect(Context context,LocalAdb adb)throws Exception{
    String country=Settings.System.getString(context.getContentResolver(),"tcl_sys_country_code");
    if(country==null||country.trim().isEmpty()){
      try{country=context.getResources().getConfiguration().getLocales().get(0).getCountry();}catch(Exception ignored){}
      if(country==null||country.trim().isEmpty()){
        String zone=TimeZone.getDefault().getID();
        if(zone.contains("Sao_Paulo")||zone.contains("Bahia")||zone.contains("Fortaleza")||zone.contains("Recife")
            ||zone.contains("Manaus")||zone.contains("Rio_Branco")||zone.contains("Belem"))country="BR";
      }
    }
    if(!"BR".equalsIgnoreCase(country))throw new IOException("Este assistente está validado para TVs TCL configuradas para Brasil. Não altere o país para continuar.");
    String client=adb.shell("getprop ro.product.clientType").trim();
    if(client.isEmpty())client=adb.shell("getprop persist.tcl.client_type").trim();
    String firmware=adb.shell("getprop ro.software.version_id").trim();
    String wifi=adb.shell("cmd wifi status");Matcher match=Pattern.compile("(?i)\\bMAC:\\s*([0-9a-f]{2}(?::[0-9a-f]{2}){5})").matcher(wifi);
    String mac=match.find()?match.group(1):null;
    if(mac==null){
      Matcher address=Pattern.compile("(?i)\\b([0-9a-f]{2}(?::[0-9a-f]{2}){5})\\b").matcher(adb.shell("cat /sys/class/net/wlan0/address").trim());
      if(address.find())mac=address.group(1);
    }
    if(mac==null){
      Matcher link=Pattern.compile("(?i)\\blink/ether\\s+([0-9a-f]{2}(?::[0-9a-f]{2}){5})").matcher(adb.shell("ip -o link show wlan0").trim());
      if(link.find())mac=link.group(1);
    }
    mac=mac==null?null:mac.toLowerCase(Locale.ROOT);
    String wire=detectWireMac(context);
    if(mac==null&&wire==null)throw new IOException("Conecte esta TV ao Wi-Fi ou à rede Ethernet para identificar seu endereço de rede e tente novamente.");
    String macField=composeMacField(mac,wire);
    String id="",source="tcl";
    try{
      Class<?> sm=Class.forName("android.os.ServiceManager");IBinder binder=(IBinder)sm.getMethod("getService",String.class).invoke(null,"deviceinfo");
      Class<?> stub=Class.forName("com.tcl.os.ITclDeviceInfoManager$Stub");Object service=stub.getMethod("asInterface",IBinder.class).invoke(null,binder);
      id=(String)Class.forName("com.tcl.os.ITclDeviceInfoManager").getMethod("getDeviceID").invoke(service);
    }catch(Exception|LinkageError unavailable){id="";}
    if(id==null||id.trim().isEmpty()){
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
        String nativeId=adb.shell("logcat -d -v raw -t 400 -s thal_mid_key:D '*:S' | grep -a -E 'thal_read_deviceId.*(dev_id=|p_buf=)' || true");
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
  private static final Pattern MAC_VALUE=Pattern.compile("(?i)(?<![0-9a-f])[0-9a-f]{2}(?::[0-9a-f]{2}){5}(?![0-9a-f])");
  private static String normalizeMac(String value){if(value==null)return null;Matcher m=MAC_VALUE.matcher(value);return m.find()?m.group().toLowerCase(Locale.ROOT):null;}
  static String detectWireMac(Context context){
    String mac=null;
    try{Class<?> factory=Class.forName("com.tcl.factory.FactoryManager");Object manager=factory.getMethod("getInstance",Context.class).invoke(null,context);Object value=factory.getMethod("doGetMacAddress").invoke(manager);if(value instanceof String)mac=normalizeMac((String)value);}catch(Exception|LinkageError ignored){}
    if(mac==null)try{java.util.Enumeration<java.net.NetworkInterface> interfaces=java.net.NetworkInterface.getNetworkInterfaces();while(interfaces!=null&&interfaces.hasMoreElements()){java.net.NetworkInterface ni=interfaces.nextElement();if("eth0".equalsIgnoreCase(ni.getName())){byte[] hw=ni.getHardwareAddress();if(hw!=null&&hw.length==6){StringBuilder s=new StringBuilder();for(int i=0;i<6;i++){if(i>0)s.append(':');s.append(String.format(Locale.ROOT,"%02x",hw[i]&255));}mac=s.toString();break;}}}}catch(Exception ignored){}
    if(mac==null)try(java.io.BufferedReader r=new java.io.BufferedReader(new java.io.FileReader("/sys/class/net/eth0/address"))){mac=normalizeMac(r.readLine());r.close();}catch(Exception ignored){}
    return mac;
  }
  static String composeMacField(String wireless,String wire){
    StringBuilder value=new StringBuilder();
    if(wire!=null&&!wire.isEmpty())value.append("wire=").append(wire);
    if(wireless!=null&&!wireless.isEmpty()){if(value.length()>0)value.append("-wireless=");else value.append("wireless=");value.append(wireless);}
    return value.toString();
  }
  static boolean ensureWireMac(Context context,JSONObject profile){
    try{
      String current=profile.optString("mac","");
      if(current.toLowerCase(Locale.ROOT).contains("wire="))return false;
      String wire=detectWireMac(context);if(wire==null)return false;
      if(current.toLowerCase(Locale.ROOT).contains(wire))return false;
      String wireless=null;
      Matcher linked=Pattern.compile("(?i)wireless=([0-9a-f]{2}(?::[0-9a-f]{2}){5})").matcher(current);
      if(linked.find())wireless=linked.group(1).toLowerCase(Locale.ROOT);
      else{Matcher any=MAC_VALUE.matcher(current);while(any.find()){String candidate=any.group().toLowerCase(Locale.ROOT);if(!candidate.equals(wire)){wireless=candidate;break;}}}
      String rebuilt=composeMacField(wireless,wire);
      if(rebuilt.isEmpty()||rebuilt.equalsIgnoreCase(current))return false;
      profile.put("mac",rebuilt);return true;
    }catch(Exception ignored){return false;}
  }
}
