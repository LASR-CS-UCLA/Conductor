package FMG.Conductor.dataflow;

import java.util.*;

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

      if (m instanceof DataFlowClose) {  // if close, close input
         inputClosed = true;
         prevHandler.setNextGap(null);

      } else if (m instanceof SwitchPlan) {
         SwitchPlan sp = (SwitchPlan) m;
         String next;

         // TODO: Fix to handle re-planning
         Enumeration adaptors = ((SwitchPlan) m).getAdaptors();
         while (adaptors.hasMoreElements()) {
System.out.println("** Would now install adaptor " + adaptors.nextElement() + 
                   " in direction " + sp.direction());
// TODO: hook up adaptors and gaps in front of this gap
         }

         // TODO: Fix to handle changes in next-node
         if (nextHandler == null) {      // if we have nowhere to go, hook up
            if (! (mq.isEmpty())) {
               throw new RuntimeException("ERROR: This shouldn't happen.");
            }

            IO oppositeInput = flow.getOppositeInput();

// TODO: change to put onus on SwitchPlan (sp.verifyCorrectIO(oppositeInput))?
            // find or create an IO to connect through
            if ((oppositeInput != null) && 
                (oppositeInput.verifyNextInPlan((SwitchPlan) m))) {
               // existing IO (in opposite direction) is correct, use it
               flow.setOutput(flow.getOppositeInput());
               hookupNextHandler(oppositeInput);
            } else {
               // create and hook up a new IO
               ConductorIO newIO = new ConductorIO((SwitchPlan) m);
               flow.setOutput(newIO);
               hookupNextHandler(newIO);
               return;   // don't enqueue
            }
         }

      }

      mq.enqueue(m);

      if (nextHandler != null) {
         nextHandler.notifyForward();
      }
   }

   protected void hookupNextHandler(BiDirHandler handler) {
      setNextHandler(handler);
      handler.setPrevGap(this);
   }

   public synchronized void handleReverseMessage(DataFlowMessage m) {
      if (m instanceof DataFlowClose) {
         inputClosed = true;
         outputClosed = true;

         if (nextHandler == null) {
            throw new RuntimeException("ERROR: Should not happen.");
         }

         nextHandler.setPrevGap(null);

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
