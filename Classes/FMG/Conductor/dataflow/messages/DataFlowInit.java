package FMG.Conductor.dataflow.messages;

import java.io.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.util.Recycler;

public class DataFlowInit extends DataFlowMessage {

   private static Recycler recycler = new Recycler(DataFlowInit.class);

   public ConnID connID = new ConnID();
   
   public static DataFlowInit getNewMessage(ConnID connID) {  
      DataFlowInit m = (DataFlowInit) recycler.getOne();
      m.setConnID(connID);
      return m;
   }
   
   public static DataFlowInit getNewMessage(DataInputStream is) 
                                                       throws IOException {
      DataFlowInit m = (DataFlowInit) recycler.getOne();
      m.receiveSelf(is);
      return m;
   }
 
   public void reclaimMessage() {
      recycler.reclaim(this);
   }

   public void setConnID(ConnID connID) {
      this.connID.copy(connID);
   }

   public void receiveSelf(DataInputStream is) throws IOException {
      connID.readSelf(is);
   }

   public void sendSelf(DataOutputStream os) throws IOException {
      connID.writeSelf(os);
   }
}
