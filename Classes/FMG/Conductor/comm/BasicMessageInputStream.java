package FMG.Conductor.comm;

import java.io.*;

import FMG.Conductor.net.*;
import FMG.Conductor.util.Debug;

public abstract class BasicMessageInputStream extends MessageInputStream {

   private static final int MAX_MESSAGE_LEN = 10240;
   private static final int MAX_MESSAGE_TYPES = 100;

   private static Message[] prototypes = new Message[MAX_MESSAGE_TYPES];
   private static int numRegisteredMessageTypes = 0;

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
      int newID = numRegisteredMessageTypes;
      numRegisteredMessageTypes++;
      prototypes[newID] = m;
      return newID;
   }

   public synchronized Message readMessage() throws IOException {
      int type = is.read();
//Debug.timedPrintln("Starting to receive message of type " + type);

      if (type<0) {
         throw new IOException("Bad read");
      }

      if ((type >= numRegisteredMessageTypes) || 
          (prototypes[type] == null)) {
         throw new RuntimeException("Got message of unknown type:" + type);
      }

      return prototypes[type].readNewMessage(is);
   }

   public synchronized void shutdown() {
      try {
// TODO: This is wrong!  Both flows must close first (in datacomm)!
//       implement in sublcass
         SocketControl.shutdown(origIS);
      } catch (IOException e) {
         System.err.println("Caught exception shutting down message " + 
                            "input stream: " + e);
      }
   }
}
