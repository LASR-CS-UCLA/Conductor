package FMG.Conductor.extensions.security.chain.messages;

import  java.io.*;
import  java.net.*;
import  java.util.*;
import  java.security.SecureRandom;

import  FMG.Conductor.comm.*;
import  FMG.Conductor.util.*;
import  FMG.Conductor.planning.messages.PlanningMessage;


import  FMG.Conductor.extensions.security.cert.*;
import  FMG.Conductor.extensions.security.chain.*;

/**
 * The ChainAuthenticator class implements the authenticator used by the
 * "chain" strategy. It passes necessary authentication information to
 * facilitate the authentication of the public key of the owner of the
 * authenticator. A ChainAuthenticator mainly includes the direction if
 * flows, the NodeID of the owner and the local certificate server, the
 * certificates certifying the node (the owner of the authenticator) and the
 * certificates in a separate list certifying the local certificate server.
 *
 * @author Jun Li (lijun@fmg.cs.ucla.edu)
 * @version $Revision: 1.3 $
 */ 

public class ChainAuthenticator extends PlanningMessage {

    /** The recycler used for messages of this type */
    private static Recycler  recycler = new Recycler(ChainAuthenticator.class);

    /** The message id assigned to messages of this type */
    private static int       messageID = -1;

    /** The direction that this ChainAuthenticator flows */
    private Direction        direction;

    /** The NodeID of the owner of this ChainAuthenticator */
    private NodeID           node;

    /** The NodeID of the local certificate server */
    private NodeID           certServer;

    /** The list of certificates certifying this node */
    private CertificateList  nodeCerts;

    /** The list of certificates certifying the local certificate server */
    private CertificateList  serverCerts;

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
     * This method returns a new (or recycled) ChainAuthenticator object 
     * initialized from the input stream.  Normally, this method is only 
     * called on the prorotype given to BasicMessageInputStream.
     * @param is The input stream to read the message's data from
     * @return a new object initialized from the data stream.
     * @exception java.io.IOException if an error occurs while reading from
     *                                the stream.
     * @see FMG.Conductor.comm.BasicMessageInputStream
     */
    public Message readNewMessage(DataInputStream is) throws IOException {
        return ChainAuthenticator.getNewMessage(is);
    }

    /**
     * Generate a new (or recycled) ChainAuthenticator message with the appropriate
     * data members initialized.
     *
     * @param connID The id of the connection for which we are planning.
     * @param dir    The direction that this message will flow
     * @param pkeyAlgo The public key algorithm to use
     * @param signAlgo The signing algorithm to use
     * @param certServer The NodeID of the certificate server
     * @param cc  The certificate client to asks for certificates
     * @param random The random number associated with this  node during this planning
     * @return A new (or recycled) and initialized ChainAuthenticator message.
     */

    public static ChainAuthenticator getNewMessage(ConnID connID,
                                                   Direction dir,
                                                   String pkeyAlgo,
                                                   String signAlgo,
                                                   NodeID certServer,
                                                   CertClient cc,
                                                   int random) {
        ChainAuthenticator m = (ChainAuthenticator) recycler.getOne();
        m.init(connID, dir, pkeyAlgo, signAlgo, certServer, cc, random);
        return m;
    }


   /**
    * This method returns a new (or recycled) ChainAuthenticator object 
    * initialized from the input stream.
    * @param is The input stream to read the message's data from
    * @return A new (or recycled) and initialized ChainAuthenticator message.
    * @exception java.io.IOException if an error occurs while reading from
    *                                the stream.
    */
    public static ChainAuthenticator getNewMessage(DataInputStream is) 
        throws IOException {
       ChainAuthenticator m = (ChainAuthenticator) recycler.getOne();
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
      certServer  = new NodeID(is);
      nodeCerts   = CertificateList.make(is);
      serverCerts = CertificateList.make(is);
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
       certServer.writeSelf(os);
       nodeCerts.writeSelf(os);
       serverCerts.writeSelf(os);
       os.writeInt(random);
    }

    /**
     * Update this ChainAuthenticator by trying to add a certificate for the
     * node and the certificate server associated with this ChainAuthenticator,
     * respectively.
     *
     * @param cc the certificate client used to retrieve certificates from
     *           the local certificate server of current node
     * @param pkeyAlgo the public key algorithm used for certificate retrieval
     * @param signAlgo the signing algorithm used for certificate retrieval
     */
    public void updateSelf(CertClient cc, String pkeyAlgo, String signAlgo) {
        /*
         * If the local certificate server is same as the certificate
         * server associated with one of the certificates in the
	 * var[nodeCerts], it means this certificate server already
	 * contributed its certificate, for both the node and the
	 * certificate server of this ChainAuthenticator, so simply return;
         */
        if (nodeCerts.containsCertServer(ChainSecurityBox.getCertServer()))
            return;

        // Add more certificates for the owner and its associated cert server
        try {
            addNodeCert(cc.getCertificate(certReq(node, pkeyAlgo, signAlgo)));
            addServerCert(cc.getCertificate(certReq(certServer, pkeyAlgo, signAlgo)));
        } catch (IOException e) {
            System.err.println("ChainAuthenticator.updateSelf(): initialization failed" +
                               e);
            System.exit(1);
        }
    }

    /**
     * Gets the node associated with this ChainAuthenticator.
     *
     * @return the node associated with this ChainAuthenticator
     */
    public NodeID getNode() {
        return node;
    }

    /** Gets the certificates certifying the node associated with this ChainAuthenticator
     *
     * @return the enumeration of those certificates for the associated node
     */
    public Enumeration getNodeCerts() {
        return nodeCerts.getAll();
    }
    
    /** Gets the certificates certifying the certificate server associated
     *  with this ChainAuthenticator
     *
     * @return the enumeration of those certificates for the associated
     *         certificate server
     */
    public Enumeration getServerCerts() {
        return serverCerts.getAll();
    }

    /** Gets the random number associated with the node during this
     *  planning session    
     *
     * @return the random number from this ChainAuthenticator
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
     * Gets the string representation of this ChainAuthenticator
     * 
     * @return the string representation of this ChainAuthenticator
     */    
    public String toString() {
        return "ChainAuthenticator("+node+" BY "+certServer+" random="+random+")";
    }

    
    /**
     * Perform cleanup before allowing recycling to occur.  This method
     * is called by the Recycler. 
     * @return No return value.
     * @see FMG.Conductor.util.Recycler
     */
    public void recycling() {
        super.recycling();
        nodeCerts.recycle();
        serverCerts.recycle();
    }

    /**
     * This is for test purpose only 
     */
    public static final void main(String[] args) {
        if ( args.length != 1 ) {
            System.out.println("Usage:\n"+"java FMG.Conductor.extensions.security.chain.messages.ChainAuthenticator <certserver>");
            System.exit(1);
        }

        try {
            self_test(args[0]);
        } catch ( Exception e) {
            e.printStackTrace();

        }
    }

    /**
     * Initializes a ChainAuthenticator message.
     * <p>
     * It assigns the connection ID, the flow direction, the NodeID of the
     * node and its local certificate server. In particular, a certificate
     * for this node by the local certificate server will be retrieved, and
     * added to the list keeping the certificates for the node.
     *
     * @param connID  The id of the connection for which we are planning.
     * @param dir the direction that this ChainAuthenticator will flow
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
                      NodeID certServer, 
                      CertClient cc,
                      int random) {
        initMessage(connID);
        
        this.direction   = dir;
        
        this.node        = NodeID.getNewLocalID();
        this.certServer  = certServer.duplicate();
        this.nodeCerts   = CertificateList.create();
        this.serverCerts = CertificateList.create();
        this.random      = random;
        
        try {
            addNodeCert(cc.getCertificate(certReq(node, pkeyAlgo, signAlgo)));
        } catch (IOException e) {
            System.err.println("ChainAuthenticator: initialization failed" +
                               e);
            System.exit(1);
        }
    }
    
    /** 
     * Makes a certificate request.
     *
     * @param aNode for which a certificate is needed
     * @param pkeyAlgo the public key algorithm to use when forming a
     *                 certificate by the certificate server
     * @param signAlgo the signing algorithm to use when forming a
     *                 certificate by the certificate server
     * return a certificate request for this node
     */
    private CertRequest certReq(NodeID aNode, String pkeyAlgo, String signAlgo) {
        return CertRequest.make(aNode, pkeyAlgo, signAlgo);
    }

    /** 
     * Adds a new certificate for the node associated with this ChainAuthenticator
     * 
     * @param cert the new certificate for the associated node
     * @return no return value
     */
    private void addNodeCert(Certificate cert) {
       if (cert != null) {
          nodeCerts.addCertificate(cert);
       }
    }
  
    /** 
     * Adds a new certificate for the certificate server associated with
     * this ChainAuthenticator.
     * 
     * @param cert the new certificate for the associated certificate server
     * @return no return value
     */
    private void addServerCert(Certificate cert) {
       if (cert != null) {
           serverCerts.addCertificate(cert);
       }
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

        ChainAuthenticator auth = 
            ChainAuthenticator.getNewMessage(new ConnID(),
                                             Direction.up,
                                             "RSA",
                                             "SHA-1/RSA/PKCS#1",
                                             NodeID.getNewLocalID(),
                                             certClient,
                                             rand);
        System.out.println("auth is " + auth );
    }                                        
                                                                   
}
