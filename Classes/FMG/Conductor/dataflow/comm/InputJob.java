package FMG.Conductor.dataflow.comm;

import FMG.Conductor.util.*;

class InputJob extends Job {

   IO target;

   InputJob(IO target) {
      this.target = target;
   }

   public void run() {
      currentThread.setName("InputJob(" + target + ")");
      target.handleInputStream();
   }
}
