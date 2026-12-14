package local.tclbridge;

/** Names and samples for commands already supported by the native forwarding path. */
final class CommandChecks {
  static final String[] NAMES={"Volume","Mudo","Entrada HDMI","Abrir aplicativo","Reprodução","Canal favorito"};
  static final String[] PHRASES={"aumente o volume da TV", "silencie a TV", "mude para HDMI 1 na TV",
    "abra o YouTube na TV", "pause na TV", ""};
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
