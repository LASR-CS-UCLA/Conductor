package FMG.ConductorExt.security.util;

import java.security.*;
import xjava.security.Cipher;
import java.io.*;

/**
 * This MakeKeys class generates public and private keys for a given
 * public key algorithm. 
 * <p>
 * It contains main() routine, and can be called from the command line.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @author Jun Li      ( lijun@fmg.cs.ucla.edu)
 * @version $Revision: 1.6 $
 */
public class MakeKeys {
    
    /**
     * The main() routine to start running this MakeKeys class.
     *
     * @param args the arguments from the command line. It can be a list
     *             of public key algorithm names.
     */
    public static void main(String[] args) {
        (new MakeKeys()).go(args);
    }
    
    /**
     * Starts key generation one type after another.
     *
     * @param args the arguments from the command line. It can be a list
     *             of public key algorithm names.
     */
    void go(String[] args) {
        if ( args.length == 0 ) {
            System.err.println("Usage: java MakeKeys KEY_TYPE ...");
            System.exit(1);
        }
        
        for ( int i=0; i<args.length; i++ )
            makeKeys(args[i]);
    }
    
    /**
     * Makes public and private keys for a given public key algorithm.
     *
     * @param keyAlgoName the name of the public key algorithm.
     * @return no return value.
     */
    void makeKeys(String keyAlgoName) {
	//        System.out.println("====== "+ keyAlgoName +"=======");

        if ( Security.getProvider("cryptix.provider.Cryptix") == null ) {
	    //            System.out.println("Adding a new provider: cryptix.provider.Cryptix");
            Security.insertProviderAt(new cryptix.provider.Cryptix(), 1);
        }
        
        try {
            KeyPairGenerator kg = KeyPairGenerator.getInstance(keyAlgoName);
            SecureRandom rand = new SecureRandom();
            kg.initialize(512, rand);
            
            KeyPair kp = kg.generateKeyPair();
            
            //System.out.print("Public key:");
            
            KeySerializer.writePubKey(System.out, kp.getPublic(), keyAlgoName);
            
            System.out.println("");
            //System.out.print("Private key:");
            
            KeySerializer.writePrivKey(System.out, kp.getPrivate(),  keyAlgoName);
            
            System.out.println("");
        } catch (NoSuchAlgorithmException e) {
            System.err.println("MakeKeys: Couldn't get key gen alg " + 
                               keyAlgoName + "[" + e + "]");
            System.exit(1);
        } catch (IOException e) {}  // Shouldn't happen
    }
    
}
