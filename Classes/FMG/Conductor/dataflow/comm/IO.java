package FMG.Conductor.dataflow.comm;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.messages.*;

public abstract class IO extends BiDirHandler {

   InputJob inJob = new InputJob(this);
   OutputJob outJob = new OutputJob(this);

   public abstract void handleInputStream();
   public abstract void handleOutputStream();

   public abstract boolean verifyNextInPlan(SwitchPlan m);

   protected void startInputThread() {
      ThreadRecycler.startNewJob(inJob);
   }  
   
   protected void startOutputThread() {
      ThreadRecycler.startNewJob(outJob);
   }  

   // hook this IO to the input end of an IO
   protected void hookToFlow(Direction direction, ConnID connID) {
      Flow flow = (direction.isUp() ? Flow.findUpFlow(connID) :
                                      Flow.findDownFlow(connID));
      flow.setInput(this);
      flow.firstGap().setPrevHandler(this);
      setNextGap(flow.firstGap());
   }

}
