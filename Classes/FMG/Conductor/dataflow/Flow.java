package FMG.Conductor.dataflow;

import java.util.Hashtable;

import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.comm.*;
import FMG.Conductor.dataflow.messages.*;

public class Flow extends Thread {
   protected static Hashtable upFlowList = new Hashtable();
   protected static Hashtable downFlowList = new Hashtable();

   protected ConnID connID;
   protected MessageSync in = new MessageSync();
   protected MessageSync out = new MessageSync();

   private String name;

   protected Flow(ConnID connID, String name) {
      this.connID = connID;
      this.name = name;
   }

   public static synchronized void createIfNeeded(ConnID connID) {
      if (!upFlowList.containsKey(connID)) {
         Flow f = new Flow(connID, "up");
         f.start();
         upFlowList.put(connID, f);
      }

      if (!downFlowList.containsKey(connID)) {
         Flow f = new Flow(connID, "down");
         f.start();
         downFlowList.put(connID, f);
      }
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
      int count = 0;
      try {
         while (true) {
            try {
               Message m = in.getMessage();
//System.out.println("Flow(" + name + "): handling message " + m);
               out.putMessage(m);
               count++;
if (m instanceof DataFlowClose) {
   System.out.println("Flow(" + name + "): got close after " + 
                      count + " messages");
}
            } catch (InterruptedException e) { }
         }
      } catch (MessageFlowClosed e) {
         System.out.println("Flow(" + name + ") closed (passed " + 
                            count + " data messages)\n");
      }
   }
}
