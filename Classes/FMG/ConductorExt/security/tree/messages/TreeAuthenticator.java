package FMG.Conductor.extensions.security.tree.messages;

import  java.io.*;
import  java.net.*;
import  java.util.*;
import  java.security.SecureRandom;

import  FMG.Conductor.comm.*;
import  FMG.Conductor.util.*;
import  FMG.Conductor.planning.messages.PlanningMessage;


import  FMG.Conductor.extensions.security.cert.*;
import  FMG.Conductor.extensions.security.tree.*;

/**
 * The TreeAuthenticator class implements the authenticator used by the
 * "tree" strategy. It passes necessary authentication information to
 * facilitate the authentication of the public key of the owner of the
 * authenticator. A TreeAuthenticator mainly includes the direction if
 * flows, the NodeID of the owner, the certificate certifying the node 
 * (the owner of the authenticator) by the associated certificate server,
 * and a random number.
 *
 * @author Jun Li (lijun@fmg.cs.ucla.edu)
 * @version $Revision: 1.1 $
 */ 

public class TreeAuthenticator extends PlanningMessage {
    /** Boolean indicating whether to cache certificates or not */
    private static boolean   certCacheEnabled = TreeSecurityBox.certificateCacheEnabled();

    /** The certificates useful for forming the TreeAuthenticator */
    private static Hashtable localCerts = new Hashtable();

    /** The recycler used for messages of this type */
    private static Recycler  recycler = new Recycler(TreeAuthenticator.class);

    /** The message id assigned to messages of this type */
    private static int       messageID = -1;

    /** The direction that this TreeAuthenticator flows */
    private Direction        direction;

    /** The NodeID of the owner of this TreeAuthenticator */
    private NodeID           node;

    /** The list of certificates certifying this node */
    private CertificateList  authCerts;

    /** The random number associated with this node in this session */
    private int              random;
    
    /**
     * Register a prototype of this message class with the BasicMessageInputStream.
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
     * This method returns a new (or recycled) TreeAuthenticator object 
     * initialized from the input stream.  Normally, this method is only 
     * called on the prorotype given to BasicMessageInputStream.
     * @param is The input stream to read the message's data from
     * @return a new object initialized from the data stream.
     * @exception java.io.IOException if an error occurs while reading from
     *                                the stream.
     * @see FMG.Conductor.comm.BasicMessageInputStream
     */
    public Message readNewMessage(DataInputStream is) throws IOException {
        return TreeAuthenticator.getNewMessage(is);
    }

    /**
     * Generate a new (or recycled) TreeAuthenticator message with the appropriate
     * data members initialized.
     *
     * @param connID The id of the connection for which we are planning.
     * @param dir    The direction that this message will flow
     * @param pkeyAlgo The public key algorithm to use
     * @param signAlgo The signing algorithm to use
     * @param cc  The certificate client to asks for certificates
     * @param random The random number associated with this  node during this planning
     * @return A new (or recycled) and initialized TreeAuthenticator message.
     */

    public static TreeAuthenticator getNewMessage(ConnID connID,
                                                  Direction dir,
                                                  String pkeyAlgo,
                                                  String signAlgo,
                                                  CertClient cc,
                                                  int random) {
        TreeAuthenticator m = (TreeAuthenticator) recycler.getOne();
        m.init(connID, dir, pkeyAlgo, signAlgo, cc, random);
        return m;
    }


   /**
    * This method returns a new (or recycled) TreeAuthenticator object 
    * initialized from the input stream.
    * @param is The input stream to read the message's data from
    * @return A new (or recycled) and initialized TreeAuthenticator message.
    * @exception java.io.IOException if an error occurs while reading from
    *                                the stream.
    */
    public static TreeAuthenticator getNewMessage(DataInputStream is) 
        throws IOException {
       TreeAuthenticator m = (TreeAuthenticator) recycler.getOne();
       m.receiveSelf(is);
       return m;
    }
    
    /**
     * Read the data elements of this object from the input stream.  Presumably
     * this information was generated by <code>sendSelf()</code>.
     * @param is The input stream to read the message's data from.
     * @return No return value.
     * @exception java.io.IOException if an error occurs while reading from 
     *                                the stream
     */
    public void receiveSelf(DataInputStream is) throws IOException {
      super.receiveSelf(is);

      direction   = Direction.readDir(is);

      node        = new NodeID(is);
      authCerts   = CertificateList.make(is);
      random      = is.readInt();
    }

    /**
     * Write the data elements of this object to an output stream.  Presumably
     * the information will be read by <code>receiveSelf()</code>.
     * @param os The output stream to write the message's data to.
     * @return No return value.
     * @exception java.io.IOException if an error occurs while writing to the
     *                                stream.
     */
    public void sendSelf(DataOutputStream os) throws IOException {
       super.sendSelf(os);

       direction.writeSelf(os);

       node.writeSelf(os);
       authCerts.writeSelf(os);
       os.writeInt(random);
    }

    /**
     * Gets the node associated with this TreeAuthenticator.
     *
     * @return the node associated with this TreeAuthenticator
     */
    public NodeID getNode() {
        return node;
    }

    /** Gets the certificates certifying the node associated with this TreeAuthenticator
     *
     * @return the enumeration of those certificates for the associated node
     */
    public CertificateList getAuthCerts() {
        return authCerts;
    }


    /** Gets the random number associated with the node during this
     *  planning session    
     *
     * @return the random number from this TreeAuthenticator
     */
    public int getRandom() {
        return random;
    }

    /**
     * Determine the direction of motion for this object.
     * @return returns <code>Direction.up</code> if towards the server;
     *                 <code>Direction.down</code> if towards the client.
     */
    public Direction flowDir() {
        return direction;
    }
    
    /**
     * Determine whether this object is understood by the Path object.
     * @return Always returns false.
     */
    public boolean handledByPath() {
        return false;
    }

    /**
     * Gets the string representation of this TreeAuthenticator
     * 
     * @return the string representation of this TreeAuthenticator
     */    
    public String toString() {
        return "TreeAuthenticator("+node+" WITH "+authCerts+" random="+random+")";
    }
    
    /**
     * Perform cleanup before allowing recycling to occur.  This method
     * is called by the Recycler. 
     * @return No return value.
     * @see FMG.Conductor.util.Recycler
     */
    public void recycling() {
        super.recycling();
	authCerts.recycle();
    }

    /**
     * This is for test purpose only 
     */
    public static final void main(String[] args) {
        if ( args.length != 1 ) {
            System.out.println("Usage:\n"+"java FMG.Conductor.extensions.security.tree.messages.TreeAuthenticator <certserver>");
            System.exit(1);
        }

        try {
            self_test(args[0]);
        } catch ( Exception e) {
            e.printStackTrace();

        }
    }

    /**
     * Initializes a TreeAuthenticator message.
     * <p>
     * It assigns the connection ID, the flow direction, the NodeID of the
     * node and its local certificate server. In particular, a certificate
     * for this node by the local certificate server will be retrieved, and
     * added to the list keeping the certificates for the node.
     *
     * @param connID  The id of the connection for which we are planning.
     * @param dir the direction that this TreeAuthenticator will flow
     * @param pkeyAlgo The public key algorithm to use
     * @param signAlgo The signing algorithm to use
     * @param certServer The NodeID of the certificate server
     * @param cc  The certificate client to asks for certificates
     * @param random The random number associated with this  node during this planning
     * @return no return value.
     */
    private void init(ConnID connID, 
                      Direction dir, 
                      String pkeyAlgo,
                      String signAlgo, 
                      CertClient cc,
                      int random) {
	initMessage(connID);
	this.direction   = dir;
	this.node        = NodeID.getNewLocalID();
	this.random      = random;
	this.authCerts   = deriveAuthCerts(cc, pkeyAlgo, signAlgo);
    }

    private CertificateList deriveAuthCerts(CertClient cc, 
					    String pkeyAlgo,
					    String signAlgo) {
	
	CertificateList list = CertificateList.create();

	Certificate cert = getLocalCertificate(this.node, pkeyAlgo, signAlgo);
	if ( cert == null ) {
	    cert = getRemoteCertificate(this.node, cc, pkeyAlgo, signAlgo);
	    addLocalCert(cert, pkeyAlgo, signAlgo);
	}

	if ( cert == null )
	    throw new RuntimeException("No Certificate Returned From Authority");

	list.addCertificate(cert);

	NodeID      parent = cert.getAuthorityForAuthority();
	while ( parent != null ) {
	    cert = obtainCertificate(cert.getAuthority(), parent, pkeyAlgo, signAlgo);
	    if ( cert == null )
		throw new RuntimeException("No Certificate Returned From Authority");

	    list.addCertificate(cert);
	    parent =  cert.getAuthorityForAuthority();
	}

	return list;
    }

    private Certificate obtainCertificate(NodeID principal,
					  NodeID parent,
					  String pkeyAlgo,
					  String signAlgo) {

	CertClient  client;

	// For each principal, there is only one certificate in the cache at most;
	Certificate cert = getLocalCertificate(principal, pkeyAlgo, signAlgo);

	if ( cert != null ) {
	    return cert;
	}
	    
	client = new CertClient(parent);
	cert   = getRemoteCertificate(principal, client, pkeyAlgo, signAlgo);
	client.done();

	addLocalCert(cert, pkeyAlgo, signAlgo);

	return cert;
    }

    private Certificate getRemoteCertificate(NodeID who, 
					     CertClient cc, 
					     String pkeyAlgo, 
					     String signAlgo) {
	try {
	    CertRequest req = CertRequest.make(who, pkeyAlgo,signAlgo);
	    return cc.getCertificate(req);
	} catch (IOException e) {
	    throw new RuntimeException("TreeAuthenticator: Certificate I/O Error" + e);
	}
    }
    
    synchronized private static Certificate getLocalCertificate(NodeID principal,
								String pkeyAlgo,
								String signAlgo) {
	
	String          format = new String(pkeyAlgo+signAlgo);
	CertificateList list   = (CertificateList)localCerts.get(format);
	Certificate     cert   = null;

	if ( list != null )
	    cert = list.findCertForNode(principal);

	return cert;
    }

    synchronized private static void addLocalCert(Certificate cert,
						  String pkeyAlgo,
						  String signAlgo) {
	String          format; 
	CertificateList list; 

	/*
	 * By not adding any certificates at all, cache is useless. This
	 * way the cache is diabled. All other code unchanged.
	 */
	if ( ! certCacheEnabled ) 
	    return;

	/*
	 *  Assuming a conductor node can not be its own certificate server;
	 *  Otherwise, the cache may contain two certificates with same principal,
	 *  A(conductor) by A(CS), and A(CS) by B(next level CS).
	 */
	if ( getLocalCertificate(cert.getNode(), pkeyAlgo, signAlgo) != null )
	    throw new RuntimeException("Warning: certificate cache already contains the certificate to add");
	
	format = new String(pkeyAlgo+signAlgo);
	list   = (CertificateList)localCerts.get(format);
	
	if ( list == null ) {
	    list = CertificateList.create();
	    localCerts.put(format, list);
	}
	list.addCertificate(cert);
    }


    /**
     * Self-tests procedure
     *
     * @param serverName the name of the certificate server
     * @return no return value
     */
    private static void self_test(String serverName) {

        InetAddress serverAddr = null;
        CertClient  certClient;
        int rand = (new SecureRandom()).nextInt();

        try {
            serverAddr = InetAddress.getByName(serverName);
        } catch ( UnknownHostException e ) {
            System.err.println("Unknown cert server address");
            System.exit(1);
        }

        certClient = new CertClient(new NodeID(serverAddr));

        TreeAuthenticator auth = 
            TreeAuthenticator.getNewMessage(new ConnID(),
                                             Direction.up,
                                             "RSA",
                                             "SHA-1/RSA/PKCS#1",
                                             certClient,
                                             rand);
        System.out.println("auth is " + auth );
    }                                        
                                                                   
}
