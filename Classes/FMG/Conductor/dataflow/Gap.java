package FMG.Conductor.dataflow;

import java.util.Vector;

import FMG.Conductor.dataflow.messages.*;
import FMG.Conductor.dataflow.comm.*;
import FMG.Conductor.comm.*;

public class Gap {

   protected MessageQueue mq = new MessageQueue();
   protected MessageQueue rmq = new MessageQueue();

   protected boolean inputClosed = false;
   protected boolean outputClosed = false;

   protected BiDirHandler nextHandler;
   protected BiDirHandler prevHandler;

   protected Flow flow;

   public Gap(Flow flow) {
      this.flow = flow;
   }

   public void setNextHandler(BiDirHandler handler) {
      nextHandler = handler;
   }

   public void setPrevHandler(BiDirHandler handler) {
      prevHandler = handler;
   }

   public synchronized void handleMessage(DataFlowMessage m) 
                                                 throws MessageFlowClosed {
      if (inputClosed) {
         throw new MessageFlowClosed();
      }

      if (m instanceof DataFlowClose) {
         inputClosed = true;
      } else if ((m instanceof SwitchPlan) && (nextHandler == null)) {
         if (!mq.isEmpty()) {
            throw new RuntimeException("Case not handled");
         }

         // hook up as necessary
         if (((SwitchPlan) m).secondLeg) {
            // on the way back, hook up as in the opposite direction
            flow.setOutput(flow.getOppositeInput());
         } else {
            // there is no output, so create one
            flow.setOutput(new ConductorIO((SwitchPlan) m));
            m = null;   // don't enqueue
         }
      }

      if (m != null) {
         mq.enqueue(m);

         if (nextHandler != null) {
            nextHandler.notifyForward();
         }
      }
   }

   public synchronized void handleReverseMessage(DataFlowMessage m) {
      if (m instanceof DataFlowClose) {
         inputClosed = true;
         outputClosed = true;

         // throw away any messages in this gap
         while (! mq.isEmpty()) {
            mq.dequeue().recycle();
         }

         rmq.enqueue(m);

         if (prevHandler != null) {
            prevHandler.notifyReverse();
         }
      } else {
         System.err.println("Gap received unexpected reverse message: " + m);
      }
   }

   public synchronized DataFlowMessage getMessage() {
      DataFlowMessage m = (DataFlowMessage) mq.dequeue();
      if (m instanceof DataFlowClose) {
         outputClosed = true;
      }
      return m;
   }

   public synchronized DataFlowMessage getReverseMessage() {
      return (DataFlowMessage) rmq.dequeue();
   }

}
