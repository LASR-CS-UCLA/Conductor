package FMG.Conductor.planning.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.Recycler;

public class TriggerPlanning extends PlanningMessage {

   private static Recycler recycler = new Recycler(TriggerPlanning.class);

   private static int messageID = -1;
   
   public static void registerSelf() {
      messageID = BasicMessageInputStream.
                        registerMessagePrototype((Message) recycler.getOne());
   }
   
   public int getMessageID() {
      return messageID;
   }

   public Message readNewMessage(DataInputStream is) throws IOException {
      return TriggerPlanning.getNewMessage(is);
   }
   
   public static TriggerPlanning getNewMessage(ConnID connID) {
      TriggerPlanning m = (TriggerPlanning) recycler.getOne();
      m.initMessage(connID);
      return m;
   }

   public static TriggerPlanning getNewMessage(DataInputStream is) 
                                                       throws IOException {
      TriggerPlanning m = (TriggerPlanning) recycler.getOne();
      m.receiveSelf(is);
      return m;
   }

}
