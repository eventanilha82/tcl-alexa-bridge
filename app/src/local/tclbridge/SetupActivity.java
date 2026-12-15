package local.tclbridge;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;
import org.json.JSONObject;

/** Remote-first setup. Sensitive state stays in the app's private storage. */
public class SetupActivity extends Activity {
  final Handler ui=new Handler(Looper.getMainLooper());final ExecutorService worker=Executors.newSingleThreadExecutor();
  LinearLayout body,steps;TextView progress,code,status;Button primary;CheckBox standby;
  int step,preparationEpoch,pageEpoch;boolean busy,destroyed,requestingCode;long requestStarted;volatile LocalAdb session;
  SmartAlexaInstaller installer;boolean resumed;
  final Runnable refresh=new Runnable(){public void run(){if(step==2)refreshLink();ui.postDelayed(this,1000);}};
  int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
  TextView text(String value,int size,int color){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);t.setPadding(0,dp(6),0,dp(8));return t;}
  LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
  Button button(String label,Runnable action){Button b=new Button(this);b.setText(label);Aurora.style(b,false);
    LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(8);body.addView(b,p);b.setOnClickListener(v->action.run());return b;}
  @Override public void onCreate(Bundle saved){super.onCreate(saved);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);getExternalFilesDir(null);step=saved==null?(!getSharedPreferences("bridge",0).getBoolean("setup_complete",false)&&getSharedPreferences("bridge",0).getInt("setup_permissions_version",0)==1&&TvPreparation.hasProfile(this)?2:0):saved.getInt("step",0);showStep(saved==null&&getIntent().getBooleanExtra("open_energy",false)?1:step);}
  void showStep(int next){step=next;pageEpoch++;
    LinearLayout root=new LinearLayout(this);root.setPadding(dp(40),dp(28),dp(40),dp(24));root.setBackgroundResource(R.drawable.aurora_background);
    steps=column();steps.setPadding(0,0,dp(30),0);root.addView(steps,new LinearLayout.LayoutParams(0,-1,.29f));
    TextView brand=Aurora.title(this,getString(R.string.ui_3048e4830c7f),24);brand.setTypeface(null,Typeface.BOLD);steps.addView(brand);steps.addView(text(getString(R.string.ui_efc9dca9d490),13,Color.LTGRAY));
    String[] labels={getString(R.string.ui_97efd8e7c592),getString(R.string.ui_bbaf6046490e),getString(R.string.ui_67f098d2b280),getString(R.string.ui_b7e4e3bf286d)};for(int i=0;i<labels.length;i++){TextView item=text(labels[i],16,i==step?Color.rgb(150,218,246):Color.rgb(130,142,158));item.setPadding(0,dp(15),0,dp(15));steps.addView(item);}
    ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);root.addView(scroll,new LinearLayout.LayoutParams(0,-1,.71f));body=column();body.setPadding(dp(24),0,dp(6),dp(8));scroll.addView(body);setContentView(root);
    if(step==0)welcome();if(step==1)prepare();if(step==2)link();if(step==3)done();
    if(primary!=null){Aurora.style(primary,true);if(!primary.requestFocus())body.requestFocus();}
  }
  void title(String value,String detail){TextView t=Aurora.title(this,value,31);t.setTypeface(null,Typeface.BOLD);body.addView(t);body.addView(text(detail,15,Color.rgb(185,198,214)));}
  void welcome(){title(getString(R.string.ui_289a1fbb72ac),getString(R.string.ui_24f4b7624ab0));
    progress=text(getString(R.string.ui_0afb98394ccc),15,Color.LTGRAY);body.addView(progress);
    primary=button(getString(R.string.ui_4d804d6451b3),()->showStep(1));primary.setEnabled(false);
    final int page=pageEpoch;worker.execute(()->{JSONObject components=TvPreparation.components(this);boolean nativeOk=components.optBoolean("ready");ui.post(()->{if(destroyed||step!=0||page!=pageEpoch)return;progress.setText(components.optString("message"));boolean prepared=getSharedPreferences("bridge",0).getInt("setup_permissions_version",0)==1&&TvPreparation.hasProfile(this);primary.setText(nativeOk?(prepared?getString(R.string.ui_c9e65f2aace2):getString(R.string.ui_e6f8020a473a)):getString(R.string.ui_95ae9f43f857));primary.setEnabled(true);if(!body.hasFocus())primary.requestFocus();primary.setOnClickListener(v->{if(nativeOk)showStep(prepared?2:1);else showStep(0);});if(components.optBoolean("can_install_smartalexa"))button(getString(R.string.ui_e6eda673b875),()->{if(installer!=null)installer.close();installer=new SmartAlexaInstaller(this);installer.begin();});});});
    button(getString(R.string.ui_9408efeb2b2a),()->finish());
  }
  void prepare(){title(getString(R.string.ui_7f988e07e99a),getString(R.string.ui_4955afd0e08a));
    body.addView(text(getString(R.string.ui_8912d91c70a1),15,Color.WHITE));
    button(getString(R.string.ui_3e27ce3f561f),()->openDeveloperSettings());
    button(getString(R.string.ui_165209b07502),()->new AlertDialog.Builder(this).setTitle(getString(R.string.ui_26ffce3bb5f8)).setMessage(getString(R.string.ui_16f5079cf869)).setPositiveButton(getString(R.string.ui_7294188fdf86),null).show());
    standby=new CheckBox(this);standby.setText(getString(R.string.ui_db2e9b6c86d5));standby.setTextColor(Color.WHITE);standby.setTextSize(16);standby.setChecked(PowerCompatibility.enabled(this));body.addView(standby);
    body.addView(text(getString(R.string.ui_c856966a06b0),15,Aurora.MUTED));
    progress=text("",15,Color.rgb(150,218,246));progress.setVisibility(View.GONE);body.addView(progress);
    primary=button(getString(R.string.ui_55baa0963203),()->runPreparation());button(getString(R.string.ui_6da1db5a662b),()->{if(busy)cancelPreparation();else showStep(0);});
  }
  void runPreparation(){if(busy)return;busy=true;progress.setVisibility(View.VISIBLE);primary.setEnabled(false);standby.setEnabled(false);final int attempt=++preparationEpoch;final boolean wake=standby.isChecked();final LocalAdb adb=new LocalAdb();session=adb;
    worker.execute(()->{try{TvPreparation.run(this,adb,wake,true,message->ui.post(()->{if(!destroyed&&step==1&&attempt==preparationEpoch)progress.setText(UiMessages.translate(this,message));}));ui.post(()->{if(!destroyed&&attempt==preparationEpoch){busy=false;showStep(2);}});}
      catch(Exception e){ui.post(()->{if(!destroyed&&step==1&&attempt==preparationEpoch){busy=false;primary.setEnabled(true);standby.setEnabled(true);progress.setText(e instanceof java.net.ConnectException?getString(R.string.ui_4a8e696f8518):e instanceof java.net.SocketTimeoutException?getString(R.string.ui_c5522b345140):e.getMessage()==null?getString(R.string.ui_2e98fd423122):UiMessages.translate(this,e.getMessage()));}});}
      finally{adb.close();if(session==adb)session=null;}
    });
  }
  void cancelPreparation(){preparationEpoch++;LocalAdb active=session;if(active!=null)active.close();busy=false;primary.setEnabled(true);standby.setEnabled(true);progress.setText(getString(R.string.ui_0c8c2211cf19));}
  void link(){title(getString(R.string.ui_f96b69a18b3c),getString(R.string.ui_083df405fec0));
    code=text("",48,Aurora.INK);code.setLetterSpacing(.12f);code.setTypeface(null,Typeface.BOLD);body.addView(code);status=text("",15,Color.LTGRAY);body.addView(status);
    primary=button(getString(R.string.ui_9d778555faac),()->generateCode());button(getString(R.string.ui_b237ea7bb003),()->showStep(1));
    if(!state().optBoolean("linked"))try{JSONObject prior=new JSONObject(new String(java.nio.file.Files.readAllBytes(new File(getFilesDir(),"link-code.json").toPath()),StandardCharsets.UTF_8));if(prior.optLong("expires_at")>System.currentTimeMillis()/1000)startControl("RESUME_LINK");}catch(Exception ignored){}
    refreshLink();
  }
  JSONObject state(){try{return new JSONObject(new String(java.nio.file.Files.readAllBytes(new File(getFilesDir(),"state.json").toPath()),StandardCharsets.UTF_8));}catch(Exception e){return new JSONObject();}}
  void generateCode(){if(requestingCode)return;requestingCode=true;requestStarted=SystemClock.elapsedRealtime();code.setText("");primary.setEnabled(false);status.setText(getString(R.string.ui_d7bd0c64e47e));startControl("LINK");}
  void startControl(String action){getSharedPreferences("bridge",0).edit().putBoolean("enabled",true).apply();startForegroundService(new Intent(this,BridgeService.class).setAction(action));}
  void refreshLink(){if(step!=2)return;JSONObject s=state();
    if(s.optBoolean("linked")){requestingCode=false;code.setText(getString(R.string.ui_a6ff180ad8c3));long age=System.currentTimeMillis()-s.optLong("updated_at");boolean ready=age>=0&&age<5000&&s.optBoolean("service_running")&&s.optBoolean("enabled")&&s.optBoolean("connected")&&s.optBoolean("executor")&&s.optBoolean("persisted");status.setText(ready?getString(R.string.ui_2123085f35c5):getString(R.string.ui_210ffb913f4a));primary.setEnabled(true);primary.setText(ready?getString(R.string.ui_3e3da864b797):getString(R.string.ui_bf9b36ee63be));primary.setOnClickListener(v->{if(ready){getSharedPreferences("bridge",0).edit().putBoolean("setup_complete",true).commit();showStep(3);}else startControl("START");});return;}
    try{File f=new File(getFilesDir(),"link-code.json");if(f.exists()){
      JSONObject c=new JSONObject(new String(java.nio.file.Files.readAllBytes(f.toPath()),StandardCharsets.UTF_8));long seconds=c.getLong("expires_at")-System.currentTimeMillis()/1000;
      if(seconds>0){requestingCode=false;code.setText(c.getString("code"));status.setText(getString(R.string.ui_84506d8e2c6f)+seconds+getString(R.string.ui_732fa7dd9824));primary.setText(getString(R.string.ui_44878477dedb));if(primary.hasFocus()){View next=primary.focusSearch(View.FOCUS_DOWN);if(next!=null)next.requestFocus();}primary.setEnabled(false);return;}
      if(!requestingCode){code.setText(getString(R.string.ui_ffe7ddc96090));status.setText(getString(R.string.ui_34b4b72c06df));}
    }}catch(Exception ignored){}
    if(!requestingCode&&code.getText().length()>0&&!getString(R.string.ui_ffe7ddc96090).contentEquals(code.getText())){code.setText(getString(R.string.ui_ffe7ddc96090));status.setText(getString(R.string.ui_34b4b72c06df));}
    String error=UiMessages.translate(this,s.optString("setup_error"));if(!error.isEmpty()){status.setText(error);requestingCode=false;}
    if(requestingCode&&SystemClock.elapsedRealtime()-requestStarted>45000){requestingCode=false;status.setText(getString(R.string.ui_ae7617fb82f7));}
    primary.setText(requestingCode?getString(R.string.ui_e58136ce4571):getString(R.string.ui_9d778555faac));primary.setEnabled(!requestingCode);primary.setOnClickListener(v->generateCode());
  }
  void done(){title(getString(R.string.ui_a78fad58c9e7),getString(R.string.ui_bb6c341dbbf2));
    body.addView(text(getString(R.string.ui_445a044739d6)+(PowerCompatibility.enabled(this)?getString(R.string.ui_feefaeca42dc):""),18,Color.WHITE));
    body.addView(text(getString(R.string.ui_e3550ff4c1d8),14,Color.LTGRAY));
    body.addView(text(getString(R.string.ui_382e847c43e8),13,Color.LTGRAY));
    primary=button(getString(R.string.ui_c48fb7d2eeb7),()->{startActivity(new Intent(this,MainActivity.class));finish();});button(getString(R.string.ui_3e27ce3f561f),()->openDeveloperSettings());
  }
  void openDeveloperSettings(){try{startActivity(new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));}catch(Exception e){try{startActivity(new Intent(Settings.ACTION_SETTINGS));}catch(Exception ignored){Toast.makeText(this,getString(R.string.ui_136673f51d43),Toast.LENGTH_LONG).show();}}}
  @Override public void onBackPressed(){if(busy){new AlertDialog.Builder(this).setTitle(getString(R.string.ui_67831ef25d02)).setMessage(getString(R.string.ui_140b70cc9e36)).setNegativeButton(getString(R.string.ui_b8cb6f8bec0b),null).setPositiveButton(getString(R.string.ui_c111e0ab9ddb),(d,w)->cancelPreparation()).show();}else if(step>0&&step<3)showStep(step-1);else super.onBackPressed();}
  @Override protected void onSaveInstanceState(Bundle b){b.putInt("step",step);super.onSaveInstanceState(b);}
  @Override protected void onResume(){super.onResume();ui.post(refresh);if(resumed&&step==0)showStep(0);resumed=true;if(getSharedPreferences("bridge",0).getBoolean("pending_native_install",false)&&getPackageManager().canRequestPackageInstalls()){installer=new SmartAlexaInstaller(this);installer.begin();}}
  @Override protected void onPause(){ui.removeCallbacks(refresh);super.onPause();}
  @Override protected void onDestroy(){destroyed=true;LocalAdb active=session;if(active!=null)active.close();if(installer!=null)installer.close();worker.shutdownNow();ui.removeCallbacksAndMessages(null);super.onDestroy();}
}
