package FMG.Conductor.dataflow.messages;

import java.io.*;
import java.util.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;
import FMG.Conductor.planning.messages.PlanDistro;
import FMG.Conductor.planning.Path;

public class SwitchPlan extends DataFlowMessage {

   private static Recycler recycler = new Recycler(SwitchPlan.class);

   public ConnID connID = new ConnID();
   public int version;
   public boolean secondLeg;

   protected PlanDistro plan;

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

   public PlanDistro getPlan() {
      if (plan == null) {
         plan = Path.findPath(connID).getPlan(version);
      }
      return plan;
   }

   public Direction direction() {
      return (secondLeg ? Direction.up : Direction.down);
   }

   // temporary solution to adaptor instantiation
   public Enumeration getAdaptors() {
      String[] adaptors = getPlan().getLocalAdaptors(direction());
      Vector v = new Vector();

      for (int i=0; adaptors[i]!=null; i++) {
         v.addElement(adaptors[i]);
      }

      return v.elements();
   }

   // called on last call to recycle()
   public void recycling() {
      super.recycling();
      if (plan != null) {
         plan.recycle();
      }
   }

}
