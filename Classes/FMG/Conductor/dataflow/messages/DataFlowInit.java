package FMG.Conductor.dataflow.messages;

import java.io.*;
import FMG.Conductor.comm.ConnID;

public class DataFlowInit extends  DataFlowMessage {

   public ConnID connID;

   public DataFlowInit(ConnID connID) {
      super();
      this.connID = connID;
   }

   public DataFlowInit(DataInputStream is) throws IOException {
      super(is);
      connID = new ConnID(is);
   }

   public void writeToStream(DataOutputStream os) throws IOException {
      super.writeToStream(os);
      connID.writeToStream(os);
   }
}
