package FMG.ConductorExt.sosp.adaptors;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.Measure;

public abstract class SOSPAdaptor extends Adaptor {

   public SOSPAdaptor(AdaptorWindow window, String parameter) {
      super(window, parameter);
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

   protected long futureTime(int msec) {
      return Measure.getTime() + msec;
   }

   protected boolean pastTime(long time) {
      return (Measure.getTime() > time);
   }  

   protected void waitForTime(long time) throws InterruptedException {
      long current = Measure.getTime();
      if (current > time) {
         return;
      }

      Thread.currentThread().sleep(time - current);
   }

}
