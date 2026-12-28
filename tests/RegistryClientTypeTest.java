package local.tclbridge;

public final class RegistryClientTypeTest {
  private static void expect(String client, boolean accepted) {
    if (RegistryClient.supportedClientType(client) != accepted) {
      throw new AssertionError("Unexpected client type result for " + client);
    }
  }

  public static void main(String[] args) {
    expect("SEM-LA-TC8000-S1", true);
    expect("TCL-LA-TC8000-S1", true);
    expect("SEM-LA-TC8000-S2", false);
    expect("SEM-LA-TC8000-S1-extra", false);
    expect("TCL-example", false);
    expect("", false);
    expect("TCL-" + String.join("", java.util.Collections.nCopies(125, "A")), false);
    System.out.println("RegistryClientType: 7 checks passed");
  }
}
