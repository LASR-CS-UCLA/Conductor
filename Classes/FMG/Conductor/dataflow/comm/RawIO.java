package FMG.Conductor.dataflow.comm;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.messages.*;

import java.net.*;
import java.io.*;

public class RawIO extends IO {

   private InetAddress addr;
   private int port;

   /* create RawIO for client end */
   public RawIO(Socket s, ConnID id, 
                Endpoint outputEndpoint, Lock outputLock, IOManager manager) {
      super(outputEndpoint, outputLock, Direction.down, manager);
      setSocket(s);
      startThreads();
   }

   /* create RawIO for server end */
   public RawIO(InetAddress addr, int port, ConnID id,
                Endpoint outputEndpoint, Lock outputLock, IOManager manager) {
      super(outputEndpoint, outputLock, Direction.up, manager);
      this.addr = addr;
      this.port = port;
      startThreads();
   }

   protected void createStreams() {
      try {
         os = new RawDataOutputStream(s.getOutputStream());
         is = new RawDataInputStream(s.getInputStream());
      } catch (IOException e) {
         throw new RuntimeException(e.toString());
      }
   }

   public void handleInputStream() {
      waitForSocket();
      waitForInputEndpoint();
      if (Debug.level > Debug.COMM_OPEN_CLOSE) {
         Debug.println("** RawIO: input starting up");
      }
      try {
         while (inputEndpoint != null) {
            Message m = is.readMessage();
            if (Debug.level > Debug.COMM_MESSAGE_HANDLING) {
               Debug.println("RawIO: got " + m);
            }
            putAMessage(m);
         }
         if (Debug.level > Debug.COMM_OPEN_CLOSE) {
            Debug.println("** RawIO: input handler ended");
         }
      } catch (IOException e) {
         throw new RuntimeException("Case not handled");
      }
   }

   public void handleOutputStream() {
      try {
         if (s == null) {   /* am I the server end? */
            setSocket(new Socket(addr, port));
         }

         if (Debug.level > Debug.COMM_OPEN_CLOSE) {
            Debug.println("** RawIO: output starting up");
         }
         while (outputEndpoint != null) {
            try {
               Message m = getAMessage();
               if (m instanceof SwitchPlan) {
                  if (Debug.level > Debug.COMM_MESSAGE_HANDLING) {
                     Debug.println("RawIO: got SwitchPlan");
                  }
                  SwitchPlan sp = (SwitchPlan) m;
                  if (sp.nextLeg()) {
                     if (Debug.level > Debug.COMM_MESSAGE_HANDLING) {
                        Debug.println("RawIO: turning around SwitchPlan");
                     }
                     manager.forwardSwitchPlan(sp);
                  }
               } else if (m != null) {
                  if (Debug.level > Debug.COMM_MESSAGE_HANDLING) {
                     Debug.println("RawIO: delivering " + m);
                  }
                  os.writeMessage(m);
                  ((Recyclable) m).recycle();
               }
            } catch (InterruptedException e) {}
         }
      } catch (IOException e) {
         putAMessage(EOF.getNewMessage(Direction.up));
      } finally {
         if (Debug.level > Debug.COMM_OPEN_CLOSE) {
            Debug.println("** RawIO: output handler ended");
         }
      }
   }
}
