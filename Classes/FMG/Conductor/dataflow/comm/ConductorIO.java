package FMG.Conductor.dataflow.comm;

import FMG.Conductor.util.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.messages.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.monitor.*;

import java.net.*;
import java.io.*;

public class ConductorIO extends IO {

   protected BasicMessageInputStream is;
   protected BasicMessageOutputStream os;

   protected ConnID connID;
   protected NodeID nextNode = new NodeID();

   public ConductorIO(ConnID connID, Endpoint outputEndpoint, Lock outputLock, 
                      Direction dir, IOManager manager) {
      super(outputEndpoint, outputLock, dir, manager);
      this.connID = connID.duplicate();
      startThreads();
   }

   protected void createStreams() {
      try {
         nextNode = new NodeID(s.getInetAddress());
         is = new DataFlowInputStream(s.getInputStream());

         if (os != null) {
            EnvMonitor.getMonitor().unregisterOutputStream(os);
         }
         os = new DataFlowOutputStream(s.getOutputStream());
         EnvMonitor.getMonitor().registerOutputStream(nextNode, os);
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

      int messagesSent = 0;
      int tensSent = 0;

      while (true) {    // Look to handle socket failures
         if (Debug.level > Debug.COMM_OPEN_CLOSE) {
            Debug.println("** Conductor output starting up");
         }

         try {
            while ((inputEndpoint != null) || (outputEndpoint != null)) {
               try {
                  Message m = getAMessage();
                  if (Debug.level > Debug.DATAFLOW_MESSAGE_HANDLING) {
                     if (++messagesSent == 10) {
                        messagesSent = 0;
                        Debug.println("ConductorIO: sent " + 
                                      ++tensSent + "0 messages");
                     }
                  }
                  if (Debug.level > Debug.COMM_MESSAGE_HANDLING) {
                     Debug.println("ConductorIO: sending " + m);
                  }
                  if (m instanceof SwitchPlan) {
                     SwitchPlan sp = (SwitchPlan) m;
                     NodeID newNextNode = sp.getNextNode();
                     if (s == null) {
                        /* create socket and streams */
                        setSocket(new Socket(newNextNode.getAddress(), 
                                       ConductorServer.CONDUCTOR_PORT));

/* TODO: should register actual link param desires (from plan) */
                        EnvMonitor.getMonitor().
                                     registerDatapath(sp.connID, nextNode, 
                                                      LinkParams.MAX_PARAMS);

   
                        /* do active startup */
                        doActiveStartup(sp.connID, sp.direction());
                     } else {
                        /* are we already connected to the right place? */
                        if (! nextNode.equals(newNextNode)) {
                           /* nope! */
                           Debug.println("Re-connecting data socket");
                           EnvMonitor.getMonitor().
                                      unregisterDatapath(sp.connID, nextNode);
                           s.close();

                           /* create socket and streams */
                           setSocket(new Socket(newNextNode.getAddress(), 
                                          ConductorServer.CONDUCTOR_PORT));
   
/* TODO: should register actual link param desires (from plan) */
                           EnvMonitor.getMonitor().
                                    registerDatapath(sp.connID, nextNode, 
                                                      LinkParams.MAX_PARAMS);

                           /* do active startup */
                           doActiveStartup(sp.connID, sp.direction());
                        } else {
/* TODO: should register actual link param desires (from plan) */
                           EnvMonitor.getMonitor().
                                    registerDatapath(sp.connID, nextNode, 
                                                      LinkParams.MAX_PARAMS);
                        }
                     }
                  }
                  // HACK for SOSP
                  if (m instanceof InterfaceControl) {
                     ((InterfaceControl) m).doIt();
                     ((Recyclable) m).recycle();
                     m = null;
                  }

                  if (m instanceof EOF) {
                     /* unregister os with monitor */
                     EnvMonitor.getMonitor().unregisterOutputStream(os);
                     EnvMonitor.getMonitor().
                                   unregisterDatapath(connID, nextNode);
                  }

                  if (m != null) {
                     if (s!=null) {
//if (m instanceof DataFragment) {
//   DataFragment df = (DataFragment) m;
//   if (df.isBlock()) {
//      if (df.isEndOfSegment()) {
//         System.out.println("ConductorIO: sending end of block " + 
//                            df.segmentID() + "(" + df.length() + ")");
//      } else {
//         System.out.println("ConductorIO: sending part of block" + 
//                            "(" + df.length() + ")");
//      }
//   } else {
//         System.out.println("ConductorIO: sending bytes ending in " + 
//                            df.segmentID() + "(" + df.length() + ")");
//   }
//}
                        os.writeMessage(m);
                     }
                     ((Recyclable) m).recycle();
                  }
               } catch (InterruptedException e) {}
            }
            s.close();

            if (Debug.level > Debug.COMM_OPEN_CLOSE) {
               Debug.println("** ConductorIO: output handler closed socket");
            }
            return;
         } catch (IOException e) {
            if ((inputEndpoint == null) && (outputEndpoint == null)) {
               // connection is done, forget the failure
               EnvMonitor.getMonitor().unregisterOutputStream(os);
               EnvMonitor.getMonitor().  unregisterDatapath(connID, nextNode);
               return;
            }

            System.err.println("ConductorIO(output): " + e);
            try {
               EnvMonitor.getMonitor().unregisterOutputStream(os);
               EnvMonitor.getMonitor().  unregisterDatapath(connID, nextNode);
               s.close();
               s = null;
               socketSet = false;
            } catch (IOException ignore) {}
            handleOutputStream();   /* wait to re-establish socket */
         }
      }
   }

   public void handleInputStream() {
      // TODO: this has to get re-established by the recovery protocol every 
      //       time the connection is restarted
      int prevSegmentID = 0;

      int messagesReceived = 0;
      int tensReceived = 0;

      while (true) {   // loop to handle socket failures
         waitForSocket();

         if (Debug.level > Debug.COMM_OPEN_CLOSE) {
            Debug.println("** Conductor input starting up");
         }
         try {
            while ((inputEndpoint != null) || (outputEndpoint != null)) {
               Message m = is.readMessage();

               /* establish a segment ID on non-block segments */
               if (m instanceof DataFragment) {
                  DataFragment df = (DataFragment) m;
                  df.informOfPreviousSegmentID(prevSegmentID);
                  prevSegmentID = df.segmentID();
//if (df.isBlock()) {
//   if (df.isEndOfSegment()) {
//      System.out.println("ConductorIO: got end of block " + df.segmentID());
//   } else {
//      System.out.println("ConductorIO: got part of block");
//   }
//} else {
//      System.out.println("ConductorIO: got bytes ending in " + 
//                         df.segmentID());
//}
               }

               if (Debug.level > Debug.COMM_MESSAGE_HANDLING) {
                  Debug.println("ConductorIO: receiving " + m);
               }
               if (Debug.level > Debug.DATAFLOW_MESSAGE_HANDLING) {
                  if (++messagesReceived == 10) {
                     messagesReceived = 0;
                     Debug.println("ConductorIO: received " + 
                                   ++tensReceived + "0 messages");
                  }
               }
               putAMessage(m);
            }
            if (Debug.level > Debug.COMM_OPEN_CLOSE) {
               Debug.println("** ConductorIO: input handler ended");
            }
            return;
         } catch (IOException e) {
            if ((inputEndpoint != null) || (outputEndpoint != null)) {
               System.err.println("ConductorIO(input): " + e);
               manager.connectionFailed();
               try {
                  s.close();
               } catch (IOException ignore) {}
               s = null;
               socketSet = false;
            } else {
               System.err.println("ConductorIO(input): ending on " + 
                                  "close or error");
               return;
            }
         }
      }
   }

}
