package FMG.Conductor.dataflow;

import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.messages.*;

class NullAdaptor implements Runnable {

   Flow flow;

   NullAdaptor(Flow flow) {
      this.flow = flow;
   }

   public void run() {
      while (true) {
         Message m = flow.receiveMessage();
         flow.sendMessage(m);

         if (m instanceof DataFlowClose) {
            return;
         }
      }
   }
}
