package local.tclbridge;

public final class CommandChecksTest {
  public static void main(String[] args){
    assert CommandChecks.channel("30.1").equals("30.1");
    assert CommandChecks.channel(" 2070 ").equals("2070");
    for(String input:new String[]{"+1","30..1","30,1","30.1.2","-3","1e2","30.1\n31","30;31"})assert CommandChecks.channel(input).isEmpty():input;
    assert CommandChecks.phrase(5,"30.1").contains("30.1");
    assert CommandChecks.matches(5,4)&&!CommandChecks.matches(5,5);
    assert CommandChecks.matches(2,5)&&!CommandChecks.matches(2,8);
    assert CommandChecks.matches(4,9)&&CommandChecks.matches(4,16)&&!CommandChecks.matches(4,17);
    System.out.println("Famílias de comandos e persistência textual do subcanal: OK");
  }
}
