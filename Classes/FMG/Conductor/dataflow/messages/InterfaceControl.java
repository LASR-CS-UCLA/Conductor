package FMG.Conductor.dataflow.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.comm.IO;

public class InterfaceControl extends StreamElem implements Message {

   private static Recycler recycler = new Recycler(InterfaceControl.class);

   protected boolean turnOn;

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
      return next(Direction.down).handleNewAdjacent(Direction.up, this);
   }
}
