package FMG.Conductor.dataflow.comm;

import FMG.Conductor.util.*;
import FMG.IPcept.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.messages.*;

import java.net.*;
import java.io.*;

/* Remember: output is upstream */

public class RawIO extends IO {

   private InetAddress sourceAddr;
   private int sourcePort;
   private InetAddress destAddr;
   private int destPort;

   private Object startLock = new Object();
   private boolean startInput = false;

   protected RawDataOutputStream os;
   protected RawDataInputStream is;

   // an ack waiting to be returned
   private SegmentAck ack;

   /* create RawIO for client end */
   public RawIO(Socket s, ConnID id, UpstreamBoundary upstreamBoundary, 
                                                        IOManager manager) {
      super(upstreamBoundary, Direction.down, manager);
      setSocket(s);
      startThreads();
   }

   /* create RawIO for server end */
   public RawIO(InetAddress sourceAddr, int sourcePort, 
                InetAddress destAddr, int destPort, ConnID id,
                UpstreamBoundary upstreamBoundary, IOManager manager) {
      super(upstreamBoundary, Direction.up, manager);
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

   public void startInput() {
      synchronized (startLock) {
         startInput = true;
         startLock.notifyAll();
      }
   }

   public void waitForStartInput() {
      synchronized (startLock) {
         while (! startInput) {
            try {
               startLock.wait();
            } catch (InterruptedException e) {}
         }
      }
   }

   public void handleInputStream() {
      Thread currentThread = Thread.currentThread();

      waitForSocket();
      waitForStartInput();

      if (Measure.on) {
         long inputStartTime = Measure.getTime();
         Measure.println("RawIO data flow begins " + inputStartTime + " msec");
      }

      if (Debug.level > Debug.DATAFLOW_OPEN_CLOSE) {
         Debug.println("** RawIO: input starting up");
      }
      try {
         while (is!=null) {
            Message m = is.readMessage();
            if (Debug.level > Debug.DATAFLOW_MESSAGE_HANDLING) {
               Debug.println("RawIO: got " + m);
            }
            putAMessage(m);
         }
         if (Debug.level > Debug.DATAFLOW_OPEN_CLOSE) {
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
               if (Debug.level > Debug.DATAFLOW_OPEN_CLOSE) {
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

         if (Debug.level > Debug.DATAFLOW_OPEN_CLOSE) {
            Debug.println("** RawIO: output starting up");
         }
         while (!upstreamClosed) {
            Message m = getAMessage();
// TODO: what if it's an upward moving event ... in particular an EOF?
            if (m != null) {
               if (Debug.level > Debug.DATAFLOW_MESSAGE_HANDLING) {
                  Debug.println("RawIO: delivering " + m);
               }
//Debug.timedPrintln("RawIO, writing message: " + m);
               os.writeMessage(m);

               if (ack != null) {
                  putAMessage(ack);
                  ack = null;
               }

//Debug.timedPrintln("RawIO, done writing message: " + m);
               ((Recyclable) m).recycle();
            }
         }
      } catch (IOException e) {
         putAMessage(EOF.getNewMessage(Direction.up));
      } finally {
         if (Debug.level > Debug.DATAFLOW_OPEN_CLOSE) {
            Debug.println("** RawIO: output handler ended");
         }
      }
      manager.connectionEnded(dir.isDown());
   }

   public boolean handleEventEntry(SwitchPlan sp) {
      super.handleEventEntry(sp);

      if (Debug.level > Debug.DATAFLOW_MESSAGE_INFO) {
         Debug.println("RawIO: turning around SwitchPlan");
      } 

      sp.removeSelf();
      if (sp.nextLeg()) {
         manager.forwardSwitchPlan(sp);
      } else {
         sp.recycle();
      }
      return false;
   }

   public boolean handleEventEntry(SegmentAck incomingAck) {
      if (Debug.level > Debug.DATAFLOW_MESSAGE_HANDLING) {
         Debug.println("RawIO: got ack: " + incomingAck);
      }
      incomingAck.removeSelf();
      incomingAck.recycle();

      return false;
   }

   public boolean handleEventEntry(DataFragment df) {
      if (df.isEndOfSegment()) {
         if (ack != null) {
            throw new RuntimeException("Unexpected event");
         }
         ack = SegmentAck.getNewMessage(df.segmentID());
      }
      return true;
   }

   public boolean handleEventEntry(EOF eof) {
      super.handleEventEntry(eof);

      if (eof.flowDir().isUp()) {
         if (Debug.level > Debug.DATAFLOW_OPEN_CLOSE) {
            Debug.println("** RawIO: shutdown(input) for reverse close");
         }
         is.shutdown();
         putAMessage(Shutdown.getNewMessage(Direction.neutral));
         return true;
      } else {
         os.shutdown();
         putAMessage(Shutdown.getNewMessage(Direction.up));
         return true;
      }
   }

   public boolean handleEventEntry(Shutdown sd) {
      if (sd.flowDir().isUp()) {
         close(Direction.down);
      } else {
         close(Direction.up);
      }

      sd.removeSelf();
      sd.recycle();
      return false;
   }

   public boolean handleEventExit(EOF eof) {
      if (eof.flowDir().isNeutral()) {
         is = null;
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

   public void prepareToBlock() {
   }

}
