package FMG.ConductorExt.security.messages;

import java.io.*;
import java.security.*;
import xjava.security.Cipher;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;


/**
 * This PlanningInfoSignInfo class is a message containing the signature
 * for a PlanningInfo message.
 *
 * @author Jun Li (lijun@fmg.cs.ucla.edu)
 * @version $Revision: 1.3 $
 */

public class PlanningInfoSignInfo extends SignInfo {

    /** The recycler used for messages of this type */
    private static Recycler recycler = new Recycler(PlanningInfoSignInfo.class);

    /** The message id assigned to messages of this type */
    private static int      messageID = -1;

    /**
     * Register a prototype of this message class with the BasicMessageInputStream.
     * @return No return value.
     * @see FMG.Conductor.comm.BasicMessageInputStream
     */
     public static void registerSelf() {
        messageID =
            BasicMessageInputStream.registerMessagePrototype((Message)
                                                             recycler.getOne());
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
     * This method returns a new (or recycled) PlanningInfoSignInfo object 
     * initialized from the input stream.  Normally, this method is only 
     * called on the prorotype given to BasicMessageInputStream.
     * @param is The input stream to read the message's data from
     * @return a new object initialized from the data stream.
     * @exception java.io.IOException if an error occurs while reading from
     *                                the stream.
     * @see FMG.Conductor.comm.BasicMessageInputStream
     */
    public Message readNewMessage(DataInputStream is) throws IOException {
        return getNewMessage(is);
    }
    
    /**
     * Generate a new (or recycled) PlanningInfoSignInfo message with the appropriate
     * data members initialized.
     *
     * @param connID  The id of the connection for which we are planning.
     * @param dir     The direction that this message will flow
     * @param o       The object to be signed
     * @param sigName The name of the signing algorithm
     * @param sk      The private key used to sign
     * @return A new (or recycled) and initialized PlanningInfoSignInfo message.
     */
    public static PlanningInfoSignInfo getNewMessage(ConnID connID, 
						     Direction dir,
						     Object o, 
						     String sigName,
						     PrivateKey sk ) {
        PlanningInfoSignInfo m = (PlanningInfoSignInfo)recycler.getOne();
        m.init(connID, dir, o, sigName, sk);
        return m;
    }

   /**
    * This method returns a new (or recycled) PlanningInfoSignInfo object 
    * initialized from the input stream.
    * @param is The input stream to read the message's data from
    * @return A new (or recycled) and initialized PlanningInfoSignInfo message.
    * @exception java.io.IOException if an error occurs while reading from
    *                                the stream.
    */
    public static PlanningInfoSignInfo getNewMessage(DataInputStream is) throws IOException {
        PlanningInfoSignInfo m = (PlanningInfoSignInfo) recycler.getOne();
        m.receiveSelf(is);
        return m;
    }
    
    /**
     * Gets the string representation of this PlanningInfoSignInfo
     * 
     * @return the string representation of this PlanningInfoSignInfo
     */    
    public String toString() {
        return "PlanningInfoSignInfo["+sig.length+"|"+Debug.printableString(sig, 0, sig.length-1)+"]";
    }
}
