package FMG.ConductorExt.sosp.adaptors;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;

/*
 * NOTE: this adaptor probably still violates the rules of segmentation.
 *       we need more consistent use of BlockModPointer
 */

public class SOSPPower3 extends SOSPAdaptor {

   static int instances = 0;
   static char echochars[] = { '.', ',', ';', ':', '|'};

   char e;
   int buflen = 1000000;
   byte[] inbuf = new byte[buflen];
   byte[] outbuf = new byte[buflen];
   IAC iac;

   public SOSPPower3(AdaptorWindow window, String parameter) {
      super(window, parameter);
      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.INFO, 
                       "New SOSPPower3 instantiated");

         if (Debug.getLevel(Debug.ADAPTOR) > Debug.DETAIL) {
            e = echochars[(instances++) % echochars.length];
         }
      }

      iac = getStreamIAC();
   }

   public void skipBlock(BlockModPointer pointer, int len, long sendTime)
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

   public void handleFlow() {

      if (Debug.on) {
         Debug.print(Debug.ADAPTOR, Debug.INFO, "(");
      }

      BlockModPointer pointer = new BlockModPointer();
      window.insertPointer(pointer);

      try {
         while (true) {
            try {
               getNextLine(pointer);               /* get query/result id */
               long sendTime = ((Long) iac.lookup("SendTime")).longValue();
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

// Useful for debugging on ethernet
//System.out.println("Pausing ... slow network");
//Thread.currentThread().sleep(10000);
//System.out.println("Continuing");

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

                  if (i == numSamples - 1) {
                     pointer.blockModStart();
                  }
                  skipBlock(pointer, size, sendTime);
               }

               // append the ammount our sleep time was off for this request
               long finishTime = Measure.getTime();
               Integer difference = new Integer((int) (finishTime - sendTime));
               byte[] diffBytes = difference.toString().getBytes();
               pointer.insertBytes(diffBytes, 0, diffBytes.length);
               diffBytes[0]=(byte)'\n';
               pointer.insertBytes(diffBytes, 0, 1);
               pointer.blockModEnd();

               // send everything once we're sure it's time
               waitForTime(sendTime);
               window.contract(pointer);
            } catch (AsyncEventException e) {
               if (window.inputClosed()) {
                  pointer.removeSelf();
                  window.contract();
                  if (Debug.on) {
                     Debug.print(Debug.ADAPTOR, Debug.INFO, ")");
                  }
                  window.closeOutput();
                  return;
               }

               if (window.outputClosed()) {
                  pointer.removeSelf();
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
