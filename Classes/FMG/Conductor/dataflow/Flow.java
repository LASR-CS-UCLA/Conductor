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

   Gap gap = new Gap();

   protected Flow(ConnID connID, String name) {
      this.connID.copy(connID);
      this.name = name;

//      ThreadRecycler.startNewJob(adaptor);
   }

   public static synchronized void createIfNeeded(ConnID connID) {
      boolean upExists = upFlowList.containsKey(connID);
      boolean downExists = downFlowList.containsKey(connID);

      if (upExists ^ downExists) {
         throw new RuntimeException("Flows must be created in pairs");
      }

      if (!upExists) {
         Flow up = new Flow(connID, "up");
         upFlowList.put(connID, up);

         Flow down = new Flow(connID, "down");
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

   public void setInput(MessageInputStream is) {
      Conductor.debug(2, "Starting input for flow: " + name);
      DataFlowReader.createAndStart(is, this);
   }

   public void setOutput(MessageOutputStream os) {
      Conductor.debug(2, "Starting output for flow: " + name);
      DataFlowWriter.createAndStart(os, this);
   }

   public DataFlowMessage getMessage() throws MessageFlowClosed, 
                                              InterruptedException {
      return (DataFlowMessage) gap.getMessage();
   }

   public void handleReverseMessage(DataFlowMessage m) {
      if (m instanceof DataFlowClose) {
         outputClosed = true;
      }

// TODO: finish this code!

   }

   public void handleMessage(DataFlowMessage m) throws MessageFlowClosed {
//Conductor.debug(4, "Handling message: " + m);
      if (m.reverse) {
         opposite.handleReverseMessage(m);
      } else {
         if (m instanceof DataFlowClose) {
            inputClosed = true;
         }
         gap.putMessage(m);
      }
   }
}
