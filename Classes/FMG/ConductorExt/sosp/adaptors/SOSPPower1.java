package FMG.Conductor.dataflow.adaptors;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;

/*
 * NOTE: this adaptor probably still violates the rules of segmentation.
 *       we need more consistent use of BlockModPointer
 */

public class SOSPPower1 extends SOSPAdaptor {

   static int instances = 0;
   static byte echochars[] = { '.', ',', ';', ':', '|'};

   byte e;
   int buflen = 1000000;
   byte[] inbuf = new byte[buflen];
   byte[] outbuf = new byte[buflen];
   IAC iac;

   public SOSPPower1(AdaptorWindow window) {
      super(window);
      if (Debug.level > Debug.ADAPTOR_OPEN_CLOSE) {
         Debug.println("New SOSPCompress instantiated");
      }
      if (Debug.level > Debug.ADAPTOR_DATA) {
         e = echochars[(instances++) % echochars.length];
      }

      iac = window.getStreamIAC();
   }

   public void skipBlock(BlockModPointer pointer, int len)
                         throws InterruptedException, AsyncEventException {
      while (len > 0) {
         if (window.countRemaining(pointer) == 0) {
            window.expand();
         }
         int toGo = min(len, window.countRemaining(pointer));
         pointer.advance(toGo);
         window.contract(pointer);
         len -= toGo;
      }
   }

   protected Integer getEstimate() {
      Integer estimate = iac.lookup("Estimate");
      iac.remove("Estimate");
      if (estimate == null) {
         return new Integer(0);
      } else {
         return estimate;
      }
   }

   protected void establishTimer(estimate) {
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
               pointer.interfaceOn();
               pointer.movePastByte((byte) '\n');
               window.contract(pointer);           /* push it out */

               Integer estimate = getEstimate();
               establishTimer(estimate);
               byte[] estimateBuf = estimate.toString().getBytes();
               pointer.insertBytes(estimateBuf, 0, estimateBuf.length);
               pointer.advance(estimateBuf.length);
               estimateBuf[0]=(byte)'\n';
               pointer.insertBytes(estimateBuf, 0, 1);
               pointer.advance(1);
               window.contract(pointer);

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

                  skipBlock(pointer, size);
               }
               pointer.interfaceOff();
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
