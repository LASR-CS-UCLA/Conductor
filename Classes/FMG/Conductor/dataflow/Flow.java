package FMG.Conductor.dataflow;

import java.util.Hashtable;
import java.io.*;

import FMG.Conductor.Conductor;
import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;
import FMG.Conductor.dataflow.messages.*;
import FMG.Conductor.dataflow.comm.*;

public class Flow {

   protected static Hashtable upFlowList = new Hashtable();
   protected static Hashtable downFlowList = new Hashtable();

   public Flow opposite;
   protected ConnID connID = new ConnID();
   protected String name;

   protected boolean inputClosed = false;
   protected boolean outputClosed = false;

   Gap gap = new Gap(this);

   IO input;
   IO output;

   protected int direction;

   protected Flow(ConnID connID, int direction) {
      this.connID.copy(connID);
      this.direction = direction;
   }

   public static synchronized void createIfNeeded(ConnID connID) {
      boolean upExists = upFlowList.containsKey(connID);
      boolean downExists = downFlowList.containsKey(connID);

      if (upExists ^ downExists) {
         throw new RuntimeException("Flows must be created in pairs");
      }

      if (!upExists) {
         Flow up = new Flow(connID, Conductor.UP);
         upFlowList.put(connID, up);

         Flow down = new Flow(connID, Conductor.DOWN);
         downFlowList.put(connID, down);

         up.opposite = down;
         down.opposite = up;
      }
   }

   public static synchronized Flow findUpFlow(ConnID connID) {
      return (Flow) upFlowList.get(connID);
   }

   public static synchronized Flow findDownFlow(ConnID connID) {
      return (Flow) downFlowList.get(connID);
   }

   public void setInput(IO input) {
      Conductor.debug(2, "Setting input for " + 
                      (direction == Conductor.UP ? "UP" : "DOWN") +
                      " flow to " + input );
      this.input = input;
      gap.setPrevHandler(input);
      input.setNextGap(gap);
   }

   public void setOutput(IO output) {
      Conductor.debug(2, "Setting output for " + 
                      (direction == Conductor.UP ? "UP" : "DOWN") +
                      " flow to " + output );
      this.output = output;
      gap.setNextHandler(output);
      output.setPrevGap(gap);
   }

   public IO getOppositeInput() {
      return opposite.input;
   }
}
