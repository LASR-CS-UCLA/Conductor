package FMG.Conductor.dataflow.comm;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.Conductor;
import FMG.Conductor.dataflow.messages.*;

public abstract class IO extends BiDirHandler {

   InputJob inJob = new InputJob(this);
   OutputJob outJob = new OutputJob(this);

   public abstract void handleInputStream();
   public abstract void handleOutputStream();

   public abstract boolean verifyNextInPlan(SwitchPlan m);

   protected void startInputThread() {
System.out.println("" + this + ": Input thread started");
      ThreadRecycler.startNewJob(inJob);
   }  
   
   protected void startOutputThread() {
System.out.println("" + this + ": Output thread started");
      ThreadRecycler.startNewJob(outJob);
   }  

   // hook this IO to the input end of an IO
   protected void hookToFlow(int direction, ConnID connID) {
      Flow flow = ((direction == Conductor.UP) ? Flow.findUpFlow(connID) :
                                                Flow.findDownFlow(connID));
      flow.setInput(this);
      flow.firstGap().setPrevHandler(this);
      setNextGap(flow.firstGap());
   }

}
