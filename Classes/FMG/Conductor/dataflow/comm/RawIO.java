package FMG.Conductor.dataflow.comm;

import FMG.Conductor.util.*;
import FMG.Conductor.net.SocketControl;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.messages.*;

import java.net.*;
import java.io.*;

public class RawIO extends IO {

   private InetAddress sourceAddr;
   private int sourcePort;
   private InetAddress destAddr;
   private int destPort;

   protected MessageOutputStream os;
   protected MessageInputStream is;

   /* create RawIO for client end */
   public RawIO(Socket s, ConnID id, 
                Endpoint outputEndpoint, Lock outputLock, IOManager manager) {
      super(outputEndpoint, outputLock, Direction.down, manager);
      setSocket(s);
      startThreads();
   }

   /* create RawIO for server end */
   public RawIO(InetAddress sourceAddr, int sourcePort, 
                InetAddress destAddr, int destPort, ConnID id,
                Endpoint outputEndpoint, Lock outputLock, IOManager manager) {
      super(outputEndpoint, outputLock, Direction.up, manager);
      this.sourceAddr = sourceAddr;
      this.sourcePort = sourcePort;
      this.destAddr = destAddr;
      this.destPort = destPort;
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

      if (Measure.on) {
         long inputStartTime = Measure.getTime();
         Measure.println("RawIO data flow begins " + inputStartTime + " msec");
      }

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
            try {
               // Try to masquerade as the source
               if (Debug.level > Debug.COMM_OPEN_CLOSE) {
                  Debug.println("Attempting to masquerade as " + sourceAddr);
               }
               setSocket(SocketControl.createUnproxiedSocket(
                                 destAddr, destPort, sourceAddr, sourcePort));
            } catch (IOException e) {
               // Fall back on normal method
               if (Debug.level > Debug.WARNING) {
                  Debug.println("Warning: Failed to masquerade as source");
               }
               setSocket(new Socket(destAddr, destPort));
            }
         }

         if (Debug.level > Debug.COMM_OPEN_CLOSE) {
            Debug.println("** RawIO: output starting up");
         }
         while (outputEndpoint != null) {
            try {
               Message m = getAMessage();
               if (m instanceof SwitchPlan) {
                  if (Debug.level > Debug.COMM_MESSAGE_INFO) {
                     Debug.println("RawIO: got SwitchPlan");
                  }
                  SwitchPlan sp = (SwitchPlan) m;
                  if (sp.nextLeg()) {
                     if (Debug.level > Debug.COMM_MESSAGE_INFO) {
                        Debug.println("RawIO: turning around SwitchPlan");
                     }
                     manager.forwardSwitchPlan(sp);
                  }
               } else if (m instanceof SegmentAck) {
                  if (Debug.level > Debug.COMM_MESSAGE_INFO) {
                     Debug.println("RawIO: got ack: " + m);
                  }
                  ((SegmentAck) m).recycle();
               } else if (m != null) {
                  if (Debug.level > Debug.COMM_MESSAGE_HANDLING) {
                     Debug.println("RawIO: delivering " + m);
                  }
                  os.writeMessage(m);
                  if (m instanceof DataFragment) {
                     DataFragment df = (DataFragment) m;
//if (df.isBlock()) {
//   if (df.isEndOfSegment()) {
//      System.out.println("Delivering end of block " + df.segmentID());
//   } else {
//      System.out.println("Delivering part of block");
//   }
//} else {
//   System.out.println("Delivering bytes ending in " + df.segmentID() + 
//                      " (" + df.isEndOfSegment() + ")");
//}

                     if (df.isEndOfSegment()) {
                        SegmentAck ack = SegmentAck.getNewMessage(
                                                        df.segmentID());
                        if (Debug.level > Debug.COMM_MESSAGE_INFO) {
                           Debug.println("RawIO: sending ack: " + ack);
                        }
                        putAMessage(ack);
                     }
                  }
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
