package FMG.Conductor.planning.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.Recycler;

public class PlanningDone extends PlanningMessage {

   private static Recycler recycler = new Recycler(PlanningDone.class);

   private static int messageID = -1;
   
   public static void registerSelf() {
      messageID = BasicMessageInputStream.
                        registerMessagePrototype((Message) recycler.getOne());
   }
   
   public int getMessageID() {
      return messageID;
   }

   public Message readNewMessage(DataInputStream is) throws IOException {
      return PlanningDone.getNewMessage(is);
   }
   
   public static PlanningDone getNewMessage(ConnID connID) {
      PlanningDone m = (PlanningDone) recycler.getOne();
      m.initMessage(connID);
      return m;
   }

   public static PlanningDone getNewMessage(DataInputStream is) 
                                                       throws IOException {
      PlanningDone m = (PlanningDone) recycler.getOne();
      m.receiveSelf(is);
      return m;
   }

}
