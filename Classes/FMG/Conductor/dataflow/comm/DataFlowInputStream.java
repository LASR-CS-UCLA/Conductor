package FMG.Conductor.dataflow.comm;

import java.lang.reflect.*;
import java.io.*;
import java.security.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.messages.*;
import FMG.Conductor.util.*;

public class DataFlowInputStream extends BasicMessageInputStream {

   private static Method[] carray = makeCreatorsArray(
                               DataFlowOutputStream.recognizedMessages);

   public DataFlowInputStream(InputStream is) {
      super(is, carray);
   }

   public void decryptFlow(Cipher icipher) {
     this.is = new DataInputStream(
	       new CipherInputStream(
	       new BufferedInputStream(origIS, 10240), icipher));
     Debug.println(2, "---data flow input is turned to do decryption---");
   }
}
