package FMG.Conductor.dataflow.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.Recycler;

public class DataFlowClose extends DataFlowMessage {

   private static Recycler recycler = new Recycler(DataFlowClose.class);

   public static DataFlowClose getNewMessage() {
      return (DataFlowClose) recycler.getOne();
   }

   public static DataFlowClose getNewMessage(DataInputStream is) 
                                                      throws IOException {
      DataFlowClose m = (DataFlowClose) recycler.getOne();
      m.receiveSelf(is);
      return m;
   }

   public void reclaimMessage() {
      recycler.reclaim(this);
   }

   public void receiveSelf(DataInputStream is) throws IOException {
   }

   public void sendSelf(DataOutputStream os) throws IOException {
   }
}
