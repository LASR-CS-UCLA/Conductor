package FMG.ConductorExt.security.adaptors;

import java.security.*;
import xjava.security.Cipher;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

import FMG.ConductorExt.adaptors.pop3.Pop3RequestAdaptor;

import cryptix.provider.key.RawKey;

/**
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.3 $
 */
public class Pop3PasswordDecryptor extends Pop3RequestProtector {

   public Pop3PasswordDecryptor(AdaptorWindow window) {
      super(window);

      try {
          cipher = Cipher.getInstance(ENCRYPTION_ALG + "/" + DEFAULT_MODE);
          cipher.initDecrypt(getKey());
      } catch ( NoSuchAlgorithmException e ) {
          throw new RuntimeException("No such algorithm as "+
                                     ENCRYPTION_ALG + "/" + DEFAULT_MODE);
      } catch ( KeyException e ) {
          throw new RuntimeException("KeyException in cipher initialization");
      }
   }

   public boolean handleRequest(Request request) {
      if (request.getCommand().equalsIgnoreCase("PASS")) {
         // encrypt the password
         byte[] protectedPass = hexDecode(request.getArg(0).getBytes());
         byte[] password = cipher.crypt(protectedPass);
         request.replaceArg(0, password);

         super.handleRequest(request);

         // no more to do in this stream
         return false;
      }

      return super.handleRequest(request);
   }

   public static String getKeyLabel() {
      return Pop3RequestProtector.getKeyLabel();
   }
   
   public static byte[] generateKey() {
      return Pop3RequestProtector.generateKey();
   }

}
