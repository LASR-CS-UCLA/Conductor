package FMG.ConductorExt.security.util;

import java.security.*;
import xjava.security.Cipher;
import java.io.*;

import cryptix.util.core.*;
import cryptix.provider.rsa.*;

import FMG.Conductor.util.*; 

/**
 * This class RSAKeySerializer handles reading RSA public or private key from a
 * stream, and writing RSA public or private key to a stream.
 *
 * @author Jun Li (lijun@fmg.cs.ucla.edu)
 * @version $Revision: 1.5 $
 */
public class RSAKeySerializer {

    /**
     * Reads an RSA private key from a stream.
     *
     * @param is   the stream to read the RSA private key from.
     * @return an RSA private key read from the stream.
     * @exception java.io.IOException if an error occurs while reading from
     *                                the stream.
     */
    static public PrivateKey readPrivKey(InputStream is) throws IOException  {
        
        ReadableBytesInputStream ris = new ReadableBytesInputStream(is);
        RawRSAPrivateKey rrp = new RawRSAPrivateKey(ris);
        return (PrivateKey)rrp;
    }

    /**
     * Writes an RSA private key to a stream.
     *
     * @param os   the stream to write the RSA private key to
     * @param priv the private key to write to the stream
     * @return no return value
     * @exception java.io.IOException if an error occurs while writing to
     *                                the stream.
     */
    static public void writePrivKey(OutputStream os, PrivateKey priv) 
        throws  IOException{
        
        ReadableBytesOutputStream rbos = new ReadableBytesOutputStream(os);
        
        // Write a RSA private key to stream
        RawRSAPrivateKey rrp = (RawRSAPrivateKey)priv;
        BI.toStream(rrp.getExponent(), rbos);
        BI.toStream(rrp.getP(), rbos);
        BI.toStream(rrp.getQ(), rbos);
        BI.toStream(rrp.getInverseOfQModP(), rbos);
    }

    /**
     * Reads an RSA public  key from a stream.
     *
     * @param is   the stream to read the RSA public key from.
     * @return an RSA public key read from the stream.
     * @exception java.io.IOException if an error occurs while reading from
     *                                the stream.
     */
    static public PublicKey readPubKey(InputStream is) 
        throws IOException {

        ReadableBytesInputStream rbis = new ReadableBytesInputStream(is);
        // Read a RSA public key from stream
        RawRSAPublicKey rrpub = new RawRSAPublicKey(rbis);
        return (PublicKey)rrpub;
    }

    /**
     * Writes an RSA public key to a stream.
     *
     * @param os   the stream to write the RSA public key to
     * @param pub  the public key to write to the stream
     * @return no return value
     * @exception java.io.IOException if an error occurs while writing to
     *                                the stream.
     */
    static public void writePubKey(OutputStream os, PublicKey pub)  
        throws IOException{

        ReadableBytesOutputStream rbos = new ReadableBytesOutputStream(os);
        // Write a RSA public key to stream
        RawRSAPublicKey rrpub = (RawRSAPublicKey)pub;
        BI.toStream(rrpub.getExponent(), rbos);
        BI.toStream(rrpub.getModulus(), rbos);
    }

    /**
     * Gets an RSA public key represented by a byte array.
     *
     * @param buf  the byte array to convert to an RSA public key
     * @return the RSA public key represented by the byte array
     */
    public static PublicKey getPubKey(byte[] buf)
	throws IOException {

	ByteArrayInputStream bais = new ByteArrayInputStream(buf);
	RawRSAPublicKey     rrpub = new RawRSAPublicKey(bais);

        return (PublicKey)rrpub;
    }

     
    /**
     * Converts an RSA public key to its byte array form.
     *
     * @param pub the RSA public key to convert.
     *
     * @return the buffer holds the bytes converted from the public key.
     */
    public static byte[] pubKeyBytes(PublicKey pub) 
	throws IOException {

	RawRSAPublicKey rrpub = (RawRSAPublicKey)pub;

	ByteArrayOutputStream baos = new ByteArrayOutputStream();
	DataOutputStream dos = new DataOutputStream(baos);

	baos.reset();

        BI.toStream(rrpub.getExponent(), dos);
        BI.toStream(rrpub.getModulus(),  dos);

	dos.flush();

	return baos.toByteArray();
    }


}
