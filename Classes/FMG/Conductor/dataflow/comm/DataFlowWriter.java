package FMG.Conductor.dataflow.comm;

import java.io.*;

import FMG.Conductor.Conductor;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

public class DataFlowWriter extends Job {
   MessageOutputStream os;
   Flow flow;

   private DataFlowWriter(MessageOutputStream os, Flow flow) {
      this.os = os;
      this.flow = flow;
   }

   public static void createAndStart(MessageOutputStream os, Flow flow) {
      ThreadRecycler.startNewJob(new DataFlowWriter(os, flow), 
                                 Thread.NORM_PRIORITY + 1);
   }

   public void run() {
      try {
         Message m;
         while (true) {
            try {
               m = flow.getMessage();
//               Conductor.debug(4, "Writing message: " + m);
               os.writeMessage(m);
               m.recycle();
            } catch (InterruptedException e) {}
         }
      } catch (IOException e) {
         Conductor.debug(1, "Data flow writer died on exception: " + e);
      } catch (MessageFlowClosed e) {
         Conductor.debug(1, "Data flow writer died on exception: " + e);
      }
   }
}
