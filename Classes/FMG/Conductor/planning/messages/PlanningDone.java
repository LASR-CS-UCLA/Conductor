package FMG.Conductor.planning.messages;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;

/**
 * The PlanningDone message is sent along the planning path after all 
 * PlanningInfo messages have been sent.  No additional data is included
 * in this message.
 * <p>
 * This message requests a dynamically assigned message id from the
 * BasicMessageInputStream at startup time.
 * <p>
 * The PlanningDone object is fully recyclable.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.9 $
 *
 * @see FMG.Conductor.comm.BasicMessageInputStream
 */

public class PlanningDone extends PlanningMessage {

   /** The recycler used for messages of this type */
   private static Recycler recycler = new Recycler(PlanningDone.class);

   /** The message id assigned to messages of this type */
   private static int messageID = -1;
   
   /**
    * Register a prototype of this message class with the
    * BasicMessageInputStream.
    * @return No return value.
    * @see FMG.Conductor.comm.BasicMessageInputStream
    */
   public static void registerSelf() {
      messageID = BasicMessageInputStream.
                        registerMessagePrototype((Message) recycler.getOne());
   }
   
   /**
    * This method returns the message id that was assigned to messages of this
    * type by BasicMessageInputStream.
    * @return The message id for this type of message.
    * @see FMG.Conductor.comm.BasicMessageInputStream
    */
   public int getMessageID() {
      return messageID;
   }

   /**
    * This method returns a new (or recycled) PlanningDone object initialized
    * from the input stream.  Normally, this method is only called on the
    * prorotype given to BasicMessageInputStream.
    * @param is The input stream to read the message's data from
    * @return a new object initialized from the data stream.
    * @exception java.io.IOException if an error occurs while reading from
    *                                the stream.
    * @see FMG.Conductor.comm.BasicMessageInputStream
    */
   public Message readNewMessage(DataInputStream is) throws IOException {
      return PlanningDone.getNewMessage(is);
   }
   
   /**
    * Generate a new (or recycled) PlanningDone message with the appropriate
    * data members initialized.
    * @param connID The id of the connection for which we are planning.
    * @return A new (or recycled) and initialized PlanningDone message.
    */
   public static PlanningDone getNewMessage(ConnID connID) {
      PlanningDone m = (PlanningDone) recycler.getOne();
      m.initMessage(connID);
      return m;
   }

   /**
    * This method returns a new (or recycled) PlanningDone object initialized
    * from the input stream.
    * @param is The input stream to read the message's data from
    * @return A new (or recycled) and initialized PlanningDone message.
    * @exception java.io.IOException if an error occurs while reading from
    *                                the stream.
    */
   public static PlanningDone getNewMessage(DataInputStream is) 
                                                       throws IOException {
      PlanningDone m = (PlanningDone) recycler.getOne();
      m.receiveSelf(is);
      return m;
   }

   /** 
    * Determine the direction of motion for this object.
    * @return Always returns <code>Direction.down</code>    
    */
   public Direction flowDir() { 
      return Direction.up; 
   }  
   
   /**
    * Determine whether this object is understood by the Path object.
    * @return Always returns true.
    */
   public boolean handledByPath() {
      return true;
   }

}
