package FMG.Conductor.dataflow.messages;

import java.io.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.util.Recycler;

public class SwitchPlan extends DataFlowMessage {

   private static Recycler recycler = new Recycler(SwitchPlan.class);

   public ConnID connID = new ConnID();
   public int version;
   public boolean secondLeg;
   
   public static SwitchPlan getNewMessage(ConnID connID, int version) {  
      SwitchPlan m = (SwitchPlan) recycler.getOne();
      m.setConnID(connID);
      m.version = version;
      m.secondLeg = false;
      return m;
   }
   
   public static SwitchPlan getNewMessage(DataInputStream is) 
                                                       throws IOException {
      SwitchPlan m = (SwitchPlan) recycler.getOne();
      m.receiveSelf(is);
      return m;
   }
 
   public void setConnID(ConnID connID) {
      this.connID.copy(connID);
   }

   public void receiveSelf(DataInputStream is) throws IOException {
      connID.readSelf(is);
      version = is.readInt();
      secondLeg = is.readBoolean();
   }

   public void sendSelf(DataOutputStream os) throws IOException {
      connID.writeSelf(os);
      os.writeInt(version);
      os.writeBoolean(secondLeg);
   }
}
