package FMG.Conductor.dataflow.comm;

import FMG.Conductor.util.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.messages.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.monitor.*;

import java.net.*;
import java.io.*;

/* Remember: output is upstream */

public class ConductorIO extends IO {

   protected BasicMessageInputStream is;
   protected BasicMessageOutputStream os;

   protected ConnID connID;
   protected NodeID nextNode = new NodeID();

   protected boolean flushNeeded = false;

   public ConductorIO(ConnID connID, UpstreamBoundary upstreamBoundary,
                      Direction dir, IOManager manager) {
      super(upstreamBoundary, dir, manager);
      this.connID = connID.duplicate();
      startThreads();
   }

   public static void registerMessages() {
      SwitchPlan.registerSelf();
      DataFragment.registerSelf();
      EOF.registerSelf();
      ConnectionInit.registerSelf();
      SegmentAck.registerSelf();
      Shutdown.registerSelf();
   }

   protected void createStreams() {
      try {
         nextNode = new NodeID(s.getInetAddress());
         is = new DataFlowInputStream(s.getInputStream());

         if (os != null) {
            EnvMonitor.getMonitor().unregisterOutputStream(os);
         }
         os = new DataFlowOutputStream(s.getOutputStream());
         os.setAutoFlush(false);
         EnvMonitor.getMonitor().registerOutputStream(nextNode, os);
      } catch (IOException e) {
         throw new RuntimeException(e.toString());
      }
   }

   protected void doActiveStartup(ConnID connID, Direction dir) 
                                                        throws IOException {
      ConnectionInit m = ConnectionInit.getNewMessage(connID,dir);
      os.writeMessage(m);
      flushNeeded = true;
      m.recycle();
   }
   
   public void handleOutputStream() {
      if (upstreamClosed) {
         return;
      }

      // For debugging only
      int messagesSent = 0;

      while (true) {    // Look to handle socket failures
         if (Debug.level > Debug.DATAFLOW_OPEN_CLOSE) {
            Debug.println("** Conductor output starting up");
         }

         try {
            while ((! upstreamClosed) || (! downstreamClosed)) {
               Message m = getAMessage();
               if (Debug.level > Debug.DATAFLOW_MESSAGE_INFO) {
                  messagesSent++;
                  if ((messagesSent % 10) == 0) {
                     Debug.println("ConductorIO: sent " + 
                                   messagesSent + " messages");
                  }
               }
               if (Debug.level > Debug.DATAFLOW_MESSAGE_HANDLING) {
                  Debug.println("ConductorIO: sending " + m);
               }

               if (m != null) {
                  if (s!=null) {
//Debug.timedPrintln("ConductorIO, writing message: " + m);
                     os.writeMessage(m);
//Debug.timedPrintln("ConductorIO, done writing message: " + m);
                     flushNeeded = true;
                  }
                  ((Recyclable) m).recycle();
               }
            }
            os.flush();
            s.close();

            if (Debug.level > Debug.DATAFLOW_OPEN_CLOSE) {
               Debug.println("** ConductorIO: output handler closed socket");
            }
            manager.connectionEnded(false);
            return;
         } catch (IOException e) {
            if (upstreamClosed && downstreamClosed) {
               // connection is done, forget the failure
               EnvMonitor.getMonitor().unregisterOutputStream(os);
               EnvMonitor.getMonitor().unregisterDatapath(connID, nextNode);

               System.err.println("** ConductorIO(output): ending on " + 
                                  "close or error");
               try {
                  s.close();
               } catch (IOException ignore) {}
               manager.connectionEnded(false);
               return;
            }

            System.err.println("ConductorIO(output): " + e);
            try {
               EnvMonitor.getMonitor().unregisterOutputStream(os);
               EnvMonitor.getMonitor().unregisterDatapath(connID, nextNode);
               os.flush();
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

      // For debugging only
      int messagesReceived = 0;

      Thread currentThread = Thread.currentThread();

      while (true) {   // loop to handle socket failures
         waitForSocket();

         if (Debug.level > Debug.DATAFLOW_OPEN_CLOSE) {
            Debug.println("** Conductor input starting up");
         }
         try {
            while ((! upstreamClosed) || (! downstreamClosed)) {
               Message m = is.readMessage();

               /* establish a segment ID on non-block segments */
               if (Debug.level > Debug.DATAFLOW_MESSAGE_HANDLING) {
                  Debug.println("ConductorIO: receiving " + m);
               }
               if (Debug.level > Debug.DATAFLOW_MESSAGE_INFO) {
                  messagesReceived++;
                  if ((messagesReceived % 10) == 0) {
                     Debug.println("ConductorIO: received " + 
                                   messagesReceived + " messages");
                  }
               }
               putAMessage(m);
            }
            if (Debug.level > Debug.DATAFLOW_OPEN_CLOSE) {
               Debug.println("** ConductorIO: input handler ended");
            }
            return;
         } catch (IOException e) {
            if ((! upstreamClosed) || (! downstreamClosed)) {
               System.err.println("ConductorIO(input): " + e);
               manager.connectionFailed();
               try {
                  s.close();
               } catch (IOException ignore) {}
               s = null;
               socketSet = false;
            } else {
               if (Debug.level > Debug.DATAFLOW_OPEN_CLOSE) {
                  Debug.println("** ConductorIO(input): ending on " + 
                                  "close or error");
               }

               try {
                  s.close();
               } catch (IOException ignore) {}
               return;
            }
         }
      }
   }

   public boolean handleEventEntry(SwitchPlan sp) {
      super.handleEventEntry(sp);

      NodeID newNextNode = sp.getNextNode();
      try {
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
               EnvMonitor.getMonitor().unregisterDatapath(sp.connID, nextNode);
               try {
                  os.flush();
                  s.close();
               } catch (IOException e) {}

               /* create socket and streams */
               setSocket(new Socket(newNextNode.getAddress(), 
                                    ConductorServer.CONDUCTOR_PORT));

/* TODO: should register actual link param desires (from plan) */
               EnvMonitor.getMonitor().registerDatapath(sp.connID, nextNode, 
                                                        LinkParams.MAX_PARAMS);

               /* do active startup */
               doActiveStartup(sp.connID, sp.direction());
            } else {
/* TODO: should register actual link param desires (from plan) */
               EnvMonitor.getMonitor().registerDatapath(sp.connID, nextNode, 
                                                        LinkParams.MAX_PARAMS);
            }
         }
      } catch (IOException e) {
         s = null;
         socketSet = false;
      }
      return true;
   }

   public boolean handleEventEntry(Shutdown sd) {
      if (sd.flowDir().isUp()) {
         close(Direction.down);
      } else {
         close(Direction.up);
      }
      return true;
   }

   public boolean handleEventExit(Shutdown sd) {
      if (sd.flowDir().isUp()) {
         close(Direction.up);
      } else {
         close(Direction.down);
      }
      return false;
   }

   public void close(Direction dir) {
      super.close(dir);

      /* unregister os with monitor */
      EnvMonitor.getMonitor().unregisterOutputStream(os);
      EnvMonitor.getMonitor().unregisterDatapath(connID, nextNode);
   }

   public void prepareToBlock() {
      if (flushNeeded) {
         // sync any outstanding messages
         os.flush();
         flushNeeded = false;
      }
   }

}
