package FMG.Conductor.extensions.security.chain;

import java.io.*;
import java.util.*;
import java.net.*;
import java.security.*;

import FMG.Conductor.planning.messages.*;
import FMG.Conductor.security.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;
import FMG.Conductor.dataflow.*;

import FMG.Conductor.extensions.security.messages.*;
import FMG.Conductor.extensions.security.util.*;
import FMG.Conductor.extensions.security.cert.*;
import FMG.Conductor.extensions.security.chain.messages.*;

import FMG.Conductor.Conductor;

/**
 * The ChainSecurityBox is a security box implementation that provides
 * "chain" style security. That is, the public key of each conductor
 * node is verified by the planner node, if a chain of certificates can
 * be formed. In the reverse direction, the public key of the planner is
 * verified by other conductors by the "chain" strategy too.
 * <p>
 * The ChainSecurityBox handles incoming and outgoing messages. See 
 * below for more details.
 * <p>
 * The client can specify more parameters for the chain strategy, including
 * the public key algorithm and the signing algorithm;
 *
 * @author Jun Li (lijun@fmg.cs.ucla.edu)
 * @version $Revision: 1.1 $
 */

public class ChainSecurityBox extends SecurityBox {
    /** TODO: The directory where all security related configuration information resides */
    private static final String  CONFIG_DIR          = configDirName();

    /** The default name for the public key algorithm */
    private static final String  DEFAULT_PKEY_ALGO   = "RSA";

    /** The default name for the signing algorithm */
    private static final String  DEFAULT_SIGN_ALGO   = "SHA-1/RSA/PKCS#1";

    /** The default name for the cipher  algorithm */
    private static final String  DEFAULT_CRYP_ALGO   = "RSA/ECB/OneAndZeroes";

    /** The default name for the file listing the trusted hosts */
    private static final String  DEFAULT_TRUSTED_HOSTS_FILE = CONFIG_DIR+"/trusted_hosts";

    /** The vector of trusted hosts by this node */
    private static Vector        trustedHosts  = new Vector();

    /** The class level list of properties read from the property file */
    private static Properties    props  = new Properties();

    /** The instance level list of properties propagated from the client */
    private        Properties    params = new Properties();

    /** The object doing all detailed "security" work */
    private MasterAuthenticator  master;

    /** The random number to prevent replay attack */
    private int                  random;

    /** The certificate client connecting to a certificate server */
    private CertClient           cc;

    /** The cache temporarily holding some planning messages */
    private Vector               cache  = new Vector();

    /** The object describing the characteristics of this security box  */
    private BoxCharacteristics   boxCharacteristics;
    
    /**
     *  Reads the properties file into <code>props</code>, reads the file
     *  of trusted hosts, and register all security messages.
     */
    static {
	readPropertiesFile(getPropsFilename());
	readTrustedHosts();
	registerMessages();
    }

    /**
     * Create a new chain security box object.
     * @param coordinator The coordinator for this object.
     * @param param The parameter specified by the user in the config file
     *              used to customize this instance of the class.
     */
    public ChainSecurityBox(SecurityCoordinator coordinator, String param) {
	super(coordinator, param);
	setParameters(param);
	master = new MasterAuthenticator(this);
	random = (new SecureRandom()).nextInt();
	cc     = new CertClient(getCertServer().getAddress());
	boxCharacteristics = BoxCharacteristics.getNewMessage(
				coordinator.connectionID(),
				"FMG.Conductor.extensions.security.chain.ChainSecurityBox", 
				param);
    }
    
    /**
     * Handle messages that come in from the network.
     * <p>
     * There are three cases to handle with:
     * <ul>
     *    <li>  this security box on a non-planner node and the message is
     *          towards the server
     *    <li>  this security box on a non-planner node and the message is
     *          towards the client
     *    <li>  this security box on the planner node
     *</ul>
     *
     * @param m The message that has been received from the network.
     * @return No return value.
     */
    public void handleIncoming(PlanningMessage m) {
	if (Debug.level > Debug.SECURITY) {
	    Debug.println("[chainsec] handleIncoming(" + m + ") ");
	}

	// non-planner node,  m is towards the server
	if ( ! coordinator.isPlannerNode() && m.flowDir().isUp()) {

	    if ( m instanceof ChainAuthenticator ) {
		// update the authenticator
		((ChainAuthenticator)m).updateSelf(cc, getPubKeyAlgo(), getSignAlgo());
		coordinator.sendSToNet(m);          // send to network directly
	    } else {
		coordinator.deliverToPath(m);       // forward the message as is
	    }

	    if (Debug.level > Debug.SECURITY) {
		Debug.println("[chainsec] done");
	    }
	    
	    return;
	}
	
	// non-planner node,  m is towards the client
	if ( ! coordinator.isPlannerNode() && m.flowDir().isDown()) {

	    if ( m instanceof ChainAuthenticator ) {   // the authenticator of the planner
		master.update((ChainAuthenticator)m);  // record the authenticator
		if ( ! coordinator.isRootNode() ) {
		    // updates the authenticator, then sends to network towards the client
		    ((ChainAuthenticator)m).updateSelf(cc, getPubKeyAlgo(), getSignAlgo());
		    coordinator.sendCToNet(m);         
		} else {
		    m.recycle();
		}
	    } else if ( m instanceof PlanDistro ||
			m instanceof BoxCharacteristics ) {
		hold(m);   // hold the message in cache before its signature arrives
	    } else if ( m instanceof KeyDistro  ) {
		if ( ((KeyDistro)m).getNode().equals(NodeID.getNewLocalID()) ) {
		    // the message is for this node, hold it in cache and wait for its signature
		    hold(m);
		} else {
		    if ( ! coordinator.isRootNode() ) {
			coordinator.sendCToNet(m);  // forwards the key distro as is to the client
		    } else {
			throw new RuntimeException("[chainsec] The message "+m+ " has no recipient");
		    }
		}
	    } else if ( m instanceof SignInfo ) {
		/*
		 * The <code>SignInfo</code> message is always the signature of the
		 * message immediately preceding this message itself.
		 */
		if ( cache.size() == 0 ) {
		    if ( ! coordinator.isRootNode() ) {
			coordinator.sendCToNet(m);   // forward the message as is
		    } else {
			throw new RuntimeException("[chainsec] The message "+m+ " has no recipient");
		    }
		} else {
		    if (cache.size() != 1) {
			if ( Debug.level>Debug.SECURITY )
			    printCache();
			throw new RuntimeException("[chainsec] Cache size should be 1");
		    }
		    releaseBy((SignInfo)m);
		} 
	    } else {
		// For other message types, deliver it to Path as is
		coordinator.deliverToPath(m);   
	    }

	    if (Debug.level > Debug.SECURITY) {
		Debug.println("[chainsec] done");
	    }

	    return;
	} 
	
	// This is the planner.
	if ( m instanceof PlanningInfo ) {
	    hold(m);           // put into the cache
	} else if ( m instanceof SignInfo ) {
	    hold(m);           // put into the cache
	} else if ( m instanceof ChainAuthenticator ) {
	    master.update((ChainAuthenticator)m);
	    m.recycle();
	} else if ( m instanceof PlanningDone ) {
	    // Now release those PlanningInfo from the cache, if verified
	    releasePlanningInfo();
	    coordinator.deliverToPath(m);
	} else {
	    // For other messages, simply forward to Path as is
	    coordinator.deliverToPath(m);
	}

	if (Debug.level > Debug.SECURITY) {
	    Debug.println("[chainsec] done");
	}

	return;
    }
    
    /**
     * Handle messages that the path object is trying to send over the
     * network toward the server.  In particular, if the message is of
     * <code>PlanningInfo</code> from the local node, two aditional
     * security messages will be sent out to the network towards the
     * server:
     * <ul>
     *    <li> the <code>SignInfo</code> message containing the signature 
     *         of the <code>PlanningInfo</code> message, and 
     *    <li> the authenticator of the local node
     * </ul>
     * All the other messages will be transmitted as-is.
     *
     * @param m The message that is to be transmitted.
     * @return False if a failure occurs while sending.  True if it appears
     *         that transmission was successful (not guaranteed).
     */
    public boolean handleOutgoingToServer(PlanningMessage m) {
	
	boolean            sendingOwnPlanningInfo = false;
	
	if (Debug.level > Debug.SECURITY) {
	    Debug.println("[chainsec] handleOutgoingToServer(" + m + ")");
	}
	
	if ( m instanceof PlanningInfo )
	    sendingOwnPlanningInfo = ((PlanningInfo)m).node.isLocalNode();
	
	if ( ! coordinator.sendSToNet(m) ) {
	    if ( Debug.level > Debug.SECURITY )
		Debug.println("[chainsec] failed");
	    return false;
	}	

	if ( Debug.level > Debug.SECURITY ) {
	    Debug.println("[chainsec] " + m + " is successfully sent out to the wire towards server" );
	}

	if ( sendingOwnPlanningInfo ) {
	    SignInfo           sig;
	    ChainAuthenticator auth;
	    
	    // send the signature of own PlanningInfo
	    sig = getNewSignInfo(m, Direction.up);
	    if ( !coordinator.sendSToNet(sig) ) {
		if ( Debug.level > Debug.SECURITY )
		    Debug.println("[chainsec] failed");
		return false;
	    }

	    if ( Debug.level > Debug.SECURITY ) {
		Debug.println("[chainsec] " + sig + " is successfully sent out to the wire towards server" );
	    }
	    
	    // send the authenticator
	    auth = ChainAuthenticator.getNewMessage(coordinator.connectionID(),
						    Direction.up,
						    getPubKeyAlgo(),
						    getSignAlgo(),
						    getCertServer(),
						    cc,
						    random);
	    if ( !coordinator.sendSToNet(auth) ) {
		if ( Debug.level > Debug.SECURITY )
		    Debug.println("[chainsec] failed");
		return false;
	    }

	    if ( Debug.level > Debug.SECURITY ) {
		Debug.println("[chainsec] " + auth + " is successfully sent out to the wire towards server" );
	    }
	}

	if ( Debug.level > Debug.SECURITY )
	    Debug.println("[chainsec] done");
	
	return true;
    }
    
    /**
     * Handle messages that the path object is trying to send over the
     * network toward the client.  In particular, all messages will
     * be transmitted as-is, except when the planner is transmitting the
     * plan towards the client.
     * <p>
     * In case that the planner is distributing the plan, the following
     * additional messages will be sent out towards the clients, besides
     * the plan itself as-is:
     * <ul>
     *    <li> the authenticator of the planner
     *    <li> the key distribution message
     *    <li> the signing information message containing the signature of the
     *         plan or the key distribution message. Each such message
     *         immediately follows the message it signs. 
     *    <li> the signing information message containing the signature
     *         of the method used by the planner to do verification
     * </ul>
     *
     * @param m The message that is to be transmitted.
     * @return False if a failure occurs while sending.  True if it appears
     *         that transmission was successful (not guaranteed).
     */
    public boolean handleOutgoingToClient(PlanningMessage m) {
	if (Debug.level > Debug.SECURITY) {
	    Debug.println("[chainsec] handleOutgoingToClient(" + m + ")");
	}

	if (  m instanceof PlanDistro && coordinator.isPlannerNode() ) {
	    ChainAuthenticator auth;
	    SignInfo           sig;
	    boolean            success;

	    auth = ChainAuthenticator.getNewMessage(coordinator.connectionID(),
						    Direction.down,
						    getPubKeyAlgo(),
						    getSignAlgo(),
						    getCertServer(),
						    cc,
						    0);// no random needed for reverse direction
	    if ( !coordinator.sendCToNet(auth) ) {
		if ( Debug.level > Debug.SECURITY )
		    Debug.println("[chainsec] failed");
		return false;
	    }

	    if ( !coordinator.sendCToNet(boxCharacteristics) ) {
		if ( Debug.level > Debug.SECURITY )
		    Debug.println("[chainsec] failed");
		return false;
	    }
	    
	    sig = getNewSignInfo(boxCharacteristics, Direction.down);
	    if ( !coordinator.sendCToNet(sig)) {
		if ( Debug.level > Debug.SECURITY )
		    Debug.println("[chainsec] failed");
		return false;
	    }

	    Enumeration sessionKeys = getRequiredSessionKeys((PlanDistro)m);
	    while ( sessionKeys.hasMoreElements() ) {
		SessionKey  sk = (SessionKey)sessionKeys.nextElement();
		Enumeration nodes = sk.getNodes();
		while ( nodes.hasMoreElements() ) {
		    NodeID node = (NodeID)nodes.nextElement();
		    if ( Debug.level > Debug.SECURITY )
			Debug.println("[chainsec] prepare key for "+node);
		    if ( node.isLocalNode() ) {
			// This is the planner node itself
			Debug.println("[chainsec] this is the local node itself");
			getStreamIAC().store(sk.getKeyLabel(), sk.getKey());
			continue;
		    }
		    KeyDistro kd = master.getKeyDistro(node,
						       sk.getKeyLabel(),
						       sk.getKey(),
						       coordinator.connectionID());
		    if ( kd != null ) {
			if ( !coordinator.sendCToNet(kd)) {
			    if ( Debug.level > Debug.SECURITY )
				Debug.println("[chainsec] failed");
			    return false;
			}

			sig = getNewSignInfo(kd, Direction.down);
			if ( !coordinator.sendCToNet(sig) ) {
			    if ( Debug.level > Debug.SECURITY )
				Debug.println("[chainsec] failed");
			    return false;
			}
		    } else {
			System.out.println("Warning: no key distribution message formed for node "+node);
		    }
		}
	    }
	    
	    if ( !coordinator.sendCToNet(m) ) {
		if ( Debug.level > Debug.SECURITY )
		    Debug.println("[chainsec] failed");
		return false;
	    }

	    sig = getNewSignInfo(m, Direction.down);
	    if ( !coordinator.sendCToNet(sig) ) {
		if ( Debug.level > Debug.SECURITY )
		    Debug.println("[chainsec] failed");
		return false;
	    }
	    
	    if ( Debug.level > Debug.SECURITY )
		Debug.println("[chainsec] done");
	    return true;
	} else {
	    // just send to network towards the client if not a plan
	    boolean success = coordinator.sendCToNet(m);  
	    if ( Debug.level > Debug.SECURITY ) 
		if ( success)
		    Debug.println("[chainsec] done");
		else
		    Debug.println("[chainsec] failed");

	    return success;
	} 
	
    }
    
    /**
     * Determines the public algorithm name used by the security box.
     * If not specified by the client, nor by the property file, the
     * default will be returned.
     *
     * @return  The public algorithm name used by the security box.
     */
    public String     getPubKeyAlgo() {
	return getParameter("PublicKeyAlgo", DEFAULT_PKEY_ALGO);
    }
    
    /**
     * Determines the signing algorithm name used by the security box.
     * If not specified by the client, nor by the property file, the
     * default will be returned.
     *
     * @return  The signing algorithm name used by the security box.
     */
    public String     getSignAlgo() {
	return getParameter("SignAlgo", DEFAULT_SIGN_ALGO);
    }

    /**
     * Determines the cipher algorithm name used by the security box.
     * If not specified by the client, nor by the property file, the
     * default will be returned.
     *
     * @return  The cipher algorithm name used by the security box.
     */
    public String     getCipherAlgo() {
	return getParameter("CipherAlgo", DEFAULT_CRYP_ALGO);
    }

    /**
     * Determines the private key of the node itself.
     * The private key is in terms of the public key algorithm used hereof.
     *
     * @return  The local private key
     */
    public PrivateKey getOwnPrivateKey() {
	return (PrivateKey)getKeyProperty("OwnPrivateKey");
    }

    /**
     * Determines who is the certificate server.
     *
     * @return  The identification of the certificate server
     */
    public NodeID     getCertServer() {
	InetAddress addr = null;
	try {
	    addr = InetAddress.getByName(getProperty("CertServer"));
	} catch ( UnknownHostException e ) {
	    System.err.println("Unknown cert server address");
	    System.exit(1);
	    return null;
	}
	
	return new NodeID(addr);
    }
    
    /**
     * Determines the public key of the certificate server, following the
     * public key algorithm used hereof 
     *
     * @return the public key of the certificate server
     */
    public PublicKey  getCertServerPublicKey() {
	return (PublicKey)getKeyProperty("CertServerPublicKey");
    }

    /** 
     * Determine if a node is trusted
     *
     * @return <code>true</code> if trusted; <code>false</code> if not
     */
    public static boolean trusted(NodeID node) {
	for (int i=0; i<trustedHosts.size(); i++) {
	    if (((InetAddress)trustedHosts.elementAt(i)).equals(node.getAddress())) {
		return true;
	    }
	}

	return false;
    }

    /*
     * Private functions
     */
    
    /**
     * Registers security messages.
     * The following three security messages needs to be registered:
     * <ul>
     *    <li> <code>SignInfo</code>
     *    <li> <code>KeyDistro</code>
     *    <li> <code>ChainAuthenticator</code>
     *    <li> <code>BoxCharacteristics</code>
     * </ul>
     *
     * @return No return value.
     */
    private static void registerMessages() {
	SignInfo.registerSelf();
	KeyDistro.registerSelf();
	ChainAuthenticator.registerSelf();
	BoxCharacteristics.registerSelf();
    }

    /**
     * Gets the configuration directory.
     *
     * @return a directory under current directory based on hostname of
     *         local machine
     */
    private static String configDirName() {
      // Get the file name from the properties
      String basename = 
         Conductor.getProperty("ChainSecurityBox.ConfigDir", "./chainsec.cfg");

      int index = basename.indexOf("${HOSTNAME}");

      if (index == -1) {  // ${HOSTNAME} is not present in the name
         return basename;

      } else {  // ${HOSTNAME} is present in the requested  name
         try {
            // Get the name of the local host
            String hostname = InetAddress.getLocalHost().getHostName();

	    Debug.println("hostname="+hostname);

            // replace ${HOSTNAME} with the host name and return
            return basename.substring(0, index) + hostname + 
                   basename.substring(index + 11, basename.length());

         } catch (UnknownHostException e) {
            throw new RuntimeException("[chainsec] Unexpected error: " + e);
         }
      }

    }
    
    /**
     * Gets the name of the property file for the security box
     * We use the "chain.properties" under the configuration directory.
     *
     * @return the name of the property file
     */
    private static String getPropsFilename() {
	return CONFIG_DIR + "/chain.properties";
    }

    /**
     * Reads the property file to set <code>props</code> variable
     *
     * @return No return value
     */
    private static void readPropertiesFile(String filename) {
	/* if the user specified a null filename, don't read any properties */
	if (filename.length() == 0) {
	    return;
      }
	
	/* read the properties file */
	try {
	    File propFile = new File(filename);
	    FileInputStream fis = new FileInputStream(propFile);
	    props.load(fis);
	} catch (IOException e) { 
	    // Verbosity is not set yet, so just go ahead and warn the user
	    System.err.println("Warning: error reading properties file (" + 
			       e + ")");
	}
    }
    
    /**
     * Sets the <code>params</code> variable.
     * The format of paramString is "A=a B=b C=c D", where A, B, C, D, etc
     * are names of the parameters and a, b, c, "true", etc, are values,
     * respectively.
     *
     * @return No return value
     */

    private void setParameters(String paramString) {
	int from  = 0;
	int index = paramString.indexOf(' ');
	
	while ( index != -1 ) {
	    updateParameter(paramString.substring(from, index));
	    from  = index +1;
	    index = paramString.indexOf(' ', from);
	}
	updateParameter(paramString.substring(from));
    }
    
    /**
     * Updates the value of a property using the given string.  
     * The string should either be the name of a property or in the form
     * "propname=value". If only the name of a property is given (ie, no
     * equals sign), then the value is set to "true".
     *
     * @param propString A string containing a property name or both a 
     *                   property name and value.
     * @return No return value
     */
    private void updateParameter(String propString) {
	int index = propString.indexOf('=');
	
	if (index == -1) {
	    params.put(propString, "true");
	} else {
	    String property = propString.substring(0, index);
	    String value    = propString.substring(index + 1, propString.length());
	    params.put(property, value);
	}
    }

    /**
     * Reads the file of trusted hosts into memory.
     *
     * @return No return value
     */
    private static void readTrustedHosts() {
	String filename = getProperty("TrustedHostsFile", DEFAULT_TRUSTED_HOSTS_FILE);
	String hostname;
	try {
	    FileInputStream fis = new FileInputStream(new File(filename));
	
	    while ((hostname = readHostname(fis))!=null) {
		trustedHosts.addElement(InetAddress.getByName(hostname));
	    }
	} catch ( IOException e ) {
	    System.err.println("Error when reading trusted hosts file");
	    System.exit(1);
	}
    }

    /* Reads the name of a host from an input stream.
     * Each line contains the name of one host. And only one line of the
     * stream is read.
     *
     * @param is the input stream
     * @return a String of the first line from the stream
     */
    private static String readHostname(InputStream is) throws IOException {
	byte[] buf = new byte[100];
	int len = 0;
	int b;
	
	b = is.read();
	
	if (b == -1) {
	    return null; 
	}
	
	while ((b!='\n') && (b != -1)) { 
	    buf[len++]=(byte)b;
	    b = is.read();
	}  
	
	return new String(buf,0,len);
    }  

    /**
     * Gets the string value of a property
     * It checks the <code>pros</code> to get the value of a property.
     *
     * @param propName the name of the property
     * @return the value of the property
     */
    private static String getProperty(String propName) {
	return props.getProperty(propName);
    }

    /**
     * Gets the string value of a property
     * It checks the <code>pros</code> only to get the value of a property. If
     * null is returned after this, the default will be returned.
     *
     * @param propName the name of the property
     * @param defaultValue the default value of the property
     * @return the value of the property
     */
    private static String getProperty(String propName, String defaultValue) {
	String value = props.getProperty(propName);
	if ( value == null ) 
	    value = defaultValue;

	return value;
    }

    /**
     * Gets the string value of the property
     * <p>
     * It checks the <code>params</code> first to see if a value can be
     * returned; otherwise check the <code>props</code>. The default will be
     * returned if nothing can be returned from both. This way the
     * property with same name from <code>params</code> overwrites
     * <code>props</code>.
     * <p> 
     * The <code>props</code> contains class level properties read from local
     * property file, while the <code>params</code> contains instance level
     * properties propagated from client. 
     */
    private String getParameter(String paraName, String defaultValue) {
	String value = params.getProperty(paraName);
	if ( value == null )
	    value = props.getProperty(paraName);
	if ( value == null ) 
	    value = defaultValue;

	return value;
    }

    /**
     * Gets the private key of its own or the public key of the
     * certificate server, in terms of the public key type.
     * <p> 
     * It will first determine the name of corresponding property,
     * such as <code>RSAOwnPrivateKey</code> or
     * <code>RSACertServerPublicKey</code>, then from the property value
     * the filename stores the key can be determined.
     *   
     * @param  whosewhat "OwnPrivateKey" or "CertServerPublicKey"
     * @return the key as requested.
     */
    private Key getKeyProperty(String whosewhat) {
	String keyType = getPubKeyAlgo();
	String propName = new String(keyType + whosewhat);
	String keyFileName = CONFIG_DIR + "/" + getProperty(propName);

	Key    ret = null ;
	if ( keyFileName == null ) {
	    return null;
	} 

	try {
	    FileInputStream fis = new FileInputStream(new File(keyFileName));
	    if ( whosewhat.equals("OwnPrivateKey") )
		ret = KeySerializer.readPrivKey(fis, keyType); 
	    else if ( whosewhat.equals("CertServerPublicKey") )
		ret = KeySerializer.readPubKey(fis, keyType);
	    else 
		System.err.println("ERROR");
	    fis.close();
	} catch (IOException e) {
	    System.err.println("[ChainSecurityBox] Error reading key file: "+keyFileName+": "+e);
	    System.exit(1);
	    return null;
	}

	return ret;
    }


    /**
     * Gets a <code>SignInfo</code> message for an object.
     *
     * @param o the object to be signed
     * @param dir the direction the <code>SignInfo</code> message will go
     * @return the <code>SignInfo</code> messages for the object with
     *         specific direction.
     */
    private SignInfo   getNewSignInfo(Object o, Direction dir) {
	return  SignInfo.getNewMessage(coordinator.connectionID(),
				       dir,
				       o,
				       getParameter("SignAlgo", DEFAULT_SIGN_ALGO), 
				       getOwnPrivateKey());
    }

    /** 
     * Holds a planning message in cache for a while
     *
     * @return No return value
     */
    private void hold( PlanningMessage m ) {
	cache.addElement(m);
    }

    /**
     * Releases <code>PlanningInfo</code> messages from the cache
     * <p>
     * Each PlanningInfo in cache is followed by a SignInfo message in
     * cache. If the public key of the owner of the PlanningInfo is verified
     * by the planner, then this key will be used to verifiy the
     * SignInfo. If everything goes fine, the PlanningInfo will be released
     * from the cache and delieverd to the <code>Path</code>
     * object. Otherwise, the PlanningInfo will be simply destroyed.
     * <p>
     * This method can only be called by a planner.
     *
     * @return No return value
     */
    private void releasePlanningInfo() {
	for ( int i=0; i<cache.size(); i++ ) {
	    PlanningInfo pi = (PlanningInfo)cache.elementAt(i++);
	    SignInfo     si = (SignInfo)cache.elementAt(i);
	    PublicKey    pk = master.getVerifiedPublicKey(pi.node);
	    if ( pk == null ) {
		if (Debug.level > Debug.SECURITY) {
		    Debug.println("[chainsec] public key of "+pi.node+" is not verified for some reason");
		}
		pi.recycle();        // destroy the pi
		si.recycle();
		continue;
	    }
	    if ( si.verify(pi, getSignAlgo(), pk) ) {
		coordinator.deliverToPath(pi);
		si.recycle();
		if (Debug.level > Debug.SECURITY) {
		    Debug.println("[chainsec] Signature of PlanningInfo is verified.");
		}
	    }
	}
    }

    /**
     * Releases the message in cache, given one <code>SignInfo</code> message
     * <p>
     * There should be only one message originated from the planer held in
     * the cache when this method is called. Given the public key of the
     * planner is already verified, the signature verification can be done to
     * verify whether the <code>SignInfo</code> is the signature of the
     * message being held in cache. 
     * <p> 
     * The message could be a <code>PlanDistro</code>,
     * <code>KeyDistro</code> or <code>BoxCharacteristics</code>.
     * <ul>
     *    <li> <code>PlanDistro</code><br>
     *         <table width="90%" aligh=center><tr><td>
     *         The <code>PlanDistro</code> message will be delivered to
     *         <code>Path</code> object if verified, and dropped on the floor
     *         otherwise.
     *         </td></tr></table>
     *    <li> <code>KeyDistro</code><br>
     *         <table width="90%" aligh=center><tr><td>
     *         The random number will be compared and the verification
     *         will be done first. If not successful, the
     *         <code>KeyDistro</code> will be dropped on the
     *         floor. Otherwise, the distributed key will be stored in the
     *         IAC(@see FMG.Conductor.dataflow.IAC) object.
     *         </td></tr></table>
     *    <li> <code>BoxCharacteristics</code><br>
     *         <table width="90%" aligh=center><tr><td>
     *         The <code>BoxCharacteristics</code> message will be sent to
     *         the network towards the client, if it is consistent with the security
     *         box running on local node and its signature is verified; otherwise,
     *         it will be dropped on the floor.
     *         </td></tr></table>
     * </ul>
     * <p> 
     *  TODO: The bad thing is that a man in the middle can forge a SignInfo to
     *  cause legal messages held in cache be purged.
     *
     * @return No return value
     */
    private void releaseBy(SignInfo si) {
	Object o = cache.elementAt(0);
	PublicKey pk = master.getVerifiedPublicKey(coordinator.targetNode());

	if ( pk == null ) {
	    System.out.println("Warning: The public key of the planner can not be verified");
	    return;
	}

	if ( o instanceof BoxCharacteristics ) {
	    BoxCharacteristics bc = (BoxCharacteristics)o;
	    if ( this.boxCharacteristics.equals(bc) && si.verify(bc, getSignAlgo(), pk) ) {
		if ( ! coordinator.isRootNode() ) {
		    coordinator.sendCToNet(bc);         
		} else {
		    bc.recycle();
		}
		if ( Debug.level > Debug.SECURITY) {
		    Debug.println("[chainsec] Consistent security box is deployed at planner node");
		}
	    } else {
		throw new RuntimeException("[chainsec] The planner is perhaps using an inconsistent security box");
	    }
	} else if ( o instanceof PlanDistro ) {
	    PlanDistro pd = (PlanDistro)o;
	    //verify the signature and return the PlanDistro
	    if ( si.verify(pd, getSignAlgo(), pk) ) {
		coordinator.deliverToPath(pd);
	    } else {
		pd.recycle();
	    }
	} else if ( o instanceof KeyDistro ) {
	    //get the session key if there
	    KeyDistro kd = (KeyDistro)o;
	    if ( kd.getRandom() == this.random )
		if ( si.verify(kd, getSignAlgo(), pk) ) {
		    getStreamIAC().store(kd.getKeyLabel(),
					 kd.getKey(getCipherAlgo(), getOwnPrivateKey()));
		}
	    kd.recycle();
	} else {
	    throw new RuntimeException("[chainsec] Unrecognizable object in cache");
	}

	si.recycle();
	cache.removeElementAt(0);
    }

    /**
     * Prints the contents of the cache
     *
     * @return No return value
     */
    private void printCache() {
	for (int i=0; i<cache.size(); i++)
	    Debug.println("[chainsec] "+i+":"+cache.elementAt(i));
    }

}
