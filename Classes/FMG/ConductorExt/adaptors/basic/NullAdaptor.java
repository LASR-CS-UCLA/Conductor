package FMG.Conductor.dataflow.adaptors;

import java.io.*;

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
            Debug.println(5, "Got message " + m);
            flow.sendMessage(m);

            if (m instanceof DataFlowClose) {
               Debug.println(3, "Got close message on read");
               Debug.println(1, ")", false);
               return;
            }
         }
// TODO: this is the wrong action when flow.sendMessage causes the exception
      } catch (EOFException e) {
         Debug.println(1, "}", false);
         flow.closeInput();
      }
   }
}
