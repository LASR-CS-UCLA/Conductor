package FMG.Conductor.dataflow.comm;

import FMG.Conductor.util.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.messages.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.planning.*; 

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
   
   public void handleOutputStream() {
      if (outputEndpoint == null) {
         return;
      }
System.out.println("** Conductor output starting up");

      try {
         while ((inputEndpoint != null) || (outputEndpoint != null)) {
            try {
               Message m = getAMessage();
System.out.println("ConductorIO: sending " + m);
               if (m instanceof SwitchPlan) {
                  if (s == null) {
                     SwitchPlan sp = (SwitchPlan) m;
                     NodeID nextNode = sp.getNextNode();

                     /* create socket and streams */
                     setSocket(new Socket(nextNode.getAddress(), 
                                    ConductorServer.CONDUCTOR_PORT));

                     /* do active startup */
                     os.writeMessage(ConnectionInit.getNewMessage(sp.connID, 
                                                           sp.direction()));
                  } else {
/* 
 * TODO: see if we're already connected to the right place.  
 *       If not, create new IO 
 */
                  }
               }
               if (m != null) {
                  os.writeMessage(m);
               }
	       if (m instanceof SwitchPlan) {
		   Path.findPath(((SwitchPlan)m).connID).updateOutputStream(
				 (DataFlowOutputStream)os);
	       } 
            } catch (InterruptedException e) {}
         }
         s.close();
      } catch (IOException e) {
         if ((inputEndpoint != null) || (outputEndpoint != null)) {
            System.out.println("ConductorIO(output): " + e);
         }
      }
System.out.println("** ConductorIO: output handler ended");
   }

   public void handleInputStream() {
      waitForSocket();

System.out.println("** Conductor input starting up");
      try {
         while ((inputEndpoint != null) || (outputEndpoint != null)) {
            Message m = is.readMessage();
System.out.println("ConductorIO: receiving " + m);
	    if (m instanceof SwitchPlan) {
		Path.findPath(((SwitchPlan)m).connID).updateInputStream(
			      (DataFlowInputStream)is);
	    }
            putAMessage(m);
         }
      } catch (IOException e) {
         if ((inputEndpoint != null) || (outputEndpoint != null)) {
            System.out.println("ConductorIO(input): " + e);
         }
      }
System.out.println("** ConductorIO: input handler ended");
   }
}
