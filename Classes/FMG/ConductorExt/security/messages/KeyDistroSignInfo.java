package FMG.ConductorExt.security.messages;

import java.io.*;
import java.security.*;
import xjava.security.Cipher;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;


/**
 * This KeyDistroSignInfo class is a message containing the signature
 * for a KeyDistro message.
 *
 * @author Jun Li (lijun@fmg.cs.ucla.edu)
 * @version $Revision: 1.3 $
 */

public class KeyDistroSignInfo extends SignInfo {

    /** The recycler used for messages of this type */
    private static Recycler recycler = new Recycler(KeyDistroSignInfo.class);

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
     * This method returns a new (or recycled) KeyDistroSignInfo object 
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
     * Generate a new (or recycled) KeyDistroSignInfo message with the appropriate
     * data members initialized.
     *
     * @param connID  The id of the connection for which we are planning.
     * @param dir     The direction that this message will flow
     * @param o       The object to be signed
     * @param sigName The name of the signing algorithm
     * @param sk      The private key used to sign
     * @return A new (or recycled) and initialized KeyDistroSignInfo message.
     */
    public static KeyDistroSignInfo getNewMessage(ConnID connID, 
						  Direction dir,
						  Object o, 
						  String sigName,
						  PrivateKey sk ) {
        KeyDistroSignInfo m = (KeyDistroSignInfo)recycler.getOne();
        m.init(connID, dir, o, sigName, sk);
        return m;
    }

   /**
    * This method returns a new (or recycled) KeyDistroSignInfo object 
    * initialized from the input stream.
    * @param is The input stream to read the message's data from
    * @return A new (or recycled) and initialized KeyDistroSignInfo message.
    * @exception java.io.IOException if an error occurs while reading from
    *                                the stream.
    */
    public static KeyDistroSignInfo getNewMessage(DataInputStream is) throws IOException {
        KeyDistroSignInfo m = (KeyDistroSignInfo) recycler.getOne();
        m.receiveSelf(is);
        return m;
    }
    
    /**
     * Gets the string representation of this KeyDistroSignInfo
     * 
     * @return the string representation of this KeyDistroSignInfo
     */    
    public String toString() {
        return "KeyDistroSignInfo["+sig.length+"|"+Debug.printableString(sig, 0, sig.length-1)+"]";
    }
}
