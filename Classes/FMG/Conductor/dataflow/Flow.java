package FMG.Conductor.dataflow;

import java.util.Hashtable;

import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.comm.*;

public class Flow extends Thread {
   protected static Hashtable upFlowList = new Hashtable();
   protected static Hashtable downFlowList = new Hashtable();

   protected ConnID connID;
   protected MessageSync in = new MessageSync();
   protected MessageSync out = new MessageSync();

   public Flow(ConnID connID, boolean up) {
      this.connID = connID;
      if (up) {
         addUpFlow(this);
      } else {
         addDownFlow(this);
      }
   }

   public static synchronized void addUpFlow(Flow flow) {
      upFlowList.put(flow.connID, flow);
   }

   public static synchronized void addDownFlow(Flow flow) {
      downFlowList.put(flow.connID, flow);
   }

   public static synchronized Flow findUpFlow(ConnID connID) {
      return (Flow) upFlowList.get(connID);
   }

   public static synchronized Flow findDownFlow(ConnID connID) {
      return (Flow) downFlowList.get(connID);
   }

   public MessageSync getIn() {
      return in;
   }

   public MessageSync getOut() {
      return out;
   }

   public void run() {
      while (true) {
         try {
            out.putMessage(in.getMessage());
         } catch (MessageFlowClosed e) {
            throw new RuntimeException("Flow closed\n");
         } catch (InterruptedException e) {
            throw new RuntimeException("Flow doesn't handle interruptions\n");
         }
      }
   }
}
