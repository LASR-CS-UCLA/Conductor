package FMG.Conductor.dataflow.messages;

import java.util.Hashtable;
import java.io.*;

import FMG.Conductor.comm.*;

public class DataFlowOutputStream extends MessageOutputStream {
   static final Class[] recognizedMessages = {
      DataFlowInit.class,
      RawData.class,
      DataFlowClose.class
   };

   private static Hashtable table = makeIDTable(recognizedMessages);

   public DataFlowOutputStream(OutputStream os) {
      super(os, table);
   }
}
