package FMG.Conductor.comm;

import java.io.*;

import FMG.Conductor.net.OutputCounter;
import FMG.IPcept.*;
import FMG.Conductor.util.Debug;

public abstract class BasicMessageOutputStream extends MessageOutputStream {

   protected DataOutputStream os;
   protected OutputStream origOS;
   protected OutputCounter counter;

   protected boolean autoFlush = true;

   protected BasicMessageOutputStream(OutputStream os) {
      origOS = os;
      counter = new OutputCounter(os);
      this.os = new DataOutputStream(new BufferedOutputStream(counter, 10240));
   }

   public void setAutoFlush(boolean shouldAutoFlush) {
      autoFlush = shouldAutoFlush;
   }

   public synchronized void writeMessage(Message m) throws IOException {
      os.write(m.getMessageID());
      m.sendSelf(os);
      if (autoFlush) {
         os.flush();
      }
   }

   public synchronized void flush() {
      try {
         os.flush();
      } catch (IOException e) {}
   }

   public synchronized void shutdown() {
      try {
         os.flush();
         SocketControl.shutdown(origOS);
      } catch (IOException e) {
         System.err.println("Caught exception shutting down " + 
                            "MessageOutputStream: " + e);
      }
   }

   public long bytesSent() {
      return counter.bytesWritten();
   }
}
