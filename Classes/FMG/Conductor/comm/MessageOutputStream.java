package FMG.Conductor.comm;

import java.io.*;

/**
 * This abstract class provides a template for an object that writes messages
 * to a stream.
 * <p>
 * TODO: this may no longer be a useful abstraction.
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.7 $
 */

public abstract class MessageOutputStream {

   /**
    * Implement this method in a sublcass to write a message to a stream.
    * @param m The message to write.
    * @exception java.io.IOException if an exception occurs while writing.
    */
   public abstract void writeMessage(Message m) throws IOException;

   /**
    * Implement this method in a subclass to shutdown the writing end of
    * a file or socket.
    * @return No return value.
    */
   public abstract void shutdown();

}
