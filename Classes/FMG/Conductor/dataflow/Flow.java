package FMG.Conductor.dataflow;

import java.util.Hashtable;
import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;

public class Flow {

   protected static Hashtable upFlowList = new Hashtable();
   protected static Hashtable downFlowList = new Hashtable();

   MessageInputStream is = null;
   MessageOutputStream os = null;

   Object inputLock = new Object();
   Object outputLock = new Object();

   ConnID connID = new ConnID();
   String name;

   public Flow(ConnID connID, String name) {
      this.connID.copy(connID);
      this.name = name;

      ThreadRecycler.startNewJob(new NullAdaptor(this));
   }

   public static synchronized void createIfNeeded(ConnID connID) {
      if (!upFlowList.containsKey(connID)) {
System.out.println("Creating up flow");
         Flow f = new Flow(connID, "up");
         upFlowList.put(connID, f);
      }

      if (!downFlowList.containsKey(connID)) {
System.out.println("Creating down flow");
         Flow f = new Flow(connID, "down");
         downFlowList.put(connID, f);
      }
   }

   public static synchronized Flow findUpFlow(ConnID connID) {
      return (Flow) upFlowList.get(connID);
   }

   public static synchronized Flow findDownFlow(ConnID connID) {
      return (Flow) downFlowList.get(connID);
   }

   public void setInput(MessageInputStream is) {
      synchronized(inputLock) {
// TODO: close old one if it exists?
System.out.println("Flow " + name + " got input stream");
         this.is = is;
         inputLock.notifyAll();
      }
   }

   public void setOutput(MessageOutputStream os) {
      synchronized(outputLock) {
// TODO: close old one if it exists?
System.out.println("Flow " + name + " got output stream");
         this.os = os;
         outputLock.notifyAll();
      }
   }

   public Message receiveMessage() {
      synchronized(inputLock) {
         while (true) {
            while (is == null) {
               try {
                  inputLock.wait();
               } catch (InterruptedException e) {}
            }

            try {
               return is.readMessage();
            } catch (IOException e) {
// TODO: Try to establish new connection?
               is = null;
            }
         }
      }
   }

   public synchronized void sendMessage(Message m) {
      synchronized (outputLock) {
         while (true) {
            while (os == null) {
               try {
                  outputLock.wait();
               } catch (InterruptedException e) {}
            }

            try {
               os.writeMessage(m);
               return;
            } catch (IOException e) {
// TODO: Try to establish new connection?
               os = null;
            }
         }
      }
   }
}
