package FMG.Conductor.dataflow;

import java.util.Hashtable;
import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;

public class Flow {

   protected static Hashtable upFlowList = new Hashtable();
   protected static Hashtable downFlowList = new Hashtable();

   protected MessageInputStream is = null;
   protected MessageOutputStream os = null;

   protected Object inputLock = new Object();
   protected Object outputLock = new Object();

   public Flow opposite;
   protected ConnID connID = new ConnID();
   protected String name;

   protected boolean closed = false;

   NullAdaptor adaptor = new NullAdaptor(this);

   protected Flow(ConnID connID, String name) {
      this.connID.copy(connID);
      this.name = name;

      ThreadRecycler.startNewJob(adaptor);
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
      synchronized(inputLock) {
// TODO: close old one if it exists?
         this.is = is;
         inputLock.notifyAll();
      }
   }

   public void setOutput(MessageOutputStream os) {
      synchronized(outputLock) {
// TODO: close old one if it exists?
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
