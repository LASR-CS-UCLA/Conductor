package FMG.Conductor.dataflow.adaptors;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;

/*
 * NOTE: this adaptor probably still violates the rules of segmentation.
 *       we need more consistent use of BlockModPointer
 */

public class SOSPPower3 extends SOSPAdaptor {

   static int instances = 0;
   static byte echochars[] = { '.', ',', ';', ':', '|'};

   byte e;
   int buflen = 1000000;
   byte[] inbuf = new byte[buflen];
   byte[] outbuf = new byte[buflen];
   IAC iac;

   public SOSPPower3(AdaptorWindow window) {
      super(window);
      if (Debug.level > Debug.ADAPTOR_OPEN_CLOSE) {
         Debug.println("New SOSPCompress instantiated");
      }
      if (Debug.level > Debug.ADAPTOR_DATA) {
         e = echochars[(instances++) % echochars.length];
      }

      iac = window.getStreamIAC();
   }

   public void skipBlock(BlockModPointer pointer, int len, Date sendTime)
                         throws InterruptedException, AsyncEventException {
      while (len > 0) {
         if (window.countRemaining(pointer) == 0) {
            window.expand();
         }
         int toGo = min(len, window.countRemaining(pointer));
         pointer.advance(toGo);
         if (pastTime(sendTime)) {
            window.contract(pointer);
         }
         len -= toGo;
      }
   }

   protected boolean pastTime(Date time) {
      Date current = new Date();
      return current.after(time);
   }

   protected void waitForTime(Date time) {
      Date current = new Date();
      if (current.after(time)) {
         return;
      }

      Thread.currentThread().sleep(time.getTime() - current.getTime(), 0);
   }

   public void handleFlow() {

      if (Debug.level > Debug.ADAPTOR_OPEN_CLOSE) {
         Debug.print("(");
      }

      BlockModPointer pointer = new BlockModPointer();
      window.insertPointer(pointer);

      try {
         while (true) {
            try {
               getNextLine(pointer);               /* get query/result id */
               Date sendTime = iac.lookup("SendTime");
               iac.remove("SendTime");
               pointer.movePastByte((byte) '\n');
               if (pastTime(sendTime)) {
                  window.contract(pointer);           /* push it out */
               }

               getNextLine(pointer);               /* get # of samples */
               int numSamples = readInt(pointer);
               pointer.movePastByte((byte) '\n');
               if (pastTime(sendTime)) {
                  window.contract(pointer);           /* push it out */
               }

               for (int i=0; i<numSamples; i++) {
                  getNextLine(pointer);             /* get image dimensions */
                  int size = 3;
                  size *= readInt(pointer);
                  pointer.movePastByte((byte) ' ');
                  size *= readInt(pointer);
                  pointer.movePastByte((byte) '\n');
                  if (pastTime(sendTime)) {
                     window.contract(pointer);         /* push them out */
                  }

                  skipBlock(pointer, size, sendTime);
               }

               // append the ammount our sleep time was off for this request
               Date finishTime = new Date();
               Integer difference = new Integer((int) (finishTime.getTime() - 
                                                       sendTime.getTime()));
               byte[] difbytes = difference.toString().getBytes();
               pointer.insertBytes(diffBytes, 0, diffBytes.length);
               pointer.advance(diffBytes.length);
               estimeate[0]=(byte)'\n';
               pointer.advance(1);

               // send everything once we're sure it's time
               waitForTime(sendTime);
               window.contract(pointer);
            } catch (AsyncEventException e) {
               if (window.inputClosed()) {
                  pointer.removeSelf();
                  window.contract();
                  if (Debug.level > Debug.ADAPTOR_OPEN_CLOSE) {
                     Debug.print(")");
                  }
                  window.closeOutput();
                  return;
               }

               if (window.outputClosed()) {
                  window.closeInput();
                  return;
               }
               if (window.switchPlanInWindow()) {
                  throw new RuntimeException("Not implemented");
               }
            }
         }
      } catch (InterruptedException ignore) {
         throw new RuntimeException("Case not handled");
      }
   }
}
