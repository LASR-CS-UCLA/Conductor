package FMG.Conductor.dataflow.comm;

import FMG.Conductor.util.*;

class OutputJob extends Job {

   IO target;

   OutputJob(IO target) {
      this.target = target;
   }

   public void run() {
      currentThread.setName("OutputJob(" + target + ")");
      target.handleOutputStream();
   }
}
