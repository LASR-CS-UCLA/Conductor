package FMG.Conductor.dataflow.messages;

import java.io.*;
import java.util.*;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.comm.RawIO;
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

   private RawIO lastRawIO = null;

   private static int messageID = -1;

   public static void registerSelf() {
      messageID = BasicMessageInputStream.
                        registerMessagePrototype((Message) recycler.getOne());
   }
   
   public int getMessageID() {
      return messageID;
   }

   public Message readNewMessage(DataInputStream is) throws IOException {
      return SwitchPlan.getNewMessage(is);
   }

   public static SwitchPlan getNewMessage(ConnID connID, int version) {  
      SwitchPlan m = (SwitchPlan) recycler.getOne();
      m.setConnID(connID);
      m.version = version;
      m.secondLeg = false;
      m.plan = null;
      m.adaptors = null;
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

   public void writeToRaw(OutputStream os) throws IOException {
      throw new RuntimeException("This souldn't happen!!!");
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

   public void installAdaptors() {
      installAdaptors(null);
   }

   private boolean sameAdaptors(String a1, String a2) {
      if (a1 == null) {
         return (a2 == null);
      } else {
         return a1.equals(a2);
      }
   }

   public void installAdaptors(String upTo) {
      for (String adaptor = getNextAdaptor(); 
           ! sameAdaptors(adaptor, upTo);
           adaptor = getNextAdaptor()) {

         if (Debug.level > Debug.DATAFLOW_OPEN_CLOSE) {
            Debug.println("In installAdaptors, next adaptor is " + adaptor);
         }

         UpstreamBoundary oldUB = (UpstreamBoundary) next(Direction.up);

         /* create a new pair, and insert it */
         UpstreamBoundary newUB = new UpstreamBoundary();
         insert(newUB, Direction.up);

         /* create the new adaptor with appropriate bounds */
         new AdaptorWindow(adaptor, connID.duplicate(), oldUB, newUB.pair());

         checkOffNextAdaptor();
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

   public boolean isEvent() {
      return true;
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

   public int proceed() {
      // TODO: fix this kludge!!!
      if (lastRawIO != null) {
         lastRawIO.startInput();
         lastRawIO = null;
      }

      StreamElem target = next(Direction.down);
      if (target != null) {
         return target.handleNewAdjacent(Direction.up, this);
      }
      return 0;
   }

   public boolean handleEntry(StreamAccessor sa) {
      if (Debug.level > Debug.DATAFLOW_MESSAGE_INFO) {
         Debug.println(sa + ": got SwitchPlan");
      }

//      installAdaptors();
//      sa.setUpstreamBoundary((UpstreamBoundary) next(Direction.up));

      // TODO: I should be able to determine that i'm done without 
      //       checking the class of sa
//      if ((sa instanceof RawIO) && (! nextLeg())) {
//         removeSelf();
//         recycle();
//         return false;
//      }

      return sa.handleEventEntry(this);
   }

   public boolean handleExit(StreamAccessor sa) {
      if (Debug.level > Debug.DATAFLOW_MESSAGE_INFO) {
         Debug.println(sa + ": SwitchPlan exiting");
      }

      if (sa instanceof RawIO) {
         lastRawIO = (RawIO) sa;
      }
      return sa.handleEventExit(this);
   }
}
