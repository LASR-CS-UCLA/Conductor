package FMG.Conductor.dataflow;

import FMG.Conductor.Conductor;
import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.messages.*;

class NullAdaptor extends Job {

   Flow flow;

   NullAdaptor(Flow flow) {
      this.flow = flow;
   }

   public void run() {
      Conductor.debug(1, "(", false);
      while (true) {
         Message m = flow.receiveMessage();
         flow.sendMessage(m);

         if (m instanceof DataFlowClose) {
            Conductor.debug(1, ")", false);
            return;
         }
      }
   }
}
