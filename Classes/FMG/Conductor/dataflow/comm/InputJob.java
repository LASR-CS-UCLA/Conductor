package FMG.Conductor.dataflow.comm;

import FMG.Conductor.util.*;

class InputJob extends Job {

   IO target;

   InputJob(IO target) {
      this.target = target;
   }

   public void run() {
      if (Debug.level > Debug.DEBUG_AID) {
         currentThread.setName("InputJob(" + target + ")");
      }
      target.handleInputStream();
   }
}
