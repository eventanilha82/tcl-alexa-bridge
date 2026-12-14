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
    brand.addView(Aurora.title(this,"Central Alexa",25));
    String model=Build.MODEL==null?"TV TCL":Build.MODEL.trim();brand.addView(Aurora.text(this,model.isEmpty()?"TV TCL":model,17,Aurora.MUTED));frame.addView(brand);
    ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);scroll.setClipToPadding(false);scroll.setFocusable(false);
    frame.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));body=Aurora.column(this);scroll.addView(body);body.setPadding(0,dp(next.equals("home")?54:18),0,dp(10));setContentView(frame);
    if(next.equals("home")){
      title("Verificando a TV…");detail=Aurora.text(this,"",23,Aurora.MUTED);body.addView(detail);
      primary=button("Aguarde",true,0,this::mainAction);
      button("Configurações",false,R.drawable.ic_settings,()->panel("settings"));
      View rule=new View(this);rule.setBackgroundColor(0x5568a2d2);frame.addView(rule,new LinearLayout.LayoutParams(-1,dp(1)));
      LinearLayout footer=new LinearLayout(this);footer.setPadding(0,dp(12),0,0);frame.addView(footer);
      account=Aurora.text(this,"",18,Aurora.MUTED);Aurora.icon(account,R.drawable.ic_person_check);footer.addView(account);
      cloud=Aurora.text(this,"",18,Aurora.MUTED);cloud.setPadding(dp(28),0,0,0);footer.addView(cloud);
    }else if(next.equals("settings")){
      title("Configurações");label("Controle, vínculo e energia desta TV.",22,Aurora.MUTED);
      primary=button("Testar com Alexa",true,R.drawable.ic_hearing,this::chooseCommand);
      button("Despertar por rede",false,R.drawable.ic_bolt,()->panel("energy"));
      button("Canal favorito",false,0,this::favorite);
      button("Diagnóstico local",false,R.drawable.ic_hearing,()->panel("local"));
      button("Resumo para suporte",false,0,this::shareSummary);
      button("Mais opções",false,R.drawable.ic_settings,this::settings);
      button("Voltar",false,0,()->panel("home"));
    }else if(next.equals("local")){
      title("Diagnóstico local");label("Verifique os componentes e o executor mesmo quando a Alexa não responder.",21,Aurora.MUTED);
      observation=Aurora.text(this,"",20,Aurora.MUTED);body.addView(observation);
      primary=button("Verificar componentes TCL",true,0,()->{
        Button scan=primary;scan.setEnabled(false);observation.setText("Verificando componentes…");
        new Thread(()->{JSONObject result=TvPreparation.components(this);runOnUiThread(()->{
          if(!isFinishing()&&!isDestroyed()&&primary==scan){observation.setText(result.optString("message"));scan.setEnabled(true);if(frame.findFocus()==null)scan.requestFocus();}
        });},"check-tcl-components").start();
      });
      button("Testar executor de volume",false,0,this::testLocalVolume);
      button("Resumo para suporte",false,0,this::shareSummary);
      button("Voltar",false,0,()->panel("settings"));
    }else if(next.equals("test")){
      title("Teste com Alexa");
      String channel=prefs().getString("favorite_channel","");
      String phrase=CommandChecks.phrase(command,channel);
      detail=Aurora.text(this,"Diga ao Echo: “Alexa, "+phrase+".” Use o nome da TV cadastrado no app Alexa.",22,Aurora.INK);body.addView(detail);
      observation=Aurora.text(this,"",20,Aurora.MUTED);body.addView(observation);
      primary=button("Começar a escutar",true,0,this::armCommand);
      markEffect=button("O efeito aconteceu",false,0,()->{effect="Confirmado por você";watching=false;render();});
      markNoEffect=button("O efeito não aconteceu",false,0,()->{effect="Não ocorreu, segundo você";watching=false;render();});
      Button back=button("Voltar",false,0,()->panel(testBack));
      markEffect.setNextFocusDownId(markNoEffect.getId());
      markNoEffect.setNextFocusDownId(back.getId());
    }else if(next.equals("energy")){
      title("Despertar por rede");
      label("Escolha 1 minuto, 30 minutos ou uma noite. O teste observa a tela e não liga nem desliga a TV sozinho.",21,Aurora.MUTED);
      energy=Aurora.text(this,"",20,Aurora.INK);body.addView(energy);
      primary=button("Iniciar medição",true,0,()->{
        if(!live()||!prefs().getBoolean("enabled",false)){toast("Ative a ponte antes de medir a espera.");return;}
        StandbyCheck.arm(this);render();});
      markWake=button("A Alexa ligou a TV",false,0,()->{StandbyCheck.confirm(this);render();});
      button("Limpar medição",false,0,()->{StandbyCheck.cancel(this);render();});
      button("Revisar ajustes de energia",false,0,()->startActivity(new Intent(this,SetupActivity.class).putExtra("open_energy",true)));
      button("Restaurar ajuste anterior",false,0,this::restorePower);
      button("Voltar",false,0,()->panel("settings"));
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
    new AlertDialog.Builder(this).setTitle("O que você quer testar?").setItems(CommandChecks.NAMES,(d,i)->{
      if(i==5&&prefs().getString("favorite_channel","").isEmpty()){favorite();return;}
      testBack=page;command=i;watching=false;armed=0;attemptId=0;effect="";executorStatus="";panel("test");
    }).setNegativeButton("Voltar",null).show();
  }
  void favorite(){
    EditText field=new EditText(this);field.setSingleLine(true);field.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);field.setHint("Ex.: 30.1");
    field.setText(prefs().getString("favorite_channel",""));
    AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Canal favorito").setMessage("Salve um canal da TV aberta para testar por voz. A disponibilidade depende da sintonia e da skill TCL Assistant.")
      .setView(field).setNegativeButton("Voltar",null).setNeutralButton("Limpar",(d,w)->prefs().edit().remove("favorite_channel").apply()).setPositiveButton("Salvar",null).create();
    dialog.show();dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{String channel=CommandChecks.channel(field.getText().toString());
      if(channel.isEmpty()){field.setError("Informe um número como 30 ou 30.1");return;}
      prefs().edit().putString("favorite_channel",channel).apply();dialog.dismiss();testBack=page;command=5;watching=false;armed=0;attemptId=0;effect="";executorStatus="";panel("test");});
  }
  void testLocalVolume(){
    state=readState();
    if(!live()||!state.optBoolean("executor")||state.optBoolean("draining")||!prefs().getBoolean("enabled",false)){
      toast("Executor local indisponível. Verifique os componentes ou reconecte a ponte.");return;
    }
    testBack="local";command=0;armed=0;attemptId=0;watching=false;effect="";executorStatus="";panel("test");
    detail.setText("Teste local: solicita ao SmartAlexa o volume atual. Pode aparecer um indicador; o nível não deve mudar.");
    primary.setText("Repetir teste local");primary.setOnClickListener(v->testLocalVolume());
    beginObservation();start("SELF_TEST");
  }
  void beginObservation(){
    armed=SystemClock.elapsedRealtime();watching=true;attemptId=0;effect="";executorStatus="";render();
  }
  void armCommand(){
    state=readState();
    if(!ready())toast("A ponte não está pronta. O teste vai registrar se algum comando chegar.");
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
    String got=attemptId!=0?"Recebido":armed==0?"A iniciar":watching?"Aguardando":"Não observado nesta tentativa";
    String response="ok".equals(executorStatus)?"Aceitou":"error".equals(executorStatus)?"Retornou erro":"timeout".equals(executorStatus)?"Sem resposta":"pending".equals(executorStatus)?"Aguardando":"Não observado";
    String action="missing".equals(executorStatus)?"Confira o nome da TV e se a skill oferece esse comando.":"error".equals(executorStatus)||"timeout".equals(executorStatus)?"Confira a entrada, o app ou o sintonizador usado. O vínculo não foi alterado.":"";
    String result="Comando recebido: "+got+"\nSmartAlexa: "+response+"\nEfeito na TV: "+(effect.isEmpty()?"Não confirmado":effect);
    observation.setText(result+(action.isEmpty()?"":"\n\n"+action));
    if(armed>0&&!watching){
      String report=CommandChecks.NAMES[command]+("local".equals(testBack)?" (teste local)":" (teste por voz)")+"\n"+result;
      if(!report.equals(prefs().getString("last_command_summary","")))prefs().edit().putString("last_command_summary",report).apply();
    }
    primary.setText("local".equals(testBack)?"Repetir teste local":watching?"Recomeçar a escuta":armed>0?"Testar novamente":"Começar a escutar");
    show(markEffect,armed>0&&!watching&&!"local".equals(testBack));show(markNoEffect,armed>0&&!watching&&!"local".equals(testBack));
  }
  void show(Button button,boolean enabled){if(button.getVisibility()==(enabled?View.VISIBLE:View.GONE))return;if(!enabled&&button.hasFocus()&&primary!=null)primary.requestFocus();button.setVisibility(enabled?View.VISIBLE:View.GONE);}
  void render(){
    state=readState();
    if(page.equals("home")){
      boolean l=linked(),r=ready(),running=prefs().getBoolean("enabled",false),connected=live()&&state.optBoolean("connected");
      boolean saving=live()&&state.optBoolean("draining");
      String error=live()?state.optString("configuration_error"):"";
      headline.setText(r?"Alexa pronta nesta TV":saving?"Salvando vínculo":!l?"Vincule sua TV à Alexa":!running?"Controle pausado":connected?"Preparando os controles":"Alexa sem conexão");
      detail.setText(r?"Use seu Echo para controlar a TV.":saving?"Aguarde a conclusão da renovação.":!error.isEmpty()?error:l?"Sua conta continua vinculada a esta TV.":"Configure esta TV pelo controle remoto.");
      primary.setText(r?"Testar com Alexa":saving?"Retomar após salvar":!l?"Configurar Alexa":!running?"Iniciar controle":"Reconectar");
      account.setText(l?"Conta vinculada":"Conta não vinculada");cloud.setText(connected?"Conexão ativa":"Conexão indisponível");Aurora.icon(cloud,connected?R.drawable.ic_link:R.drawable.ic_wifi_off);
    }else if(page.equals("test"))renderTest();
    else if(page.equals("energy")){
      boolean configured=Settings.System.getInt(getContentResolver(),"tcl_sys_network_standby_enabled",0)==1;
      String policy=state.optString("standby_policy","unknown");
      energy.setText("Espera por rede: "+(configured?"Ativada":"Não detectada")+"\n"+(policy.equals("legacy")?"Política de espera deste Android: anterior ao Android 13.":"Restrição Android de espera: "+(policy.equals("restricted")?"Ativa":policy.equals("open")?"Desativada":policy.equals("pending")?"Aguardando confirmação do Android":"Ainda não verificada"))+"\n"+StandbyCheck.summary(this));
      show(markWake,StandbyCheck.canConfirm(this));
    }
  }
  void restorePower(){
    if(energyWorking)return;
    if(!prefs().contains("network_standby_original_value")&&!prefs().contains("network_standby_original")&&!prefs().contains("standby_original")){toast("Nenhum ajuste anterior foi salvo pela ponte");return;}
    new AlertDialog.Builder(this).setTitle("Restaurar a energia da TV?").setMessage("A Alexa pode deixar de ligar a TV em espera. O vínculo continuará salvo. Se for necessário, confirme a autorização do Android.")
      .setNegativeButton("Voltar",null).setPositiveButton("Restaurar",(dialog,which)->{
        energyWorking=true;
        new Thread(()->{String message;
          try{TvPreparation.restorePower(this);message="Ajuste anterior gravado. Confira a política efetiva nesta tela.";}
          catch(Exception e){message="A restauração não foi confirmada. Confira a depuração por rede e tente novamente.";}
          final String result=message;runOnUiThread(()->{energyWorking=false;if(!isFinishing())toast(result);});
        },"restore-standby").start();
      }).show();
  }
  void shareSummary(){
    state=readState();
    String summary="Central Alexa "+packageVersion(getPackageName())+" • Android API "+Build.VERSION.SDK_INT+"\nTTVSCore: "+packageVersion("com.tcl.ttvs")+"\nSmartAlexa: "+packageVersion("com.tcl.smartalexa")+"\nVínculo detectado: "+linked()+"\nConexão TCL: "+(live()&&state.optBoolean("connected"))+"\nControles prontos: "+ready()+"\n"+StandbyCheck.summary(this);
    String report=summary+"\n\nÚltimo teste: "+prefs().getString("last_command_summary","Nenhum concluído.");
    new AlertDialog.Builder(this).setTitle("Resumo para suporte").setMessage(report).setNegativeButton("Voltar",null).setPositiveButton("Copiar resumo",(d,w)->{
      ((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Central Alexa",report));toast("Resumo copiado");
    }).show();
  }
  String packageVersion(String pkg){try{android.content.pm.PackageInfo i=getPackageManager().getPackageInfo(pkg,0);String version=i.versionName;return version!=null&&version.matches("[a-zA-Z0-9._-]{1,80}")?version+" ("+i.getLongVersionCode()+")":String.valueOf(i.getLongVersionCode());}catch(Exception e){return "ausente";}}
  void start(String action){prefs().edit().putBoolean("enabled",!"PAUSE".equals(action)).apply();startForegroundService(new Intent(this,BridgeService.class).setAction(action));}
  void settings(){
    boolean boot=prefs().getBoolean("autostart",true);
    new AlertDialog.Builder(this).setTitle("Mais opções").setItems(new String[]{"Início automático: "+(boot?"ativado":"desativado"),prefs().getBoolean("enabled",false)?"Pausar controle":"Iniciar controle","Revisar configuração da TV","Permissões de exibição","Atualizar nome e dados da TV","Adicionar outra TV à conta","Desvincular conta Alexa"},(d,which)->{
      switch(which){
        case 0:prefs().edit().putBoolean("autostart",!boot).apply();RecoveryJob.schedule(this);break;
        case 1:start(prefs().getBoolean("enabled",false)?"PAUSE":"START");break;
        case 2:setup();break;
        case 3:open(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));break;
        case 4:start("UPDATE_PROFILE");break;
        case 5:groupDialog();break;
        case 6:new AlertDialog.Builder(this).setTitle("Desvincular esta TV?").setMessage("Será necessário gerar outro código para conectar novamente.").setNegativeButton("Cancelar",null).setPositiveButton("Desvincular",(a,b)->start("LOGOUT")).show();break;
        default:break;
      }
    }).setNegativeButton("Fechar",null).show();
  }
  void groupDialog(){EditText input=new EditText(this);input.setHint("Código de seis dígitos");input.setInputType(InputType.TYPE_CLASS_NUMBER);new AlertDialog.Builder(this).setTitle("Adicionar outra TV").setView(input).setNegativeButton("Cancelar",null).setPositiveButton("Vincular",(d,w)->{
    String code=input.getText().toString().trim();if(!code.matches("[0-9]{6}")){toast("Informe seis dígitos");return;}getSharedPreferences("bridge",0).edit().putBoolean("enabled",true).apply();startForegroundService(new Intent(this,BridgeService.class).setAction("BIND_GROUP").putExtra("code",code));
  }).show();}
  void open(Intent i){try{startActivity(i);}catch(Exception e){toast("Configuração indisponível nesta TV");}}
  void toast(String text){Toast.makeText(this,text,Toast.LENGTH_LONG).show();}
  @Override public void onBackPressed(){if("home".equals(page))super.onBackPressed();else panel("energy".equals(page)||"local".equals(page)?"settings":"test".equals(page)?testBack:"home");}
  @Override protected void onResume(){super.onResume();if(frame!=null)handler.post(refresh);}
  @Override protected void onPause(){handler.removeCallbacks(refresh);super.onPause();}
}
