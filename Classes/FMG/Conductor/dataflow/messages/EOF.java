package FMG.Conductor.dataflow.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;
import FMG.Conductor.dataflow.*;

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

   public Direction flowDir() {
      return dir;
   }

   public boolean isBoundary() {
      return false;
   }

   public void proceed() {
      if (dir.isUp()) {
         for (StreamElem se = next(Direction.up); 
              !se.isBoundary(); 
              se = next(Direction.up)) {
            if (Debug.level > Debug.DATAFLOW_MESSAGE_HANDLING) {
               Debug.println("Reverse EOF, destroying " + se);
            }
            se.removeSelf();
            se.recycle();
         }
      }
   }
}
