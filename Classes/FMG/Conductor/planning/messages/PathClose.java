package FMG.Conductor.planning.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.Recycler;

public class PathClose extends PlanningMessage {

   private static Recycler recycler = new Recycler(PathClose.class);

   private static int messageID = -1;
   
   public static void registerSelf() {
      messageID = BasicMessageInputStream.
                        registerMessagePrototype((Message) recycler.getOne());
   }
   
   public int getMessageID() {
      return messageID;
   }

   public Message readNewMessage(DataInputStream is) throws IOException {
      return PathClose.getNewMessage(is);
   }
   
   public static PathClose getNewMessage(ConnID connID) {
      PathClose m = (PathClose) recycler.getOne();
      m.initMessage(connID);
      return m;
   }

   public static PathClose getNewMessage(DataInputStream is) 
                                                       throws IOException {
      PathClose m = (PathClose) recycler.getOne();
      m.receiveSelf(is);
      return m;
   }

}
