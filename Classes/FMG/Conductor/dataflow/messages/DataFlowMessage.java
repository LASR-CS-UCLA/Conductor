package FMG.Conductor.dataflow.messages;

import java.io.*;

import FMG.Conductor.comm.*;

public abstract class DataFlowMessage extends Message {

   protected DataFlowMessage() {
      super();
   }

   protected DataFlowMessage(DataInputStream is) throws IOException {
      super(is);
   }
}
