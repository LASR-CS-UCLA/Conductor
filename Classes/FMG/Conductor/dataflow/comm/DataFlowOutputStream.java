package FMG.Conductor.dataflow.comm;

import java.util.Hashtable;
import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.messages.*;

public class DataFlowOutputStream extends BasicMessageOutputStream {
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
