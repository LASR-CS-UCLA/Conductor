package FMG.Conductor.extensions.security.cert;

import java.io.*;
import java.net.*;
import java.util.*;
import java.security.*;

import FMG.Conductor.comm.NodeID;
import FMG.Conductor.extensions.security.util.Signer; 

/**
 * This MultiSigning class is used by a certificate server to keep
 * multiple signatures for each CertificateData instance. In detail, when a
 * certificate server can certify the public key of a node, it can sign the
 * information in serveral different ways, depending on the public key
 * algorithm and signing algorithm to use. 
 *
 * @author Jun Li (lijun@fmg.cs.ucla.edu)
 * @version $Revision: 1.3 $
 * @see CertificateData, SignToken;
 */
public class MultiSigning {
    /** The certificate data associated with this MultiSigning */
    private CertificateData certData;

    /**
     * The hashtable where the signatures are stored, with the sum of the
     * signing and public key algorithm name as the key
     */
    private Hashtable       sigs = new Hashtable();

    /**
     * Creates a new MultiSigning object.
     *
     * @param node                   the machine whose public key is being handled
     * @param authority              the certificate server
     * @param authorityForAuthority  the certificate server of the certificate server
     * @param pubkey                 the public key of the node in byte array
     * @param signTokens             a list of signtoken, each signtoken tells how to
     *                               sign the certificate data
     */
    public MultiSigning(String      node, 
                        String      authority,
                        String      authorityForAuthority,
                        byte[]      pubkey, 
                        Vector      signTokens) {

        int i=0;

        certData = CertificateData.make(node, authority, authorityForAuthority, pubkey);
        
        while ( i < signTokens.size() ) {
            SignToken  token   = (SignToken)(signTokens.elementAt(i++));
            String     signAlg = token.getSignAlg();
            String     pkeyAlg = token.getPkeyAlg();
            PrivateKey privKey = token.getPrivKey();
            byte[]     sig     = Signer.calcSig(certData, signAlg, privKey);
            sigs.put(signAlg+pkeyAlg, sig);
        }
    }

    /**
     * Generates a certificate knowing how to sign the certificate.
     *
     * @param howToSign the way to sign the certificate, in fact the sum
     *                  of the public key algorithm name and the signing
     *                  algorithm name
     * @return a certificate derived from this MultiSigning using the
     *         given signing method
     */
    //TODO: if sig is null.
    public Certificate genCert(String howToSign) {

        byte[] sig = (byte[])sigs.get(howToSign);
        /**
         *  if ( sig == null ) 
         *     System.out.println("not found");
         */

        return Certificate.make(certData, sig);
    }

    

}

