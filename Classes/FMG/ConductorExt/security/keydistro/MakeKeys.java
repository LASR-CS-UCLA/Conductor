package FMG.ConductorExt.security.keydistro;

import java.net.*;
import java.io.*;
import java.security.*;
import xjava.security.Cipher;

import FMG.Conductor.comm.NodeID;
import FMG.ConductorExt.security.util.KeySerializer;

public class MakeKeys {

   static final String PUBLIC_KEY_TYPE = KeyDistroSecurityBox.PUBLIC_KEY_TYPE;

   static {
      if ( Security.getProvider("cryptix.provider.Cryptix") == null ) {
         Security.insertProviderAt(new cryptix.provider.Cryptix(), 1);
      }
   }

   public static void main(String[] args) {
      if (args.length != 3) {
         usage();
         System.exit(1);
      }

      NodeID node = null;
      try {
         node = new NodeID(InetAddress.getByName(args[0]));
      } catch (UnknownHostException e) {
         System.out.println("Host unknown: " + args[0]);
         System.exit(1);
      }

      // create a key pair
      KeyPair kp = getKeyPair();

      // write the private key
      writePrivateKey(kp.getPrivate(), args[1]);

      // write the public key
      writePublicKey(node, kp.getPublic(), args[2]);
   }

   public static KeyPair getKeyPair() {
      try {
         KeyPairGenerator kg = KeyPairGenerator.getInstance(PUBLIC_KEY_TYPE);
         SecureRandom rand = new SecureRandom();
         kg.initialize(512, rand);

         return kg.generateKeyPair();
      } catch (NoSuchAlgorithmException e) {
         System.out.println("Failure making key pair: " + e);
         System.exit(1);
         return null;   // not reached
      }
   }

   public static void writePublicKey(NodeID node, PublicKey publicKey, 
                                                      String filename) {
      FileOutputStream os = null;
      try {
         os = new FileOutputStream(filename,true);
         os.write(node.toString().getBytes());
         os.write(' ');
         KeySerializer.writePubKey(os, publicKey, PUBLIC_KEY_TYPE);
         os.write('\n');
      } catch (IOException e) {
         System.out.println("Failure writing private key file (" + 
                            filename + "): " + e);
         System.exit(1);
      } finally {
         try {
            if (os != null) {
               os.close();
            }
         } catch (IOException ignore) {}
      }
   }

   public static void writePrivateKey(PrivateKey privateKey, String filename) {
      FileOutputStream os = null;
      try {
         os = new FileOutputStream(filename);
         KeySerializer.writePrivKey(os, privateKey, PUBLIC_KEY_TYPE);
      } catch (IOException e) {
         System.out.println("Failure writing private key file (" + 
                            filename + "): " + e);
         System.exit(1);
      } finally {
         try {
            if (os != null) {
               os.close();
            }
         } catch (IOException ignore) {}
      }
   }

   public static void usage() {
      System.out.println("MakeKeys host private-key-file public-key-file");
   }
}
