package FMG.ConductorExt.sosp.adaptors;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;

/*
 * NOTE: this adaptor probably still violates the rules of segmentation.
 *       we need more consistent use of BlockModPointer
 */

public class SOSPPower1 extends SOSPAdaptor {

   static int instances = 0;
   static char echochars[] = { '.', ',', ';', ':', '|'};

   char e;
   int buflen = 1000000;
   byte[] inbuf = new byte[buflen];
   byte[] outbuf = new byte[buflen];
   IAC iac;
   int responseTimeEstimate;

   public SOSPPower1(AdaptorWindow window, String parameter) {
      super(window, parameter);
      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.INFO,
                       "New SOSPPower1 instantiated");
         if (Debug.getLevel(Debug.ADAPTOR) > Debug.DETAIL) {
            e = echochars[(instances++) % echochars.length];
         }
      }

      iac = getStreamIAC();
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

   protected Integer getSleepTime() {
      Integer adjustment = (Integer) iac.lookup("Adjustment");
      iac.remove("Adjustment");
      if (adjustment != null) {
         if (Debug.on) {
            Debug.println(Debug.ADAPTOR, Debug.MOREINFO, 
                          "Got adjustment value of " + adjustment);
         }
         responseTimeEstimate += (adjustment.intValue() * 0.5);
      }

      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.MOREINFO, 
                       "Using new response time estimate of " + 
                       responseTimeEstimate);
      }
      return new Integer(responseTimeEstimate);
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
               pointer.interfaceOn();
               pointer.movePastByte((byte) '\n');
               window.contract(pointer);           /* push it out */

               getNextLine(pointer);               /* get # of samples */
               int numSamples = readInt(pointer);
               pointer.movePastByte((byte) '\n');
               window.contract(pointer);           /* push it out */

// Useful for debuggin over ethernet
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
                  window.contract(pointer);         /* push them out */

                  if (i == numSamples -1) {
                     pointer.blockModStart();
                  }
                  skipBlock(pointer, size);
               }

               /* figure out sleep time and send it */
               Integer sleepTime = getSleepTime();
               long wakeTime = futureTime(sleepTime.intValue());

               byte[] timeBuf = sleepTime.toString().getBytes();
               pointer.insertBytes(timeBuf, 0, timeBuf.length);
               timeBuf[0]=(byte)'\n';
               pointer.insertBytes(timeBuf, 0, 1);
               pointer.blockModEnd();
               window.contract(pointer);

               pointer.interfaceOff();
               window.contract(pointer);

               /* sleep until wake time */
               waitForTime(wakeTime);

               pointer.interfaceOn();
               window.contract(pointer);

               iac.store("Wakeup", new Object());

               // wait for reader to finish reading
               iac.waitFor("Sleep");
               iac.remove("Sleep");
               pointer.interfaceOff();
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
