package FMG.Conductor.dataflow.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.net.*;

public class EOF extends StreamElem implements Message {

   private static Recycler recycler = new Recycler(EOF.class);

   protected Direction dir;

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
      try {
         SocketControl.shutdown(os);
      } catch (IOException e) {
         throw new RuntimeException("Unexpected exception during shutdown: " +
                                    e);
      }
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
      int adjustment = 0;
      if (dir.isUp()) {
         for (StreamElem se = next(Direction.up); 
              !se.isBoundary(); 
              se = next(Direction.up)) {
            if (Debug.level > Debug.DATAFLOW_MESSAGE_HANDLING) {
               Debug.println("Reverse EOF, destroying " + se);
            }
            se.removeSelf();
            se.recycle();
            adjustment--;
         }
      }
      return next(dir).handleNewAdjacent(dir.opposite(), this) + adjustment;
   }

   public int handleNewAdjacent(Direction dir, StreamElem se) {
      int adjustment = 0;
      if (dir.equals(this.dir)) {
         StreamElem myAdj = se.next(dir.opposite());
         adjustment += proceed();
         adjustment += se.handleNewAdjacent(dir, myAdj.next(dir.opposite()));
      }
      return adjustment;
   }

   public boolean handleEntry(StreamAccessor sa) {
      return sa.handleEventEntry(this);
   }

   public boolean handleExit(StreamAccessor sa) {
      return sa.handleEventExit(this);
   }
}
