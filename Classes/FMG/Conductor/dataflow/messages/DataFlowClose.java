package FMG.Conductor.dataflow.messages;

import java.io.*;

import FMG.Conductor.comm.*;

public class DataFlowClose extends DataFlowMessage {

   public DataFlowClose() {
      super();
   }

   public DataFlowClose(DataInputStream is) throws IOException {
      super(is);
   }
}
