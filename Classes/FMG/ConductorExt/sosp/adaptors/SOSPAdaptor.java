package FMG.Conductor.dataflow.adaptors;

import java.util.Date;

import FMG.Conductor.dataflow.*;

public abstract class SOSPAdaptor extends Adaptor {

   public SOSPAdaptor(AdaptorWindow window) {
      super(window);
   }

   protected int min(int i, int j) {
      return (i>j? j : i);
   }

   protected int min(int i, int j, int k) {
      return (i<j ? (i<k ? i : k) : (j<k ? j : k));
   }

   protected void getNextLine(BlockModPointer pointer) 
                           throws InterruptedException, AsyncEventException {
      if (pointer.distanceTo((byte) '\n') == -1) {
         window.expand((byte) '\n');
      }
   }

   protected int readInt(BlockModPointer pointer) {
      byte b;
      int result = 0;
      boolean isNeg = false;

      int i = 0;
      b = pointer.getByte(i++);
      if (b == '-') {
         isNeg = true;
         b = pointer.getByte(i++);
      }

      while ((b != (byte) ' ') && (b != (byte) '\n')) {
         result = (result * 10) + b - (byte) '0';
         b = pointer.getByte(i++);
      }

      return (result * (isNeg ? -1 : 1));
   }

   protected Date futureDate(int msec) {
      Date time = new Date();
      time.setTime(time.getTime() + msec);
      return time;
   }

   protected boolean pastTime(Date time) {
      Date current = new Date();
      return current.after(time);
   }  

   protected void waitForTime(Date time) throws InterruptedException {
      Date current = new Date();
      if (current.after(time)) {
         return;
      }

      Thread.currentThread().sleep(time.getTime() - current.getTime(), 0);
   }

}
