package FMG.Conductor.dataflow;

import FMG.Conductor.dataflow.messages.*;
import FMG.Conductor.comm.*;

public abstract class BiDirHandler {
   protected Gap prevGap;
   protected Gap nextGap;

   protected boolean forwardReady = false;
   protected boolean reverseReady = false;

   Object sync = new Object();

   public void setNextGap(Gap gap) {
      synchronized (sync) {
         reverseReady = true;
         nextGap = gap;
         sync.notifyAll();
      }
   }

   public void setPrevGap(Gap gap) {
      synchronized (sync) {
         forwardReady = true;
         prevGap = gap;
         sync.notifyAll();
      }
   }

   public DataFlowMessage getNextMessage() {
      DataFlowMessage m;
      while (true) {
         synchronized (sync) {
            while (! forwardReady && ! reverseReady) {
               try {
                  sync.wait();
               } catch (InterruptedException e) {}
            }
         }

         if (reverseReady) {
            reverseReady = false;
            m = nextGap.getReverseMessage();
            if (m != null) {
               reverseReady = true;
               return m;
            }
         }

         if (forwardReady) {
            forwardReady = false;
            m = prevGap.getMessage();
            if (m != null) {
               forwardReady = true;
               return m;
            }
         }
      }
   }

   public void notifyForward() {
      synchronized (sync) {
         forwardReady = true;
         sync.notify();
      }
   }

   public void notifyReverse() {
      synchronized (sync) {
         reverseReady = true;
         sync.notify();
      }
   }

}
