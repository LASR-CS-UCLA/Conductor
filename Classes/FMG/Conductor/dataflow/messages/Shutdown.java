package FMG.Conductor.dataflow.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.net.*;

/**
 * The Shutdown object is the last message that will flow in a particular
 * direction of data flow.  This message is sent in response to an EOF
 * message, and hence travels in the reverse direction form that object.  
 * Notice that, like EOF, this message affects only half of the data stream,
 * one direction of data flow.
 * <p>
 * This object is fully recyclable to prevent rapid re-creation of objects.
 *
 * @author Mark Yarvis
 * @version $Revision: 1.3 $
 * @see FMG.Conductor.dataflow.messages.EOF
 */

public class Shutdown extends StreamElem implements Message {

   private static Recycler recycler = new Recycler(Shutdown.class);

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
      return Shutdown.getNewMessage(is);
   }

   public static Shutdown getNewMessage(Direction dir) {
      Shutdown m = (Shutdown) recycler.getOne();
      m.dir = dir;
      return m;
   }

   public static Shutdown getNewMessage(DataInputStream is) 
                                                      throws IOException {
      Shutdown m = (Shutdown) recycler.getOne();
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
      throw new RuntimeException("Should not happen");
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
      return next(dir).handleNewAdjacent(dir.opposite(), this);
   }

   public int handleNewAdjacent(Direction dir, StreamElem se) {
      throw new RuntimeException("This shouldn't happen");
   }

   public boolean handleEntry(StreamAccessor sa) {
      return sa.handleEventEntry(this);
   }

   public boolean handleExit(StreamAccessor sa) {
      return sa.handleEventExit(this);
   }

   public String toString() {
      StringBuffer sb = new StringBuffer();
      sb.append("Shutdown(");
      sb.append(dir.toString());
      sb.append(")");
      return sb.toString();
   }
}
