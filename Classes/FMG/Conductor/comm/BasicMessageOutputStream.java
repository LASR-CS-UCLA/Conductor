package FMG.Conductor.comm;

import java.io.*;
import java.util.Hashtable;

import FMG.Conductor.net.*;

public abstract class BasicMessageOutputStream extends MessageOutputStream {

   protected Hashtable idTable = new Hashtable();
   protected DataOutputStream os;
   protected OutputStream origOS;
   protected OutputCounter counter;

   protected boolean autoFlush = true;

   protected BasicMessageOutputStream(OutputStream os, Hashtable idTable) {
      origOS = os;
      counter = new OutputCounter(os);
      this.os = new DataOutputStream(new BufferedOutputStream(counter, 10240));
      this.idTable = idTable;
   }

   protected static Hashtable makeIDTable(Class[] recognizedMessages) {
      Hashtable table = new Hashtable();

      for (int i=0; i<recognizedMessages.length; i++) {
         table.put(recognizedMessages[i], new Integer(i));
      }

      return table;
   }

   protected static void addToIDTable(Class messageClass, Hashtable table) {
      Integer messageID = new Integer(table.size());
      table.put(messageClass, messageID);
   }

   public void setAutoFlush(boolean shouldAutoFlush) {
      autoFlush = shouldAutoFlush;
   }

   public synchronized void writeMessage(Message m) throws IOException {
      Integer i = (Integer) idTable.get(m.getClass());

      if (i == null) {
         throw new RuntimeException("Received unknown message type: " + 
                                    m.getClass());
      }

      os.write(i.intValue());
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
