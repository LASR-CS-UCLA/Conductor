package FMG.Conductor.dataflow.comm;

import java.io.*;

import FMG.Conductor.Conductor;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.messages.*;
import FMG.Conductor.util.*;

public class DataFlowReader extends Job {
   MessageInputStream is;
   Flow flow;

   private DataFlowReader(MessageInputStream is, Flow flow) {
      this.is = is;
      this.flow = flow;
   }

   public static void createAndStart(MessageInputStream is, Flow flow) {
      ThreadRecycler.startNewJob(new DataFlowReader(is, flow),
                                 Thread.NORM_PRIORITY - 1);
   }

   public void run() {
      try {
         DataFlowMessage m;
         while (true) {
            m = (DataFlowMessage) is.readMessage();
//            Conductor.debug(4, "Read message: " + m);
            flow.handleMessage(m);
         }
      } catch (IOException e) {
         Conductor.debug(1, "Data flow reader died on exception: " + e);
      } catch (MessageFlowClosed e) {
         Conductor.debug(1, "Data flow reader died on exception: " + e);
      }
   }
}
