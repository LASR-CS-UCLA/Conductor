package FMG.Conductor.extensions.security.util;

import java.security.*;
import java.io.*;

import cryptix.util.core.*;
import cryptix.provider.elgamal.*;

import FMG.Conductor.util.*; 

/**
 * This class ElGamalKeySerializer handles reading ElGamal public or private key from a
 * stream, and writing ElGamal public or private key to a stream.
 *
 * @author Jun Li (lijun@fmg.cs.ucla.edu)
 * @version $Revision: 1.2 $
 */
public class ElGamalKeySerializer {


    /**
     * Reads an ElGamal private key from a stream.
     *
     * @param is   the stream to read the ElGamal private key from.
     * @return an ElGamal private key read from the stream.
     * @exception java.io.IOException if an error occurs while reading from
     *                                the stream.
     */
    static public PrivateKey readPrivKey(InputStream is) throws  IOException  {
        
        ReadableBytesInputStream ris = new ReadableBytesInputStream(is);
        
        // Read an ElGamal private key from stream
        BaseElGamalPrivateKey begp = 
            new BaseElGamalPrivateKey(BI.fromStream(is),
                                      BI.fromStream(is), 
                                      BI.fromStream(is), 
                                      BI.fromStream(is));
        return (PrivateKey)begp;
    }
    

    /**
     * Writes an ElGamal private key to a stream.
     *
     * @param os   the stream to write the ElGamal private key to
     * @param priv the private key to write to the stream
     * @return no return value
     * @exception java.io.IOException if an error occurs while writing to
     *                                the stream.
     */
    static public void writePrivKey(OutputStream os, PrivateKey priv) 
        throws  IOException{
        ReadableBytesOutputStream rbos = new ReadableBytesOutputStream(os);
        
        // Write an ElGamal private key to stream
        BaseElGamalPrivateKey begp = (BaseElGamalPrivateKey)priv;
        
        BI.toStream(begp.getP(),rbos);
        BI.toStream(begp.getG(),rbos);
        BI.toStream(begp.getX(),rbos);
        BI.toStream(begp.getY(),rbos);
        
    }
    
    /**
     * Reads an ElGamal public  key from a stream.
     *
     * @param is   the stream to read the ElGamal public key from.
     * @return an ElGamal public key read from the stream.
     * @exception java.io.IOException if an error occurs while reading from
     *                                the stream.
     */
    static public PublicKey readPubKey(InputStream is) 
        throws IOException {
        ReadableBytesInputStream rbis = new ReadableBytesInputStream(is);
        // Read an ElGamal public key from stream
        BaseElGamalPublicKey begpub = 
            new BaseElGamalPublicKey(BI.fromStream(rbis),
                                     BI.fromStream(rbis),
                                     BI.fromStream(rbis));
        return (PublicKey)begpub;
    }
    
    /**
     * Writes an ElGamal public key to a stream.
     *
     * @param os   the stream to write the ElGamal public key to
     * @param pub  the public key to write to the stream
     * @return no return value
     * @exception java.io.IOException if an error occurs while writing to
     *                                the stream.
     */
    static public void writePubKey(OutputStream os, PublicKey pub)  
        throws IOException{
        
        ReadableBytesOutputStream rbos = new ReadableBytesOutputStream(os);
        
        // Write an ElGamal public key to stream
        
        BaseElGamalPublicKey begpub = (BaseElGamalPublicKey)pub;
        BI.toStream(begpub.getP(), rbos);
        BI.toStream(begpub.getG(), rbos);
        BI.toStream(begpub.getY(), rbos);
        
    }
}
