package FMG.Conductor.extensions.security.cert;


import java.net.*;
import java.io.*;
import java.security.*; 

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.util.Debug;

/**
 * The CertClient establishes connection with a certificate server and it
 * then can ask for the retrieval of a certificate from the server, given
 * the certificate quest.
 *
 * @author Jun Li (lijun@fmg.cs.ucla.edu)
 * @version $Revision: 1.2 $
 */
public class CertClient {

    /** The socket connects the certificate client and the server */
    Socket s;

    /** The input stream from which a certificate from server is read */
    DataInputStream dis;

    /** Th output stream through which a request is sent to the server */
    DataOutputStream dos;
    
    /**
     * Creates a new certificate client connected with a specific
     * certificate server.
     * 
     * @param serverAddr the address of the certificate server
     */
    public CertClient(NodeID serverID) {
        try {
            Debug.println("[certclnt] Contacting certificate server "+
                          serverID+"("+ CertServer.ACCEPTOR_PORT +")");

            s = new Socket(serverID.getAddress(), CertServer.ACCEPTOR_PORT);
            Debug.println("[certclnt] Conection establised: "+s);

            dos = new DataOutputStream(s.getOutputStream());
            dis = new DataInputStream(s.getInputStream());
        } catch (IOException e) {
            done();
            System.err.println("Can not establish connection with certificate server at " + 
                               serverID + "[" + e + "]");
            System.exit(1); 
        }
    }
    
    /**
     * Gets a certificate for a specific certificate request
     *
     * @param req the certificate request
     * @return the certificate based on the given request.
     *         null if no certificate can be provided from the server.
     */
    //TODO: make sure when the req can not be satisfied, a null can be returned.
    public Certificate getCertificate(CertRequest req ) 
        throws IOException {
        req.writeSelf(dos);
	req.recycle();       // recycling this certificate request
        Certificate cc = Certificate.make(dis);
        Debug.println("[certclnt] Get a certificate as "+cc);
        return cc;
    }
    
    /**
     * Cleans the environment when the certificate client quits.
     *
     * @return no return value
     */
    public void done() {
        try {
            if (s != null) {
                s.close();
            }
        } catch (IOException ignore) {}
    }
    
    /**
     * Tests the CertClient works correctly.
     */
    public static final void main(String[] args) {
        String servername = null;
        String testhost   = null;

        switch (args.length) {
        case 1:
            servername = args[0];
            testhost   = "";
            break;
        case 2:
            servername = args[0];
            testhost   = args[1];
            break;
        default:
            System.out.println("Usage:\n" + "java FMG.Conductor.extensions.security.cert.CertClient <server> [ <test-host> ] ");
            System.exit(1);
        }

        try {
            self_test(servername, testhost);
        } catch ( Exception e) {
            e.printStackTrace();

        }
    }
    
    /**
     * Self-test procedure
     *
     * @param serverName the name of the certificate server
     * @param testName   the name of the host whose certificate is needed
     * @return no return value
     * @exception java.io.IOException if error happens when getting
     *                                certificate from server
     */
    private static void self_test(String serverName, String testName)
        throws IOException {
        
        String  TEST_KEY_ALGO = "RSA";
        String  TEST_SIGN_ALGO = "SHA-1/RSA/PKCS#1";
        
        InetAddress serverAddr = null;
        InetAddress testAddr = null;
        CertClient  cc;
        NodeID      testID;

        try {
            serverAddr = InetAddress.getByName(serverName);
            if ( testName != "" )
                testAddr = InetAddress.getByName(testName);
        } catch ( UnknownHostException e ) {
            System.err.println("Unknown cert server address");
            System.exit(1);
        }

        cc = new CertClient(new NodeID(serverAddr));
        if ( testName == "" ) 
            testID = NodeID.getNewLocalID();
        else
            testID = new NodeID(testAddr);

        cc.getCertificate(CertRequest.make(testID, TEST_KEY_ALGO, TEST_SIGN_ALGO));
        
    }
}
