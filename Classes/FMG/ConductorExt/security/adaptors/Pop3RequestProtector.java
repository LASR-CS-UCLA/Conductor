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
 * @version $Revision: 1.2 $
 */
public abstract class Pop3RequestProtector extends Pop3RequestAdaptor {

   protected static final String ENCRYPTION_ALG = "DES";
   private static final String DEFAULT_KEYLABEL = ENCRYPTION_ALG;
   protected static final String DEFAULT_MODE = "CFB";

   protected Cipher cipher;

   public Pop3RequestProtector(AdaptorWindow window) {
      super(window);
   }

   protected Key getKey() {
      byte[] keyBytes = null;

      while (keyBytes == null) {
         try {
            keyBytes = (byte[]) getStreamIAC().waitFor(getKeyLabel());
         } catch (InterruptedException ignore) { }
      }

      return new RawKey(getKeyLabel(), keyBytes);
   }

   public static String getKeyLabel() {
      return DEFAULT_KEYLABEL;
   }
   
   public static byte[] generateKey() {
      KeyGenerator keygen= null;
     
      try {
         SecureRandom rand = new SecureRandom();
         keygen = KeyGenerator.getInstance(getKeyLabel());
         keygen.initialize(rand);
      } catch ( Exception e ) {
         throw new RuntimeException("Key generator initialization failed:" + e);
      }
      
      return keygen.generateKey().getEncoded();
   }

}
