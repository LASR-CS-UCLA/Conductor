package FMG.Conductor.dataflow.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;
import FMG.Conductor.dataflow.*;

/**
 * The SegmentAck object provides a cumulative acknolwedgement of segments
 * delivered in DataFragment objects.  This message is generated at the
 * receiving endpoint, travels against the flow, and is terminated at the 
 * sending endpoint.
 * <p>
 * This object is fully recyclable to prevent rapid re-creation of objects.
 *
 * @author Mark Yarvis
 * @version $Revision: 1.7 $
 * @see FMG.Conductor.dataflow.messages.DataFragment
 */

public class SegmentAck extends StreamElem implements Message {

   /** The recycler for this class of objects. */
   private static Recycler recycler = new Recycler(SegmentAck.class);

   /** The id number of the segment being acknowleged */
   public int segmentID;

   /** The id assigned to messages of this type. */
   private static int messageID = -1;

   /**
    * Register a prototype of this message class with BasicMessageInputStream
    * so that it can be read and written.
    * @return No return value.
    * @see FMG.Conductor.comm.BasicMessageInputStream
    */
   public static void registerSelf() {
      messageID = BasicMessageInputStream.
                        registerMessagePrototype((Message) recycler.getOne());
   }
   
   /**
    * Get the id that is assigned to messages of this type.
    * @return The id for this message type.
    */
   public int getMessageID() {
      return messageID;
   }

   /**
    * Read a message of this type from the input stream.  Presumably the
    * message was written using <code>sendSelf()</code>.  This method is
    * normally called on the prototype that was registered with
    * BasicMessageInputStream.
    * @param is The input stream to read from.
    * @return A new message of type SegmentAck that contains the data
    *         read from the stream.
    * @exception java.io.IOException if an error occurs while reading from the
    *                                stream.
    * @see FMG.Conductor.comm.BasicMessageInputStream
    */
   public Message readNewMessage(DataInputStream is) throws IOException {
      return SegmentAck.getNewMessage(is);
   }

   /**
    * Create a new (or recycled) SegmentAck object.
    * @param segmentID The ID of the segment we're acking.
    * @return A new (or recycled) SegmentAck object, initialized as specified.
    */
   public static SegmentAck getNewMessage(int segmentID) {
      SegmentAck m = (SegmentAck) recycler.getOne();
      m.segmentID = segmentID;
      return m;
   }

   /**
    * Read a message of this type from the input stream.  Presumably the
    * message was written using <code>sendSelf()</code>.
    * @param is The input stream to read from.
    * @return A new message of type SegmentAck that contains the data
    *         read from the stream.
    * @exception java.io.IOException if an error occurs while reading from the
    *                                stream.
    */
   public static SegmentAck getNewMessage(DataInputStream is) 
                                                      throws IOException {
      SegmentAck m = (SegmentAck) recycler.getOne();
      m.receiveSelf(is);
      return m;
   }

   /**
    * Initialize the data members of this object from the input steram.
    * Presumably the data was written using <code>sendSelf()</code>.
    * @param is The input stream to read from.
    * @return No return value.
    * @exception java.io.IOException if an error occurs while reading from the
    *                                stream.
    */
   public void receiveSelf(DataInputStream is) throws IOException {
//System.out.println("SegmentAck received at " + System.currentTimeMillis());
      segmentID = is.readInt();
   }

   /**
    * This is not a valid call for objects of this type.  A RuntimeException
    * will result.
    * @param is The input stream to read from.
    * @return No return value.
    */
   public void writeToRaw(OutputStream os) throws IOException {
      throw new RuntimeException("This souldn't happen!!!");
   }

   /**
    * Write the data members of this object to the output stream.
    * Presumably the data will be read using <code>receiveSelf()</code>.
    * @param os The output stream to write to.
    * @return No return value.
    * @exception java.io.IOException if an error occurs while writing to the
    *                                stream.
    */
   public void sendSelf(DataOutputStream os) throws IOException {
//System.out.println("SegmentAck sending at " + System.currentTimeMillis());
      os.writeInt(segmentID);
   }

   /**
    * Determine the direction of flow for this object.
    * @return The direction of flow for this object is always 
    *         <code>Direction.up</code>
    */
   public Direction flowDir() {
      return Direction.up;
   }

   /**
    * Is this object an event?
    * @return Always returns true.
    */
   public boolean isEvent() {
      return true;
   }

   /**
    * Cause the message to proceed along the datapath under its own control.
    * The direction of motion is alwasy up (against the stream).  If it comes
    * upon another SegmentAck, it will remove that message (since acks are
    * cumulative).  If it comes upon another upward moving object it will
    * stop and notify the adjacent object of its new neighbor.  If it comes
    * upon an object moving in some other direction, it will pass by that
    * object.  Motion stops at boundaries.
    * @return The net change in the number of DataFragment objects in the
    *         stream.
    */
   public int proceed() {
      StreamElem se = next(Direction.up);
      while (! se.isBoundary()) {
        if (se instanceof SegmentAck) {
           se.removeSelf();
           se.recycle();
//System.out.println("Did ack combination");
        } else {
           swap(Direction.up);
        }
        se = next(Direction.up);
      }
      return se.handleNewAdjacent(Direction.down, this);
   }

   /**
    * Handle a new object that lands adjacent to this one.  If the new object 
    * is in my direction of motion, just call <code>proceed()</code>.  
    * Otherwise, do nothing.
    * @param dir The position, relative to me, of the new object.
    * @param se A pointer to the new object.
    * @return The net change in the number of DataFragment objects in the
    *         stream.
    */
   public int handleNewAdjacent(Direction dir, StreamElem se) {
      if (dir.isUp()) {
         return proceed();
      } else {
         return 0;
      }
   }

   /**
    * Handle the case in which this object enters an area controlled by a
    * StreamAccessor.  Just call the StreamAccessor's method for handling
    * this object.
    * @param sa The StreamAccessor that this object just entered.
    * @return True iff this object still needs to be dealt with upon return.
    * @exception FMG.Conductor.dataflow.AsyncEventException
    *                     Can be thrown to alert the StreamAccessor (who is the
    *                     usual caller) that somethign unusual happened.
    */
   public boolean handleEntry(StreamAccessor sa) throws AsyncEventException {
//System.out.println("SegmentAck Entering " + sa + " at " + System.currentTimeMillis());
      return sa.handleEventEntry(this);
   }

   /**
    * Handle the case in which this object is about to exit a StreamAccessor.
    * Just call the StreamAccessor's method for handling exits of this object.
    * @param sa The StreamAccessor that this object is about to exit.
    * @return True iff the caller should care that the exit path is closed.
    */
   public boolean handleExit(StreamAccessor sa) {
//System.out.println("SegmentAck Exiting " + sa + " at " + System.currentTimeMillis());
      return sa.handleEventExit(this);
   }

   /**
    * Generate a human-meaningful representation of this object.  Use for
    * debugging purposes only.
    * @return A new string representing this object.
    */
   public String toString() {
      return "SegmentAck(" + segmentID + ")";
   }
}
