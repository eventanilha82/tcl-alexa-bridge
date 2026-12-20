package local.tclbridge;

import java.io.IOException;

public final class PowerAttemptTest {
  public static void main(String[] args)throws Exception{
    assert PowerAttempt.unsupportedVendorOp("AUTO_START","Error: Unknown operation string: AUTO_START");
    assert PowerAttempt.unsupportedVendorOp("AUTO_START","Error: Unknown operation: AUTO_START");
    assert PowerAttempt.unsupportedVendorOp("ASSOC_START","Unknown op ASSOC_START");
    assert !PowerAttempt.unsupportedVendorOp("WRITE_SETTINGS","Unknown operation: WRITE_SETTINGS");
    assert !PowerAttempt.unsupportedVendorOp("AUTO_START","Permission denied: AUTO_START");
    assert !PowerAttempt.unsupportedVendorOp("AUTO_START","Unknown operation: ASSOC_START");
    assert PowerAttempt.unsupportedVendorOp("APP_AUTO_START","Unknown operation: APP_AUTO_START");
    assert PowerAttempt.unsupportedVendorOp("TURN_SCREEN_ON","Unknown operation string: TURN_SCREEN_ON");
    assert !PowerAttempt.unsupportedVendorOp("TURN_SCREEN_ON","Permission denied: TURN_SCREEN_ON");
    int[] attempts={0};
    PowerAttempt.run(()->attempts[0]++,()->{throw new AssertionError("rollback on success");});
    assert attempts[0]==1;
    int[] network={1};int before=network[0];IOException fault=new IOException("change failed");
    try{
      PowerAttempt.run(()->{network[0]=0;throw fault;},()->network[0]=before);
      throw new AssertionError("failure swallowed");
    }catch(IOException e){assert e==fault;assert network[0]==1;}
    IOException rollback=new IOException("ADB closed");
    try{
      PowerAttempt.run(()->{throw fault;},()->{throw rollback;});
      throw new AssertionError("rollback failure swallowed");
    }catch(IOException e){assert e.getCause()==fault;assert e.getSuppressed()[0]==rollback;}
    System.out.println("Optional AppOps and standby rollback: OK");
  }
}
