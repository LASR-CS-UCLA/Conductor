package FMG.ConductorExt.security.adaptors;

import java.security.*;
import xjava.security.Cipher;
import xjava.security.KeyGenerator;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

import FMG.ConductorExt.adaptors.pop3.Pop3RequestAdaptor;

import cryptix.provider.key.RawKey;

/**
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.5 $
 */
public abstract class Pop3RequestProtector extends Pop3RequestAdaptor {

   protected static final String ENCRYPTION_ALG = "DES";
   private static final String DEFAULT_KEYLABEL = ENCRYPTION_ALG;
   protected static final String DEFAULT_MODE = "CFB";

   protected Cipher cipher;

   public Pop3RequestProtector(AdaptorWindow window, String parameter) {
      super(window, parameter);
   }

   protected Key getKey() {
      byte[] keyBytes = null;

      while (keyBytes == null) {
         try {
            keyBytes = (byte[]) getStreamIAC().waitFor(getKeyLabel(null));
         } catch (InterruptedException ignore) { }
      }

      return new RawKey(getKeyLabel(null), keyBytes);
   }

   public static String getKeyLabel(String parameters) {
      return DEFAULT_KEYLABEL;
   }
   
   public static byte[] generateKey(String parameters) {
      KeyGenerator keygen= null;
     
      try {
         SecureRandom rand = new SecureRandom();
         keygen = KeyGenerator.getInstance(getKeyLabel(parameters));
         keygen.initialize(rand);
      } catch ( Exception e ) {
         throw new RuntimeException("Key generator initialization failed:" + e);
      }
      
      return keygen.generateKey().getEncoded();
   }

   private static final byte hexByte(int n) {
      return (byte) (n>9 ? 'A' + n - 10 : '0' + n);
   }

   protected static byte[] hexEncode(byte in[]) {
      byte[] out = new byte[in.length * 2];
      for (int i = 0; i<in.length; i++) {
         int j = i*2;
         // encode high part of byte
         out[j] = hexByte((in[i] & 0xf0) >> 4);
         // encode low part of byte
         out[j+1] = hexByte(in[i] & 0xf);
      }
      return out;
   }

   private static final int hexVal(byte b) {
      if ((b >= '0') && (b <= '9')) {
         return (b - '0');
      } else if ((b >= 'A') && (b <= 'F')) {
         return (b - 'A' + 10);
      } else if ((b >= 'a') && (b <= 'f')) {
         return (b - 'a' + 10);
      } else {
         throw new RuntimeException("Bad argument");
      }
   }
 
   protected static byte[] hexDecode(byte in[]) {
      if (Debug.on) {
         if ((in.length % 2) != 0) {
            throw new RuntimeException("Bad argument");
         }
      }

      byte[] out = new byte[in.length / 2];

      for (int i=0; i<out.length; i++) {
         int j=i*2;
         out[i] = (byte) ((hexVal(in[j])<<4) + hexVal(in[j+1]));
      }

      return out;
   }

   // for testing only
   public static void main(String[] args) {
       System.out.println("Original => '" + args[0] + "'");
       byte[] encodedBytes = hexEncode(args[0].getBytes());

       System.out.print("Encoded => ");
       for (int i=0; i<encodedBytes.length; i++) {
          System.out.print((char)encodedBytes[i]);
       }
       System.out.println();

       byte[] decodedBytes = hexDecode(encodedBytes);

       System.out.print("Decoded => ");
       for (int i=0; i<decodedBytes.length; i++) {
          System.out.print((char)decodedBytes[i]);
       }
       System.out.println();
   }

}
