package FMG.Conductor.extensions.security.chain;

import java.util.*;
import java.net.*;
import java.security.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;

import FMG.Conductor.extensions.security.util.*;
import FMG.Conductor.extensions.security.messages.*;
import FMG.Conductor.extensions.security.cert.*;
import FMG.Conductor.extensions.security.cert.Certificate;
import FMG.Conductor.extensions.security.chain.messages.ChainAuthenticator;

/**
 * The MasterAuthenticator is the place where the public keys are
 * authenticated.
 * <p>
 * There are two situations: one is for the planner to verify the public keys
 * of other conductors; the other is for a conductor to verify the public
 * key of the planner in the reverse direction.
 * <p> 
 * Each node whose public key needs verification has its own authenticator
 * collected within the MasterAuthenticator object. 
 * <p>
 * When a "chain" strategy is to be enforced, a chain of certificates has
 * to be formed to verify the public key of a conductor. In a chain, the
 * first certificate certifies the public key of this conductor, and every
 * following certificate certifies the public key of the certificate server
 * in the preceding certificate. The certificate server of the last
 * certificate is the local certificate server associated with the local
 * conductor.
 * <p>
 * After a MasterAuthenticator collects all the necessary authenticators,
 * the public keys will be verified. The verified public keys will be
 * maintained for later usage.
 *
 * @author Jun Li (lijun@fmg.cs.ucla.edu)
 * @version $Revision: 1.5 $
 */
public class MasterAuthenticator {
    
    public class VerifiedUnit {
        PublicKey pkey;
        int random;
        VerifiedUnit(PublicKey pkey, int random) {
            this.pkey = pkey;
            this.random = random;
        }
    }

    /** The boolean whether to check the status of a certificate for verification*/
    private static final boolean checkCertStatus = true;

    /** The ChainSecurityBox object with which this MasterAuthenticator is associated */
    private ChainSecurityBox sbox;

    /** Collected authenticators */
    private Vector           authList           = new Vector();          

    /** Gathered certs from all authenticators */
    private CertificateList  gatheredCerts      = new CertificateList();

    /** Those public keys that are verified, and corresponding random number */
    private Hashtable        verifiedPubkeyPool = new Hashtable();

    /** Indicateing whether the public key verification has been done */
    private boolean          doneVerification   = false;
    
    /** Create a new MasterAuthenticator associated with a ChainSecurityBox */
    public MasterAuthenticator(ChainSecurityBox sbox) {
        this.sbox = sbox;
    }

    /**
     * Update this MasterAuthenticator by adding a new authenticator.
     * Two things: add the authenticator itself; 
     *             add the certificates for the certificate server of 
     *             the owner of the authenticator.
     * 
     * @param auth A received ChainAuthenticator of other conductor
     * @return No return value
     */
    public void update(ChainAuthenticator auth) {
        addAuthenticator(auth);
        addCertificates(auth.getServerCerts());
    }

    /**
     * Gets the public key of a specific conductor.
     * The verified public keys are all kept in the hashtable
     * <code>verifiedPubkeyPool</code>. If the verification is not done yet,
     * the public key verification procedure will be started.
     *
     * @param node The conductor node whose verified public key to be returned   
     * @return the public key of the conductor node
     */
    public PublicKey getVerifiedPublicKey(NodeID node) {
        if ( ! doneVerification ) 
            generateVerifiedPubkeys();

        VerifiedUnit vu = (VerifiedUnit) verifiedPubkeyPool.get(node);
        if ( vu==null)
            return null;      // No verified public key is found
        return vu.pkey;
    }

    /**
     * Gets the KeyDistro message intended for a specific node
     *
     * @param node   the KeyDistro message to send to
     * @param label  the key label
     * @param skey   the byte array of the secret key to be distributed
     * @param connID the identification of this connection
     * @return the KeyDistro message with a specific node as the
     *         recipient. If the node does not have the verified public key,
     *         null is returned.
     */
    public KeyDistro getKeyDistro(NodeID node, String label, byte[] skey, ConnID connID) {
        if ( Debug.level > Debug.SECURITY ) {
            Debug.print("[secbox] getKeyDistro("+node+","+label+",");
            Debug.print("["+skey.length+"|"+Debug.printableString(skey, 0, skey.length-1));
            Debug.println("],"+connID+")");
        }

        KeyDistro kd;

        /* The public key of the node */
        PublicKey pk       = getVerifiedPublicKey(node);

        /*
         * The random number is to prevent the replay attack. Otherwise,
         * an attacker can replay a KeyDistro from previous time to cause
         * different key distributed which the attacker knows from
         * previous session.
         */
        int       rand     = getNodeRandom(node);

        if ( pk == null ) {
            /* 
             * No KeyDistro can be formed if the node has no verified public key. 
             * TODO: one node can get KeyDistro generated but his peer can not.
             */
            if ( Debug.level > Debug.SECURITY ) {
                Debug.println("[secbox] No public key verified for node "+node);
            }
            return null;   
        }
  
        return KeyDistro.getNewMessage(connID, node, NodeID.getNewLocalID(),
                                       rand, skey, label,
                                       sbox.getCipherAlgo(), pk);
    }



    /*
     * private functions
     */


    /**
     * Add an authenticator into this MasterAuthenticator.
     *
     * @param auth the ChainAuthenticator to be added
     * @return no return value
     */
    private void addAuthenticator(ChainAuthenticator auth) {
        if ( auth != null )
            authList.addElement(auth);
        // TODO : duplicate checking
    }
    
    /*
     *  Methods of adding more certificate to repository
     */
    
    /**
     * Add a certificate into the repository of gathered certificates
     *
     * @param cert the certificate to be added
     * @return no return value
     */
    private void addCertificate(Certificate cert) {
        gatheredCerts.addCertificate(cert);
    }

    /**
     * Add multiple certificates into the repository of gathered certificates
     *
     * @param certs the certificates to be added
     * @return no return value
     */
    private void addCertificates(Enumeration certs) {
        while (certs.hasMoreElements()) {
            gatheredCerts.addCertificate((Certificate) certs.nextElement());
        }
    }

    /**
     * Add a list of certificates into the repository of gathered certificates
     *
     * @param certs the list of certificates to be added
     * @return no return value
     */
    private void addCertificates(CertificateList certs) {
        addCertificates(certs.getAll());
    }


    /**
     * Generates and store those verified public keys (and corresponding
     * random numbers.
     * <p>
     * Looping through each authenticator received so far, if a chain of
     * certificates can be formed, the first certificate in the chain is
     * authentic. Then the public key and random number of the node in
     * question is stored based on this certificate.
     * <p>
     * At a planner node, this function generates a pool of verified public
     * keys; and at a non-planner node, it generates the verified public
     * key of the planner which does the key distribution.
     *
     * @return no return value.
     */
    private  void generateVerifiedPubkeys() {
        for (int i=0; i<authList.size(); i++) {
            ChainAuthenticator auth = (ChainAuthenticator)authList.elementAt(i);

            if ( Debug.level > Debug.SECURITY) 
                Debug.println("[secbox] "+auth + " is being processed");            

            Certificate cert = getAuthenticCertificate(auth);

            if (cert != null) {
                NodeID    node;
		try {
		    node = new NodeID(InetAddress.getByName(cert.getNode()));
		} catch ( UnknownHostException e ) {
		    throw new RuntimeException("Unknow node from cert "+cert);
		}

                PublicKey pk   = KeySerializer.toPubKey(cert.getPubKey(), 
							sbox.getPubKeyAlgo());
                int       rand = auth.getRandom();

                addVerifiedPubkey(node, pk, rand);
                if ( Debug.level > Debug.SECURITY) 
                    Debug.println("[secbox] pub key for "+node+" is authenticated and added");
            }
            auth.recycle();
        }

        /* Now the whole verification procedure is finished */
        doneVerification = true;
    }

    /**
     * Gets the authentic certificate with respect to a ChainAuthenticator.
     * <p>
     * The authenticator owner must be trusted at first. Then, looping
     * through the certificates for the owner signed by different
     * certificate servers, if one of them can be verified as authentic,
     * this certificate is returned; otherwise, this authenticator can not
     * be verified as an authentic authentictor.
     * 
     * @param auth the ChainAuthenticator to be checked
     * @return the authentic certificate if it exists; null otherwise
     */
    private Certificate getAuthenticCertificate(ChainAuthenticator auth) {
        /* don't bother if we don't trust this host */
        if (!ChainSecurityBox.trusted(auth.getNode())) {
            if ( Debug.level > Debug.SECURITY) 
                Debug.println("[secbox] "+auth.getNode()+"not trusted");
            return null;
        }
        
        Enumeration certs = auth.getNodeCerts();
        while (certs.hasMoreElements()) {
            Certificate c = (Certificate) certs.nextElement();

	    if ( Debug.level > Debug.SECURITY) 
		Debug.println("[secbox] Verifying node cert "+c);
	    
	    if (verifyCertificate(c)) {
                return c;
            }
        }
        return null;
    }
    
    /** 
     * Verifies a certificate.
     * <p> 
     * If the certificate is signed by local certificate server, then
     * it is one-step verification. Otherwise, the public key of the
     * certificate server of this certificate has to be verified first,
     * which is done if at least one of the certificates of the server can
     * be verified using the same procedure recursively.
     *
     * <p> This is a recursive function.
     *
     * @param cert the certificate to be verified
     * @return <code>true</code> if the certificate is verified as
     *         authentic; <code>false</code> otherwise.
     */
    private boolean verifyCertificate(Certificate cert) {

        if ( Debug.level > Debug.SECURITY) 
            Debug.println("[secbox] Verifying "+cert);

        if (! ChainSecurityBox.trusted(cert.getNode())) {
            if ( Debug.level > Debug.SECURITY) 
                Debug.println("[secbox] "+cert.getNode()+" not trusted");
            return false;
        }
        
        try { 
            // The address of the local certificate server
            String    localCS   = ChainSecurityBox.getCertServer();
            // the public key of the local certificate server
            PublicKey localCSKey= sbox.getCertServerPublicKey();
            
            if (cert.getAuthority().equals(localCS)) {
                if ( Debug.level > Debug.SECURITY )
                    Debug.println("[secbox] Local certificate server");

                boolean res = cert.verify(sbox.getSignAlgo(), localCSKey, checkCertStatus);

                if ( Debug.level > Debug.SECURITY )
                    Debug.println("[secbox] Verification: " + res);

                return res;
            } else {
                Enumeration list = 
                    gatheredCerts.findCertsForNode(cert.getAuthority());
                while (list.hasMoreElements()) {
                    Certificate authCert = (Certificate) list.nextElement();
                    if (verifyCertificate(authCert)) {
                        // Get the public key contained in var[authCert]
                        PublicKey pk =
                            KeySerializer.toPubKey(authCert.getPubKey(), 
                                                   sbox.getPubKeyAlgo());
                        if ( cert.verify(sbox.getSignAlgo(), pk, checkCertStatus) ) 
                            return true;
                    }
                }
                return false;
            }
        } catch ( Exception e ) {
            System.err.println("MasterAuthenticator.verifyCertificate()" +
                               "[" + e + "]");
            System.exit(1);
            return false;
        }
    }


    /**
     * Adds a verified public key into the pool for authentic public keys,
     * together with the random number.
     *
     * @param node the node whose public key is verified and being added   
     * @param pkey the verified public key of the specific node
     * @param rand the random number associated with the specific node
     * @return no return value.
     */
    private void addVerifiedPubkey(NodeID node, PublicKey pkey, int rand){
        VerifiedUnit vu = new VerifiedUnit(pkey, rand);
        verifiedPubkeyPool.put(node, vu);
    }
    
    /**
     * Gets the random number associated with a specific node.
     * 
     * @param node the node whose random number is to be determined
     * @return the random number associated with the node if it exists;
     *         -1 is non-existing.
     */
    private int getNodeRandom(NodeID node) {
        VerifiedUnit vu = (VerifiedUnit) verifiedPubkeyPool.get(node);
        if ( vu == null)
            return -1;  // A random number is >=0. -1 means non-existence.
        return vu.random;
    }
    
    
    
}


