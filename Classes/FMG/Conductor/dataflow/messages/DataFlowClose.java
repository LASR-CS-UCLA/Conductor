package FMG.Conductor.dataflow.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.Recycler;

public class DataFlowClose extends DataFlowMessage {

   private static Recycler recycler = new Recycler(DataFlowClose.class);

   public static DataFlowClose getNewMessage(boolean reverse) {
      DataFlowClose m = (DataFlowClose) recycler.getOne();
      m.setIsReverse(reverse);
      return m;
   }

   public static DataFlowClose getNewMessage(DataInputStream is) 
                                                      throws IOException {
      DataFlowClose m = (DataFlowClose) recycler.getOne();
      m.receiveSelf(is);
      return m;
   }

   public void setIsReverse(boolean reverse) {
      this.reverse = reverse;
   }

   public void receiveSelf(DataInputStream is) throws IOException {
      reverse = is.readBoolean();
   }

   public void sendSelf(DataOutputStream os) throws IOException {
      os.writeBoolean(reverse);
   }
}
