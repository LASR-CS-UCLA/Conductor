package FMG.Conductor.dataflow.comm;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

public abstract class IO extends BiDirHandler {

   InputJob inJob = new InputJob(this);
   OutputJob outJob = new OutputJob(this);

   public abstract void handleInputStream();
   public abstract void handleOutputStream();

   protected void startInputThread() {
System.out.println("" + this + ": Input thread started");
      ThreadRecycler.startNewJob(inJob);
   }  
   
   protected void startOutputThread() {
System.out.println("" + this + ": Output thread started");
      ThreadRecycler.startNewJob(outJob);
   }  

}
