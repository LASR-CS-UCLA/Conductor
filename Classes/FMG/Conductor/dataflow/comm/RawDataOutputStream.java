package FMG.Conductor.dataflow.comm;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.messages.*;
import FMG.Conductor.util.Debug;
import FMG.IPcept.*;

public class RawDataOutputStream extends MessageOutputStream {

   OutputStream os;
   protected boolean autoFlush = true;

   public RawDataOutputStream(OutputStream os) {
      this.os = os;
   }

   protected void setAutoFlush(boolean autoFlush) {
      this.autoFlush = autoFlush;
   }

   public final void writeMessage(Message m) throws IOException {
      m.writeToRaw(os);
      if (autoFlush) {
         os.flush();
      }
   }

   public void flush() {
      try {
         os.flush();
      } catch (IOException e) {}
   }

   public void shutdown() {
      try {
         flush();
         SocketControl.shutdown(os);
      } catch (IOException e) {
         if (Debug.level > Debug.WARNING) {
            System.out.println("WARNING: shutdown failed: " + e);
         }
      }
   }
}
