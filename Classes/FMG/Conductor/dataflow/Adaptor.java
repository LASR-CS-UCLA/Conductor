package FMG.Conductor.dataflow.adaptors;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

public abstract class Adaptor extends Job {
   Flow flow;

   public Adaptor(Flow flow) {
      this.flow = flow;
   }

   public void run() {
      handleFlow();

      flow.adaptorCompleted(this);
   }

   abstract void handleFlow();

   public void interrupt() {
      getThread().interrupt();
   }

}
