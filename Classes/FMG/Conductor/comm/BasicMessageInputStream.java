package FMG.Conductor.comm;

import java.io.*;

import FMG.Conductor.net.*;
import FMG.Conductor.util.Debug;

public abstract class BasicMessageInputStream extends MessageInputStream {

   private static final int MAX_MESSAGE_LEN = 10240;
   private static final int MAX_MESSAGE_TYPES = 200;
   private static final int MAX_DYNAMIC_TYPES = 100;

   private static Message[] prototypes = new Message[MAX_MESSAGE_TYPES];
   private static int numDynamicTypes = 0;

   protected DataInputStream is;
   protected InputStream origIS;

   protected BasicMessageInputStream(InputStream is) {
      origIS = is;
      this.is = new DataInputStream(new BufferedInputStream(is, 10240));
   }

   /*
    * Message classes must call this method before they can be read and
    * written.  The return value is the message's id, which must be returned
    * when getMessageID() is called on that message.
    */
   public static int registerMessagePrototype(Message m) {
      int newID = numDynamicTypes;
      numDynamicTypes++;
      prototypes[newID] = m;
      return newID;
   }

   /* Same as above, but should be used by dynamically loaded extension 
      modules (we can't know which modules, or in what order will be loaded
      at each node) */
   public static void registerMessagePrototype(Message m, int id) {
      if (id < MAX_DYNAMIC_TYPES) {
         throw new RuntimeException("Cannot register message, invalid id");
      }

      if (prototypes[id] != null) {
         throw new RuntimeException("Cannot register message, id clash!!!");
      }

      prototypes[id] = m;
   }

   public synchronized Message readMessage() throws IOException {
      int type = is.read();

      if (type<0) {
         throw new IOException("Bad read");
      }

      if ((type >= MAX_MESSAGE_TYPES) || 
          (prototypes[type] == null)) {
         throw new RuntimeException("Got message of unknown type:" + type);
      }

      return prototypes[type].readNewMessage(is);
   }

   public synchronized void shutdown() {
      try {
         SocketControl.shutdown(origIS);
      } catch (IOException e) {
         System.err.println("Caught exception shutting down message " + 
                            "input stream: " + e);
      }
   }
}
