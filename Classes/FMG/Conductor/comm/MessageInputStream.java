package FMG.Conductor.comm;

import java.io.*;

/**
 * This abstract class provides a template for an object that can read
 * messages.
 * <p>
 * TODO: This abstraction may no longer server any purpose.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.7 $
 */

public abstract class MessageInputStream {

   /**
    * Implement this method in a subclass to return a message after reading
    * it from the stream.
    * @return A message read from a stream.
    * @exception java.io.IOException if an error occurs while reading.
    */
   public abstract Message readMessage() throws IOException;

   /**
    * Implement this method in a subclass to close the input end of a file
    * or socket.
    * @return No return value.
    */
   public abstract void shutdown();

}
