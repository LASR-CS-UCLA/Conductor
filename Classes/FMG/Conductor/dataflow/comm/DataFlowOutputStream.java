package FMG.Conductor.dataflow.comm;

import java.util.Hashtable;
import java.io.*;
import java.security.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.messages.*;
import FMG.Conductor.util.*;

public class DataFlowOutputStream extends BasicMessageOutputStream {
   static final Class[] recognizedMessages = {
      SwitchPlan.class,
      DataSegment.class,
      EOF.class,
      ConnectionInit.class
   };

   private static Hashtable table = makeIDTable(recognizedMessages);

   public DataFlowOutputStream(OutputStream os) {
      super(os, table);
   }

  public void encryptFlow(Cipher ocipher) {
      this.os = new DataOutputStream(
		new CipherOutputStream(
		new BufferedOutputStream(os, 10240), ocipher));
      Debug.println(2, "---data flow Output is turned to do encryption---");
  }
}
