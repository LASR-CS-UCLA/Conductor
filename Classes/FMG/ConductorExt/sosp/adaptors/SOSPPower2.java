package FMG.ConductorExt.sosp.adaptors;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;

/*
 * NOTE: this adaptor probably still violates the rules of segmentation.
 *       we need more consistent use of BlockModPointer
 */

public class SOSPPower2 extends SOSPAdaptor {

   static int instances = 0;
   static char echochars[] = { '.', ',', ';', ':', '|'};

   char e;
   int buflen = 1000000;
   byte[] inbuf = new byte[buflen];
   byte[] outbuf = new byte[buflen];
   IAC iac;

   public SOSPPower2(AdaptorWindow window, String parameter) {
      super(window, parameter);
      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.INFO,
                       "New SOSPPower2 instantiated");

         if (Debug.getLevel(Debug.ADAPTOR) > Debug.DETAIL) {
            e = echochars[(instances++) % echochars.length];
         }
      }

      iac = getStreamIAC();
   }

   public void skipBlock(BlockModPointer pointer, int len, 
                         boolean contractLast)
                         throws InterruptedException, AsyncEventException {
      while (len > 0) {
         if (window.countRemaining(pointer) == 0) {
            window.expand();
         }
         int toGo = min(len, window.countRemaining(pointer));
         pointer.advance(toGo);
         len -= toGo;
         if ((len != 0) || contractLast) {
            window.contract(pointer);
         }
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
               pointer.movePastByte((byte) '\n');
               window.contract(pointer);           /* push it out */

               getNextLine(pointer);               /* get # of samples */
               int numSamples = readInt(pointer);
               pointer.movePastByte((byte) '\n');
               window.contract(pointer);           /* push it out */

               for (int i=0; i<numSamples; i++) {
                  getNextLine(pointer);             /* get image dimensions */
                  int size = 3;
                  size *= readInt(pointer);
                  pointer.movePastByte((byte) ' ');
                  size *= readInt(pointer);
                  pointer.movePastByte((byte) '\n');
                  window.contract(pointer);         /* push them out */

                  skipBlock(pointer, size, (i < numSamples -1));
               }

               getNextLine(pointer);               /* get sleep time */
               int sleepTime = readInt(pointer);
               long sendTime = futureTime(sleepTime);
               iac.store("SendTime", new Long(sendTime));
               /* delete the line */
               pointer.blockModStart();
               pointer.deleteBytes(pointer.distanceTo((byte)'\n') + 1);
               pointer.blockModEnd();

               /* allow last bit of request to get to server */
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
