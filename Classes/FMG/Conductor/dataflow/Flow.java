package FMG.Conductor.dataflow;

import java.util.Hashtable;
import java.io.*;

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

   Gap firstGap = new Gap(this);

   IO input;
   IO output;

   protected Direction direction;

   protected Flow(ConnID connID, Direction direction) {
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
         Flow up = new Flow(connID, Direction.up);
         upFlowList.put(connID, up);

         Flow down = new Flow(connID, Direction.down);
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

   public Gap firstGap() {
      return firstGap;
   }

   public void setInput(IO input) {
      Debug.println(2, "Setting input for " + 
                    (direction.isUp() ? "UP" : "DOWN") +
                    " flow to " + input );
      this.input = input;
   }

   public void setOutput(IO output) {
      Debug.println(2, "Setting output for " + 
                    (direction.isUp() ? "UP" : "DOWN") +
                    " flow to " + output );
      this.output = output;
   }

   public IO getOppositeInput() {
      return opposite.input;
   }
}
