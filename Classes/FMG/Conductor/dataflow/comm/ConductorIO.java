package FMG.Conductor.dataflow.comm;

import FMG.Conductor.util.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.messages.*;
import FMG.Conductor.comm.*;

import java.net.*;
import java.io.*;

public class ConductorIO extends IO {

   public ConductorIO(Endpoint outputEndpoint, Lock outputLock, Direction dir, 
                      IOManager manager) {
      super(outputEndpoint, outputLock, dir, manager);
      startThreads();
   }

   protected void createStreams() {
      try {
         is = new DataFlowInputStream(s.getInputStream());
         os = new DataFlowOutputStream(s.getOutputStream());
      } catch (IOException e) {
         throw new RuntimeException(e.toString());
      }
   }

   protected void doActiveStartup(ConnID connID, Direction dir) 
                                                        throws IOException {
      ConnectionInit m = ConnectionInit.getNewMessage(connID,dir);
      os.writeMessage(m);
      m.recycle();
   }
   
   public void handleOutputStream() {
      if (outputEndpoint == null) {
         return;
      }

      if (Debug.level > Debug.COMM_OPEN_CLOSE) {
         Debug.println("** Conductor output starting up");
      }

      try {
         while ((inputEndpoint != null) || (outputEndpoint != null)) {
            try {
               Message m = getAMessage();
               if (Debug.level > Debug.COMM_MESSAGE_HANDLING) {
                  Debug.println("ConductorIO: sending " + m);
               }
               if (m instanceof SwitchPlan) {
                  if (s == null) {
                     SwitchPlan sp = (SwitchPlan) m;
                     NodeID nextNode = sp.getNextNode();

                     /* create socket and streams */
                     setSocket(new Socket(nextNode.getAddress(), 
                                    ConductorServer.CONDUCTOR_PORT));

                     /* do active startup */
                     doActiveStartup(sp.connID, sp.direction());
                  } else {
/* 
 * TODO: see if we're already connected to the right place.  
 *       If not, create new IO 
 */
                  }
               }
               if (m != null) {
                  os.writeMessage(m);
                  ((Recyclable) m).recycle();
               }
            } catch (InterruptedException e) {}
         }
         s.close();
      } catch (IOException e) {
         if ((inputEndpoint != null) || (outputEndpoint != null)) {
            System.err.println("ConductorIO(output): " + e);
         }
      }
      if (Debug.level > Debug.COMM_OPEN_CLOSE) {
         Debug.println("** ConductorIO: output handler ended");
      }
   }

   public void handleInputStream() {
      waitForSocket();

      if (Debug.level > Debug.COMM_OPEN_CLOSE) {
         Debug.println("** Conductor input starting up");
      }
      try {
         while ((inputEndpoint != null) || (outputEndpoint != null)) {
            Message m = is.readMessage();
            if (Debug.level > Debug.COMM_MESSAGE_HANDLING) {
               Debug.println("ConductorIO: receiving " + m);
            }
            putAMessage(m);
         }
      } catch (IOException e) {
         if ((inputEndpoint != null) || (outputEndpoint != null)) {
            System.err.println("ConductorIO(input): " + e);
            manager.connectionFailed();
         }
      }
      if (Debug.level > Debug.COMM_OPEN_CLOSE) {
         Debug.println("** ConductorIO: input handler ended");
      }
   }
}
