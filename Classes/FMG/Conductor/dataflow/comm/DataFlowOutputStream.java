package FMG.Conductor.dataflow.comm;

import java.util.Hashtable;
import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.messages.*;

public class DataFlowOutputStream extends BasicMessageOutputStream {
   static final Class[] recognizedMessages = {
      SwitchPlan.class,
      DataFragment.class,
      EOF.class,
      ConnectionInit.class,
      SegmentAck.class
   };

   private static Hashtable table = makeIDTable(recognizedMessages);

   public DataFlowOutputStream(OutputStream os) {
      super(os, table);
   }
}
