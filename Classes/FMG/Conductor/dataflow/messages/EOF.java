package FMG.Conductor.dataflow.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.net.*;

public class EOF extends StreamElem implements Message {

   private static Recycler recycler = new Recycler(EOF.class);

   protected Direction dir;

   private static int messageID = -1;

   public static void registerSelf() {
      messageID = BasicMessageInputStream.
                        registerMessagePrototype((Message) recycler.getOne());
   }

   public int getMessageID() {
      return messageID;
   }

   public Message readNewMessage(DataInputStream is) throws IOException {
      return EOF.getNewMessage(is);
   }

   public static EOF getNewMessage(Direction dir) {
      EOF m = (EOF) recycler.getOne();
      m.dir = dir;
      return m;
   }

   public static EOF getNewMessage(DataInputStream is) 
                                                      throws IOException {
      EOF m = (EOF) recycler.getOne();
      m.receiveSelf(is);
      return m;
   }

   public void receiveSelf(DataInputStream is) throws IOException {
      dir = Direction.readDir(is);
   }

   public void sendSelf(DataOutputStream os) throws IOException {
      dir.writeSelf(os);
   }

   public void writeToRaw(OutputStream os) throws IOException {
      /* the stream has already be closed, just return */
      return;
   }

   public Direction flowDir() {
      return dir;
   }

   public boolean isBoundary() {
      return false;
   }

   public boolean isEvent() {
      return true;
   }

   public int proceed() {
      if (dir.isUp()) {
         int adjustment = 0;
         for (StreamElem se = next(Direction.up); 
              !se.flowDir().isUp(); 
              se = next(Direction.up)) {
            if (Debug.level > Debug.DATAFLOW_MESSAGE_HANDLING) {
               Debug.println("Reverse EOF, destroying " + se);
            }
            se.removeSelf();
            se.recycle();
            if (!se.isEvent()) {
               adjustment--;
            }
         }
         return next(Direction.up).
                        handleNewAdjacent(Direction.down, this) + adjustment;
      } else {
         return next(Direction.down).handleNewAdjacent(Direction.up, this);
      }
   }

   public int handleNewAdjacent(Direction dir, StreamElem se) {
      if (dir.equals(this.dir)) {
         return proceed();
      } else {
         return 0;
      }
   }

   public boolean handleEntry(StreamAccessor sa) {
System.out.println(this + " entering " + sa);
      return sa.handleEventEntry(this);
   }

   public boolean handleExit(StreamAccessor sa) {
System.out.println(this + " leaving " + sa);
      return sa.handleEventExit(this);
   }

   public String toString() {
      StringBuffer sb = new StringBuffer();
      sb.append("EOF(");
      sb.append(dir.toString());
      sb.append(")");
      return sb.toString();
   }
}
