package FMG.Conductor.dataflow.comm;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.messages.*;
import FMG.Conductor.net.*;
import FMG.Conductor.util.*;

public class RawDataInputStream extends MessageInputStream {

   protected InputStream is;
   protected boolean closed = false;
   int prevSegmentID = 0;

   public RawDataInputStream(InputStream is) {
      this.is = is;
   }

   public Message readMessage() throws IOException {
      if (closed) {
         throw new IOException("readMessage() called closed input stream");
      }

      DataFragment m = DataFragment.getNewMessage();
      try {
         m.readRawBytes(is);
         m.informOfPreviousSegmentID(prevSegmentID);
         prevSegmentID = m.segmentID();
         return m;
      } catch (IOException e) {
         m.recycle();
         closed=true;
         if (Debug.level > Debug.COMM_OPEN_CLOSE) {
            Debug.println("Raw input closing: " + e);
         }
         return EOF.getNewMessage(Direction.neutral);
      }
   }

   public void shutdown() {
      try {
         SocketControl.shutdown(is);
      } catch (IOException e) {
         throw new RuntimeException("Unexpected IOException on shutdown: " + 
                                    e);
      }
   }
}
