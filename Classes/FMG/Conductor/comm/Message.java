package FMG.Conductor.comm;

import java.io.*;

import FMG.Conductor.util.*;

/**
 * The Message interface provides a specification for a unit of data
 * that can be read and written via a BasicMessage{In/Out}putStream and
 * stored in various message queues.
 * <p>
 * <b>Important:</b> Note that it is the implementer's responsibility to 
 * ensure that <code>sendSelf()</code> and <code>receiveSelf()</code> are 
 * completely symmetric.  In particular, a call to <code>receiveSelf()</code>
 * must read the same number of bytes that were written in the call to 
 * <code>sendSelf()</code>.  If this does not occur, it is impossible for
 * the caller to know, and subsequent messages will be garbled!
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.11 $
 */

public interface Message {

   /**
    * Create a new message and read in its data from the given input stream.
    * Note that we must already know the type of the message we're about
    * to read so we can pick an object of the right instance to use.
    * This method is meant to allow a prototype Message object to be asked
    * to read in an object of the same type.
    * <p>
    * TODO: this method is really only needed for 
    *       BasicMessage{In/Out}putStream.  Perhaps we need a sub-interface.
    * @param is The input stream to read the object from.
    * @return A new object initialized from the input stream.
    */
   public abstract Message readNewMessage(DataInputStream is) 
                                                     throws IOException;

   /**
    * Get a unique id for this message.  This identifier is intended to
    * be written to the stream so that the reader can determin, in advance,
    * what class to read in.
    * @return A unique id for this message class.
    */
   public abstract int getMessageID();

   /**
    * Initialize this object's data from the input stream.  Presumably the
    * data has been written using a call to <code>sendSelf()</code> on
    * an object of the same type.
    * <p>
    * <b>Important:</b> see the note in the class description.
    * @param is The input stream to read from.
    * @return No return value.
    * @exception java.io.IOException if an error occurs while readiing from
    *                                the stream.
    */
   public abstract void receiveSelf(DataInputStream is) throws IOException;

   /**
    * Write this object's data to the output stream.  Presumably the
    * data will later by read using a call to <code>receiveSelf()</code> on
    * an object of the same type.
    * <p>
    * <b>Important:</b> see the note in the class description.
    * @param os The ouptput stream to write to.
    * @return No return value.
    * @exception java.io.IOException if an error occurs while writing to
    *                                the stream.
    */
   public abstract void sendSelf(DataOutputStream os) throws IOException;

   /**
    * Writes this object's data to a raw stream.  Presumably, the reader
    * has no knowledge of our data structures.
    * <p>
    * TODO: is this necessary anymore?  Is this used by anyone other
    * than DataFragment?
    * @param os The output stream to write to.
    * @return No return value.
    * @exception java.io.IOException if an error occurs while writing to
    *                                the stream.
    */
   public abstract void writeToRaw(OutputStream os) throws IOException;

}
