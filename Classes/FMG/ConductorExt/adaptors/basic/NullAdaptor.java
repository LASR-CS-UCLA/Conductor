package FMG.Conductor.dataflow.adaptors;

import java.io.*;

import FMG.Conductor.Conductor;
import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.messages.*;
import FMG.Conductor.dataflow.*;

public class NullAdaptor extends Adaptor {

   public NullAdaptor(Flow flow) {
      super(flow);
   }

   public void handleFlow() {
      Conductor.debug(1, "(", false);
      try {
         while (true) {
            DataFlowMessage m = flow.receiveMessage();
Conductor.debug(5, "Got message " + m);
            flow.sendMessage(m);

            if (m instanceof DataFlowClose) {
               Conductor.debug(3, "Got close message on read");
               Conductor.debug(1, ")", false);
               return;
            }
         }
// TODO: this is the wrong action when flow.sendMessage causes the exception
      } catch (EOFException e) {
         Conductor.debug(1, "}", false);
         flow.closeInput();
      }
   }
}
