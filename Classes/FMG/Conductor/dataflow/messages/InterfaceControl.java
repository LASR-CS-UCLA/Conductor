package FMG.Conductor.dataflow.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.comm.IO;

public class InterfaceControl extends StreamElem implements Message {

   private static Recycler recycler = new Recycler(InterfaceControl.class);

   protected boolean turnOn;

   private static int messageID = -1;

   public static void registerSelf() {
      messageID = BasicMessageInputStream.
                        registerMessagePrototype((Message) recycler.getOne());
   }
   
   public int getMessageID() {
      return messageID;
   }

   public Message readNewMessage(DataInputStream is) throws IOException {
      return InterfaceControl.getNewMessage(is);
   }

   public static InterfaceControl getNewMessage(boolean turnOn) {
      InterfaceControl m = (InterfaceControl) recycler.getOne();
      m.turnOn = turnOn;
      return m;
   }

   public static InterfaceControl getNewMessage(DataInputStream is) 
                                                      throws IOException {
      throw new RuntimeException("This shouldn't happen");
   }

   public void receiveSelf(DataInputStream is) throws IOException {
      throw new RuntimeException("This shouldn't happen");
   }

   public void sendSelf(DataOutputStream os) throws IOException {
      throw new RuntimeException("This shouldn't happen");
   }

   public void writeToRaw(OutputStream os) throws IOException {
      throw new RuntimeException("This shouldn't happen");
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

   public int proceed() {
      StreamElem prevNeighbor = null;
      int ret = 0;
    
      for (StreamElem neighbor = next(Direction.down);
           (neighbor!=null) && (neighbor != prevNeighbor);
           neighbor = next(Direction.down)) {
         ret += neighbor.handleNewAdjacent(Direction.up, this);
         prevNeighbor = neighbor;
      }    
      return ret; 
   }

   public boolean handleEntry(StreamAccessor sa) {
      if (sa instanceof IO) {
         if (Measure.on) {
            long now = Measure.getTime();
            if (turnOn == true) {
               Measure.println("InterfaceControl Turning interface on at: " + 
                               now + " ms");
            } else {
               Measure.println("InterfaceControl Turning interface off at: " + 
                               now + " ms");
            }
         }
         removeSelf();
         recycle();
      }
      return false;
   }
}
