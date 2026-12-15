package local.tclbridge;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.net.Uri;
import android.provider.Settings;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;

public class MainActivity extends Activity {
  final Handler handler=new Handler(Looper.getMainLooper());
  final Runnable refresh=new Runnable(){public void run(){render();handler.postDelayed(this,1000);}};
  JSONObject state=new JSONObject();
  LinearLayout frame,body;
  String testBack="home";
  TextView headline,detail,account,cloud,observation,energy;
  Button primary,markEffect,markNoEffect,markWake;
  String page="home",effect="";
  int command;
  long armed,attemptId;
  String executorStatus="";
  boolean watching,energyWorking;
  int dp(int n){return Aurora.dp(this,n);}
  SharedPreferences prefs(){return getSharedPreferences("bridge",0);}
  JSONObject readState(){try{return new JSONObject(new String(java.nio.file.Files.readAllBytes(new File(getFilesDir(),"state.json").toPath()),java.nio.charset.StandardCharsets.UTF_8));}catch(Exception e){return new JSONObject();}}
  @Override public void onCreate(Bundle saved){super.onCreate(saved);getExternalFilesDir(null);state=readState();
    if(!new File(getFilesDir(),"device-profile.json").exists()||!state.optBoolean("linked")&&!prefs().getBoolean("setup_complete",false)){setup();finish();return;}
    panel("home");
    if(prefs().getBoolean("enabled",false))start("START");
  }
  void setup(){startActivity(new Intent(this,SetupActivity.class));}
  void label(String value,int size,int color){TextView t=Aurora.text(this,value,size,color);t.setPadding(0,dp(6),0,dp(9));body.addView(t);}
  void title(String value){headline=Aurora.title(this,value,46);body.addView(headline);}
  Button button(String text,boolean emphasis,int icon,Runnable action){
    Button b=new Button(this);b.setId(View.generateViewId());b.setText(text);Aurora.style(b,emphasis);
    if(icon!=0)Aurora.icon(b,icon);
    LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2);p.topMargin=dp(9);body.addView(b,p);
    b.setOnClickListener(v->action.run());return b;
  }
  void panel(String next){
    page=next;primary=null;headline=null;detail=null;observation=null;energy=null;markWake=null;markEffect=null;markNoEffect=null;
    frame=Aurora.column(this);frame.setPadding(dp(60),dp(36),dp(60),dp(28));frame.setBackgroundResource(R.drawable.aurora_background);
    LinearLayout brand=Aurora.column(this);
    brand.addView(Aurora.title(this,getString(R.string.ui_3048e4830c7f),25));
    String model=Build.MODEL==null?getString(R.string.ui_fc20a0a292aa):Build.MODEL.trim();brand.addView(Aurora.text(this,model.isEmpty()?getString(R.string.ui_fc20a0a292aa):model,17,Aurora.MUTED));frame.addView(brand);
    ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);scroll.setClipToPadding(false);scroll.setFocusable(false);
    frame.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));body=Aurora.column(this);scroll.addView(body);body.setPadding(0,dp(next.equals("home")?54:18),0,dp(10));setContentView(frame);
    if(next.equals("home")){
      title(getString(R.string.ui_13ca9c02dfb2));detail=Aurora.text(this,"",23,Aurora.MUTED);body.addView(detail);
      primary=button(getString(R.string.ui_7c87bea22215),true,0,this::mainAction);
      button(getString(R.string.ui_871f24c4cdaf),false,R.drawable.ic_settings,()->panel("settings"));
      View rule=new View(this);rule.setBackgroundColor(0x5568a2d2);frame.addView(rule,new LinearLayout.LayoutParams(-1,dp(1)));
      LinearLayout footer=new LinearLayout(this);footer.setPadding(0,dp(12),0,0);frame.addView(footer);
      account=Aurora.text(this,"",18,Aurora.MUTED);Aurora.icon(account,R.drawable.ic_person_check);footer.addView(account);
      cloud=Aurora.text(this,"",18,Aurora.MUTED);cloud.setPadding(dp(28),0,0,0);footer.addView(cloud);
    }else if(next.equals("settings")){
      title(getString(R.string.ui_871f24c4cdaf));label(getString(R.string.ui_02092b82e965),22,Aurora.MUTED);
      primary=button(getString(R.string.ui_dbe94972d2f4),true,R.drawable.ic_hearing,this::chooseCommand);
      button(getString(R.string.ui_7ef3af23ff93),false,R.drawable.ic_bolt,()->panel("energy"));
      button(getString(R.string.ui_03d25dc09208),false,0,this::favorite);
      button(getString(R.string.ui_051e59ea4d99),false,R.drawable.ic_hearing,()->panel("local"));
      button(getString(R.string.ui_2f56342845a1),false,0,this::shareSummary);
      button(getString(R.string.ui_8f453e63fe4d),false,R.drawable.ic_settings,this::settings);
      button(getString(R.string.ui_6da1db5a662b),false,0,()->panel("home"));
    }else if(next.equals("local")){
      title(getString(R.string.ui_051e59ea4d99));label(getString(R.string.ui_7083bd57d72e),21,Aurora.MUTED);
      observation=Aurora.text(this,"",20,Aurora.MUTED);body.addView(observation);
      primary=button(getString(R.string.ui_d9331806d208),true,0,()->{
        Button scan=primary;scan.setEnabled(false);observation.setText(getString(R.string.ui_5cf8507e323a));
        new Thread(()->{JSONObject result=TvPreparation.components(this);runOnUiThread(()->{
          if(!isFinishing()&&!isDestroyed()&&primary==scan){observation.setText(result.optString("message"));scan.setEnabled(true);if(frame.findFocus()==null)scan.requestFocus();}
        });},"check-tcl-components").start();
      });
      button(getString(R.string.ui_8d303e8bac4b),false,0,this::testLocalVolume);
      button(getString(R.string.ui_2f56342845a1),false,0,this::shareSummary);
      button(getString(R.string.ui_6da1db5a662b),false,0,()->panel("settings"));
    }else if(next.equals("test")){
      title(getString(R.string.ui_ecd1f08853dd));
      String channel=prefs().getString("favorite_channel","");
      String phrase=CommandChecks.phrase(this,command,channel);
      detail=Aurora.text(this,getString(R.string.ui_b6f96c88ac6a)+phrase+getString(R.string.ui_bebe5becf894),22,Aurora.INK);body.addView(detail);
      observation=Aurora.text(this,"",20,Aurora.MUTED);body.addView(observation);
      primary=button(getString(R.string.ui_902772334734),true,0,this::armCommand);
      markEffect=button(getString(R.string.ui_03eb042462dd),false,0,()->{effect=getString(R.string.ui_cf7dee8ba3c9);watching=false;render();});
      markNoEffect=button(getString(R.string.ui_9a9e6f11736a),false,0,()->{effect=getString(R.string.ui_c5d14862dbff);watching=false;render();});
      Button back=button(getString(R.string.ui_6da1db5a662b),false,0,()->panel(testBack));
      markEffect.setNextFocusDownId(markNoEffect.getId());
      markNoEffect.setNextFocusDownId(back.getId());
    }else if(next.equals("energy")){
      title(getString(R.string.ui_7ef3af23ff93));
      label(getString(R.string.ui_b7ea9eaafbd8),21,Aurora.MUTED);
      energy=Aurora.text(this,"",20,Aurora.INK);body.addView(energy);
      primary=button(getString(R.string.ui_c0ec7f7628d2),true,0,()->{
        if(!live()||!prefs().getBoolean("enabled",false)){toast(getString(R.string.ui_a29b493a23e1));return;}
        StandbyCheck.arm(this);render();});
      markWake=button(getString(R.string.ui_19eef8622ebb),false,0,()->{StandbyCheck.confirm(this);render();});
      button(getString(R.string.ui_c564640c70bd),false,0,()->{StandbyCheck.cancel(this);render();});
      button(getString(R.string.ui_9c044eab1e01),false,0,()->startActivity(new Intent(this,SetupActivity.class).putExtra("open_energy",true)));
      button(getString(R.string.ui_93b5f05d4ddd),false,0,this::restorePower);
      button(getString(R.string.ui_6da1db5a662b),false,0,()->panel("settings"));
    }
    render();if(primary!=null)primary.requestFocus();
  }
  boolean live(){long age=System.currentTimeMillis()-state.optLong("updated_at");return age>=0&&age<7000&&state.optBoolean("service_running");}
  boolean linked(){return state.optBoolean("linked")||(!live()&&prefs().getBoolean("setup_complete",false));}
  boolean ready(){return live()&&prefs().getBoolean("enabled",false)&&linked()&&state.optBoolean("connected")&&state.optBoolean("executor")&&!state.optBoolean("draining");}
  void mainAction(){
    if(state.optBoolean("draining")&&live()){start("START");return;}
    if(!linked()){setup();return;}
    if(ready()){chooseCommand();return;}
    start(prefs().getBoolean("enabled",false)?"RECONNECT":"START");
  }
  void chooseCommand(){
    new AlertDialog.Builder(this).setTitle(getString(R.string.ui_f85cb2c10862)).setItems(CommandChecks.names(this),(d,i)->{
      if(i==5&&prefs().getString("favorite_channel","").isEmpty()){favorite();return;}
      testBack=page;command=i;watching=false;armed=0;attemptId=0;effect="";executorStatus="";panel("test");
    }).setNegativeButton(getString(R.string.ui_6da1db5a662b),null).show();
  }
  void favorite(){
    EditText field=new EditText(this);field.setSingleLine(true);field.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);field.setHint(getString(R.string.ui_c9b5aea1c696));
    field.setText(prefs().getString("favorite_channel",""));
    AlertDialog dialog=new AlertDialog.Builder(this).setTitle(getString(R.string.ui_03d25dc09208)).setMessage(getString(R.string.ui_40f842618d41))
      .setView(field).setNegativeButton(getString(R.string.ui_6da1db5a662b),null).setNeutralButton(getString(R.string.ui_765fbe39a2a7),(d,w)->prefs().edit().remove("favorite_channel").apply()).setPositiveButton(getString(R.string.ui_93bf2d32ec33),null).create();
    dialog.show();dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{String channel=CommandChecks.channel(field.getText().toString());
      if(channel.isEmpty()){field.setError(getString(R.string.ui_96c8a3741b1f));return;}
      prefs().edit().putString("favorite_channel",channel).apply();dialog.dismiss();testBack=page;command=5;watching=false;armed=0;attemptId=0;effect="";executorStatus="";panel("test");});
  }
  void testLocalVolume(){
    state=readState();
    if(!live()||!state.optBoolean("executor")||state.optBoolean("draining")||!prefs().getBoolean("enabled",false)){
      toast(getString(R.string.ui_57ff3ffbec60));return;
    }
    testBack="local";command=0;armed=0;attemptId=0;watching=false;effect="";executorStatus="";panel("test");
    detail.setText(getString(R.string.ui_f2096d7a9708));
    primary.setText(getString(R.string.ui_a9c5d87ae424));primary.setOnClickListener(v->testLocalVolume());
    beginObservation();start("SELF_TEST");
  }
  void beginObservation(){
    armed=SystemClock.elapsedRealtime();watching=true;attemptId=0;effect="";executorStatus="";render();
  }
  void armCommand(){
    state=readState();
    if(!ready())toast(getString(R.string.ui_9d4bb964ef61));
    beginObservation();
  }
  void renderTest(){
    if(watching){
      JSONObject observations=state.optJSONObject("command_observations");JSONArray events=observations==null?null:observations.optJSONArray("events");
      if(live()&&events!=null)for(int i=0;i<events.length();i++){JSONObject item=events.optJSONObject(i);if(item==null||item.optLong("time")<armed||!CommandChecks.matches(command,item.optInt("type",-1)))continue;
        if(attemptId==0)attemptId=item.optLong("sequence");
        if(attemptId!=item.optLong("sequence"))continue;
        executorStatus=item.optString("status");if(!"pending".equals(executorStatus))watching=false;break;
      }
      if(watching&&SystemClock.elapsedRealtime()-armed>65000){watching=false;executorStatus=attemptId==0?"missing":"timeout";}
    }
    String got=attemptId!=0?getString(R.string.ui_58c3c5d66b77):armed==0?getString(R.string.ui_8badc040d48b):watching?getString(R.string.ui_3aa040dc0217):getString(R.string.ui_ba1d56376731);
    String response="ok".equals(executorStatus)?getString(R.string.ui_056de9577df7):"error".equals(executorStatus)?getString(R.string.ui_2d51b3f56456):"timeout".equals(executorStatus)?getString(R.string.ui_a661dbb46076):"pending".equals(executorStatus)?getString(R.string.ui_3aa040dc0217):getString(R.string.ui_9af42cf5cb35);
    String action="missing".equals(executorStatus)?getString(R.string.ui_9377780a4cb6):"error".equals(executorStatus)||"timeout".equals(executorStatus)?getString(R.string.ui_a3ab9c4f127a):"";
    String result=getString(R.string.ui_6cf07f1d077e)+got+"\nSmartAlexa: "+response+getString(R.string.ui_c3e4ad768b5e)+(effect.isEmpty()?getString(R.string.ui_6fb5c9cdc78d):effect);
    observation.setText(result+(action.isEmpty()?"":"\n\n"+action));
    if(armed>0&&!watching){
      String report=CommandChecks.names(this)[command]+("local".equals(testBack)?getString(R.string.ui_c87045c75741):getString(R.string.ui_88ef43f1b25a))+"\n"+result;
      String localeTag=reportLocaleTag();
      if(!report.equals(prefs().getString("last_command_summary",""))||!localeTag.equals(prefs().getString("last_command_summary_locale",""))) {
        prefs().edit().putString("last_command_summary",report).putString("last_command_summary_locale",localeTag).apply();
      }
    }
    primary.setText("local".equals(testBack)?getString(R.string.ui_a9c5d87ae424):watching?getString(R.string.ui_f05a9ff4fdfe):armed>0?getString(R.string.ui_ae3685a75f19):getString(R.string.ui_902772334734));
    show(markEffect,armed>0&&!watching&&!"local".equals(testBack));show(markNoEffect,armed>0&&!watching&&!"local".equals(testBack));
  }
  void show(Button button,boolean enabled){if(button.getVisibility()==(enabled?View.VISIBLE:View.GONE))return;if(!enabled&&button.hasFocus()&&primary!=null)primary.requestFocus();button.setVisibility(enabled?View.VISIBLE:View.GONE);}
  void render(){
    state=readState();
    if(page.equals("home")){
      boolean l=linked(),r=ready(),running=prefs().getBoolean("enabled",false),connected=live()&&state.optBoolean("connected");
      boolean saving=live()&&state.optBoolean("draining");
      String error=live()?UiMessages.translate(this,state.optString("configuration_error")):"";
      headline.setText(r?getString(R.string.ui_5f7f55aac116):saving?getString(R.string.ui_c42f8576528c):!l?getString(R.string.ui_8a249e896bb0):!running?getString(R.string.ui_6575b6491e9a):connected?getString(R.string.ui_99e0918c604f):getString(R.string.ui_64049d196507));
      detail.setText(r?getString(R.string.ui_70c06e34399a):saving?getString(R.string.ui_0a92d9050511):!error.isEmpty()?error:l?getString(R.string.ui_dfbc6c0e77df):getString(R.string.ui_7a3df4196c52));
      primary.setText(r?getString(R.string.ui_dbe94972d2f4):saving?getString(R.string.ui_a6a4efc600eb):!l?getString(R.string.ui_e489ccc9daff):!running?getString(R.string.ui_aa0f215fbf25):getString(R.string.ui_64d04acedf37));
      account.setText(l?getString(R.string.ui_a6ff180ad8c3):getString(R.string.ui_4d2ebb752633));cloud.setText(connected?getString(R.string.ui_710361fe9ac6):getString(R.string.ui_4f00d0c4cae8));Aurora.icon(cloud,connected?R.drawable.ic_link:R.drawable.ic_wifi_off);
    }else if(page.equals("test"))renderTest();
    else if(page.equals("energy")){
      boolean configured=Settings.System.getInt(getContentResolver(),"tcl_sys_network_standby_enabled",0)==1;
      String policy=state.optString("standby_policy","unknown");
      energy.setText(getString(R.string.ui_1c3878a02264)+(configured?getString(R.string.ui_be2cbbfb0284):getString(R.string.ui_2dc09dd36e23))+"\n"+(policy.equals("legacy")?getString(R.string.ui_e6c52adda2a9):getString(R.string.ui_34fb0fab14a7)+(policy.equals("restricted")?getString(R.string.ui_f21c4ff2bbb3):policy.equals("open")?getString(R.string.ui_b062fbd950ab):policy.equals("pending")?getString(R.string.ui_8e1c97fd6b7f):getString(R.string.ui_d7b3062d59c8)))+"\n"+StandbyCheck.summary(this));
      show(markWake,StandbyCheck.canConfirm(this));
    }
  }
  void restorePower(){
    if(energyWorking)return;
    if(!prefs().contains("network_standby_original_value")&&!prefs().contains("network_standby_original")&&!prefs().contains("standby_original")){toast(getString(R.string.ui_92daae7f3403));return;}
    new AlertDialog.Builder(this).setTitle(getString(R.string.ui_861e22feaf6e)).setMessage(getString(R.string.ui_d76006f20002))
      .setNegativeButton(getString(R.string.ui_6da1db5a662b),null).setPositiveButton(getString(R.string.ui_f9cdc1b4a703),(dialog,which)->{
        energyWorking=true;
        new Thread(()->{String message;
          try{TvPreparation.restorePower(this);message=getString(R.string.ui_8504baef7864);}
          catch(Exception e){message=getString(R.string.ui_0f0e350233dd);}
          final String result=message;runOnUiThread(()->{energyWorking=false;if(!isFinishing())toast(result);});
        },"restore-standby").start();
      }).show();
  }
  void shareSummary(){
    state=readState();
    String summary=getString(R.string.ui_41b9e6a8758d)+packageVersion(getPackageName())+" • Android API "+Build.VERSION.SDK_INT+"\nTTVSCore: "+packageVersion("com.tcl.ttvs")+"\nSmartAlexa: "+packageVersion("com.tcl.smartalexa")+getString(R.string.ui_8479200be01f)+linked()+getString(R.string.ui_5b599451a96e)+(live()&&state.optBoolean("connected"))+getString(R.string.ui_97ad07701b9b)+ready()+"\n"+StandbyCheck.summary(this);
    String lastReport=reportLocaleTag().equals(prefs().getString("last_command_summary_locale",""))
        ?prefs().getString("last_command_summary",getString(R.string.ui_7e958c65c1c7))
        :getString(R.string.ui_7e958c65c1c7);
    String report=summary+getString(R.string.ui_cdb71117f502)+lastReport;
    new AlertDialog.Builder(this).setTitle(getString(R.string.ui_2f56342845a1)).setMessage(report).setNegativeButton(getString(R.string.ui_6da1db5a662b),null).setPositiveButton(getString(R.string.ui_4a59e57d9d11),(d,w)->{
      ((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText(getString(R.string.ui_3048e4830c7f),report));toast(getString(R.string.ui_734c96ff5587));
    }).show();
  }
  String reportLocaleTag(){return getResources().getConfiguration().getLocales().get(0).getLanguage();}
  String packageVersion(String pkg){try{android.content.pm.PackageInfo i=getPackageManager().getPackageInfo(pkg,0);String version=i.versionName;return version!=null&&version.matches("[a-zA-Z0-9._-]{1,80}")?version+" ("+i.getLongVersionCode()+")":String.valueOf(i.getLongVersionCode());}catch(Exception e){return getString(R.string.ui_754543b97787);}}
  void start(String action){prefs().edit().putBoolean("enabled",!"PAUSE".equals(action)).apply();startForegroundService(new Intent(this,BridgeService.class).setAction(action));}
  void settings(){
    boolean boot=prefs().getBoolean("autostart",true);
    new AlertDialog.Builder(this).setTitle(getString(R.string.ui_8f453e63fe4d)).setItems(new String[]{getString(R.string.ui_d94fdca7dfba)+(boot?getString(R.string.ui_5076ebb6c5a4):getString(R.string.ui_bfbeb39807d7)),prefs().getBoolean("enabled",false)?getString(R.string.ui_81f2347e2458):getString(R.string.ui_aa0f215fbf25),getString(R.string.ui_ca2f6939f800),getString(R.string.ui_6490eaa6c0af),getString(R.string.ui_2278f28b7ec3),getString(R.string.ui_2bd04e4862bd),getString(R.string.ui_cec6b31ddd00)},(d,which)->{
      switch(which){
        case 0:prefs().edit().putBoolean("autostart",!boot).apply();RecoveryJob.schedule(this);break;
        case 1:start(prefs().getBoolean("enabled",false)?"PAUSE":"START");break;
        case 2:setup();break;
        case 3:open(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));break;
        case 4:start("UPDATE_PROFILE");break;
        case 5:groupDialog();break;
        case 6:new AlertDialog.Builder(this).setTitle(getString(R.string.ui_c68041e02b21)).setMessage(getString(R.string.ui_f052f3fa36c2)).setNegativeButton(getString(R.string.ui_c111e0ab9ddb),null).setPositiveButton(getString(R.string.ui_cfb7f1465947),(a,b)->start("LOGOUT")).show();break;
        default:break;
      }
    }).setNegativeButton(getString(R.string.ui_7b2006fd7af8),null).show();
  }
  void groupDialog(){EditText input=new EditText(this);input.setHint(getString(R.string.ui_c0e237dfa023));input.setInputType(InputType.TYPE_CLASS_NUMBER);new AlertDialog.Builder(this).setTitle(getString(R.string.ui_cd854ab92c03)).setView(input).setNegativeButton(getString(R.string.ui_c111e0ab9ddb),null).setPositiveButton(getString(R.string.ui_997bc1950bc7),(d,w)->{
    String code=input.getText().toString().trim();if(!code.matches("[0-9]{6}")){toast(getString(R.string.ui_98e617aaabd2));return;}getSharedPreferences("bridge",0).edit().putBoolean("enabled",true).apply();startForegroundService(new Intent(this,BridgeService.class).setAction("BIND_GROUP").putExtra("code",code));
  }).show();}
  void open(Intent i){try{startActivity(i);}catch(Exception e){toast(getString(R.string.ui_4132aba2c4df));}}
  void toast(String text){Toast.makeText(this,text,Toast.LENGTH_LONG).show();}
  @Override public void onBackPressed(){if("home".equals(page))super.onBackPressed();else panel("energy".equals(page)||"local".equals(page)?"settings":"test".equals(page)?testBack:"home");}
  @Override protected void onResume(){super.onResume();if(frame!=null)handler.post(refresh);}
  @Override protected void onPause(){handler.removeCallbacks(refresh);super.onPause();}
}
