package FMG.ConductorExt.security.cert;

import java.io.*;
import java.util.*;
import java.security.*;
import xjava.security.Cipher;

import FMG.Conductor.util.*;
import FMG.ConductorExt.security.util.KeySerializer;

/**
 * This SignToken class defines how to sign a certificate, particularly it
 * includes the name of the publick key algorithm, the name of the signing
 * algorithm, and the private key of the certificate server.
 *
 * @author Jun Li (lijun@fmg.cs.ucla.edu)
 * @version $Revision: 1.4 $
 *
 * @see MultiSigning
 */
public class SignToken {
    /** the default public key algorithm used to sign a certificate */
    private static final String  DEFAULT_PKEY_ALGO   = "RSA";

    /** the default signing algorithm used to sign a certificate */
    private static final String  DEFAULT_SIGN_ALGO   = "SHA-1/RSA/PKCS#1";

    /** the name of the public key algorithm name used to sign */
    String     pkeyAlgo;

    /** the name of the signing algorithm name used to sign */
    String     signAlgo;

    /** the private key used to sign */
    PrivateKey privKey;

    /**
     * Gets the name of the public key algorithm to sign a certificate
     *
     * @return the public key algorithm name
     */
    String getPkeyAlg() {
        return pkeyAlgo;
    }

    /**
     * Gets the name of the signing algorithm to sign a certificate
     *
     * @return the signing algorithm name
     */
    String getSignAlg() {
        return signAlgo;
    }

    /**
     * Gets the private key used to sign a certificate
     *
     * @return the private key used to sign
     */
    PrivateKey getPrivKey() {
        return privKey;
    }

    /**
     * Creates a SignToken.
     *
     * @param signMethod the string telling the signing algorithm name and
     *                   the public key algorithm name, separated by ":".
     * @param csPrivateKeys the hashtable of the certificate server
     *                      private keys, with the public key algorithm
     *                      name as the key
     */
    public SignToken(String signMethod, Hashtable csPrivateKeys) {
        int index = signMethod.indexOf(':');
        if ( index == -1 ) {
            System.err.println("ERROR of signing method from the property file");
            System.exit(1);
        }

        signAlgo = new String( signMethod.substring(0, index) );
        pkeyAlgo = new String( signMethod.substring(index+1)  );
        privKey  = (PrivateKey)csPrivateKeys.get(pkeyAlgo);
    }

    /*
    public SignToken(PrivateKey priv) {
        SignToken( DEFAULT_PKEY_ALGO, DEFAULT_SIGN_ALGO, priv);
    }

    public SignToken(String pkeyAlgo, String signAlgo, Privatekey priv) {
        this.pkeyAlgo = pkeyAlgo;
        this.signAlgo = signAlgo;
        this.privKey  = priv;
    }
    */
}


