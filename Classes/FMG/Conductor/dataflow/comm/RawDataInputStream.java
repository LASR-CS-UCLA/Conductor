package FMG.Conductor.dataflow.comm;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.messages.*;
import FMG.Conductor.net.*;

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
      } catch (EOFException e) {
         closed=true;
         m.recycle();
         return DataFlowClose.getNewMessage();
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
