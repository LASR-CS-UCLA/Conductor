package FMG.Conductor.dataflow.comm;

import FMG.Conductor.util.*;

class OutputJob extends Job {

   IO target;

   OutputJob(IO target) {
      this.target = target;
   }

   public void run() {
      if (Debug.level > Debug.DEBUG_AID) {
         currentThread.setName("OutputJob(" + target + ")");
      }
      target.handleOutputStream();
   }
}
