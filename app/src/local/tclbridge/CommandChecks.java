package local.tclbridge;

/** Names and samples for commands already supported by the native forwarding path. */
final class CommandChecks {
  static final String[] NAMES={"Volume","Mudo","Entrada HDMI","Abrir aplicativo","Reprodução","Canal favorito"};
  static final String[] PHRASES={"aumente o volume da TV", "silencie a TV", "mude para HDMI 1 na TV",
    "abra o YouTube na TV", "pause na TV", ""};
  private static final int[] NAME_RES={R.string.command_volume,R.string.ui_934ebdd65937,R.string.ui_f309a5099994,R.string.ui_fdc1289e5912,R.string.ui_8455b05f5d87,R.string.ui_03d25dc09208};
  private static final int[] PHRASE_RES={R.string.ui_5bb078e3733a,R.string.ui_54a198da403e,R.string.ui_3b30a50ee271,R.string.ui_e295e8cad53c,R.string.ui_05d7bf25bf10,R.string.ui_ea88e5f18315,R.string.ui_76296c318875};
  static String[] names(android.content.Context c){
    String[] names=new String[NAME_RES.length];for(int i=0;i<names.length;i++)names[i]=c.getString(NAME_RES[i]);return names;
  }
  static String phrase(android.content.Context c,int selection,String channel){
    return selection==5?c.getString(PHRASE_RES[5])+channel+c.getString(PHRASE_RES[6]):c.getString(PHRASE_RES[selection]);
  }
  private static final int[][] TYPES={{7},{11},{5},{8},{9,16},{4}};
  static boolean matches(int selection,int type){
    for(int allowed:TYPES[selection])if(allowed==type)return true;return false;
  }
  static String channel(String raw){
    String number=raw.trim();return number.matches("[0-9]{1,4}(\\.[0-9]{1,3})?")?number:"";
  }
  static String phrase(int selection,String channel){
    return selection==5?"mude para o canal "+channel+" na TV":PHRASES[selection];
  }
}
