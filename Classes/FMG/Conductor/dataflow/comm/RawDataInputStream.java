package FMG.Conductor.dataflow.comm;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.messages.*;
import FMG.Conductor.net.*;
import FMG.Conductor.util.Debug;

public class RawDataInputStream extends MessageInputStream {

   protected InputStream is;
   protected boolean closed = false;

   public RawDataInputStream(InputStream is) {
      this.is = is;
   }

   public Message readMessage() throws IOException {
      if (closed) {
         throw new IOException("readMessage() called closed input stream");
      }

      RawData m = RawData.getNewMessage();
      try {
         m.readRawBytes(is);
         return m;
      } catch (IOException e) {
         closed=true;
         Debug.println(3,"Raw input closing for EOF or error");
         return DataFlowClose.getNewMessage(false);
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
