package FMG.Conductor.dataflow.messages;

import java.io.*;
import java.util.*;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;
import FMG.Conductor.planning.messages.PlanDistro;
import FMG.Conductor.planning.Path;

public class SwitchPlan extends StreamElem implements Message {

   private static Recycler recycler = new Recycler(SwitchPlan.class);

   public ConnID connID = new ConnID();
   public int version;
   public boolean secondLeg;

   protected PlanDistro plan;
   protected String[] adaptors;
   protected int installed;

   public static SwitchPlan getNewMessage(ConnID connID, int version) {  
      SwitchPlan m = (SwitchPlan) recycler.getOne();
      m.setConnID(connID);
      m.version = version;
      m.secondLeg = false;
      m.plan = null;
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
      plan = null;
      adaptors = null;
   }

   public void sendSelf(DataOutputStream os) throws IOException {
      connID.writeSelf(os);
      os.writeInt(version);
      os.writeBoolean(secondLeg);
   }

   private PlanDistro getPlan() {
      if (plan == null) {
         plan = Path.findPath(connID).getPlan(version);
         adaptors = null;
      }
      return plan;
   }

   // temporary solution to adaptor instantiation
   private String getNextAdaptor() {
      if (adaptors == null) {
         adaptors = getPlan().getLocalAdaptors(direction());
         installed = 0;
      }

      /*
       * HACK: currently this works because the array is guaranteed to be big
       * enough and has a null element at the end
       */
      return adaptors[installed];
   }

   public Direction direction() {
      return (secondLeg ? Direction.up : Direction.down);
   }

   // temporary solution to adaptor instantiation
   public void checkOffNextAdaptor() {
      installed++;
   }

   // called on last call to recycle()
   public void recycling() {
      super.recycling();
      if (plan != null) {
         plan.recycle();
      }
   }

   public void installAdaptors(Lock origLock) {
      installAdaptors(origLock, null);
   }

   private boolean sameAdaptors(String a1, String a2) {
      if (a1 == null) {
         return (a2 == null);
      } else {
         return a1.equals(a2);
      }
   }

   public void installAdaptors(Lock origLock, String upTo) {
      String adaptor = getNextAdaptor();

      if (Debug.level > Debug.DATAFLOW_OPEN_CLOSE) {
         Debug.println("In installAdaptors, next adaptor is " + adaptor);
      }

      if (! sameAdaptors(adaptor, upTo)) {
         Lock l1 = new Lock(origLock);
         Lock l2;

         checkOffNextAdaptor();

         while (! sameAdaptors(getNextAdaptor(), upTo)) {
            l2 = new Lock();
            new AdaptorWindow(adaptor, connID.duplicate(), l1, l2, this);

            l1 = new Lock(l2);
            adaptor = getNextAdaptor();

            if (Debug.level > Debug.DATAFLOW_OPEN_CLOSE) {
               Debug.println("In installAdaptors, next adaptor is " + adaptor);
            }

            checkOffNextAdaptor();
         }

         origLock.split();
         l2 = new Lock(origLock);
         new AdaptorWindow(adaptor, connID.duplicate(), l1, l2, this);
      }
   }

   public NodeID getNextNode() {
      return getPlan().getNextNode(direction());
   }

   public Direction flowDir() {
      return Direction.neutral;
   }

   public boolean isBoundary() {
      return false;
   }

   public boolean nextLeg() {
      if (secondLeg) {
         return false;
      } else {
         secondLeg = true;
         adaptors = null;
         return true;
      }
   }
}
