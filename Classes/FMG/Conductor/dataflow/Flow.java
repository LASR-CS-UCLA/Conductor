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
System.out.println("Starting up flow");
         Flow f = new Flow(connID, "up");
f.setPriority(NORM_PRIORITY);
         f.start();
         upFlowList.put(connID, f);
      }

      if (!downFlowList.containsKey(connID)) {
System.out.println("Starting down flow");
         Flow f = new Flow(connID, "down");
f.setPriority(NORM_PRIORITY);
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
      Message m = null;

System.out.println("Flow(" + name + "): starting up");

      try {
         while (! (m instanceof DataFlowClose)) {
            try {
               m = in.getMessage();
//System.out.print(".");
               out.putMessage(m);
               count++;
            } catch (InterruptedException e) { }
         }
      } catch (MessageFlowClosed e) {
         System.out.println("Flow(" + name + ") closed (passed " + 
                            count + " data messages)\n");
      }

      System.out.println("Flow(" + name + "): got close after " + 
                         count + " messages");

      out.close();
      in.close();
   }
}
