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
 * @version $Revision: 1.7 $
 */
public class Pop3PasswordDecryptor extends Pop3RequestProtector {

   protected int commandsSinceAuth = -1;

   public Pop3PasswordDecryptor(AdaptorWindow window, String parameter) {
      super(window, parameter);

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
      if (commandsSinceAuth != -1) {
         commandsSinceAuth++;
      }

      if (request.getCommand().equalsIgnoreCase("PASS")) {
         // decrypt the password
         byte[] protectedPass = hexDecode(request.getArg(0).getBytes());
         byte[] password = cipher.crypt(protectedPass);
         request.replaceArg(0, password);

         super.handleRequest(request);

         // no more to do in this stream
         return false;
      } else if (request.getCommand().equalsIgnoreCase("AUTH") &&
                 (request.getNumArgs() != 0)) {
         if (request.getArg(0).equalsIgnoreCase("LOGIN")) {
            commandsSinceAuth = 0;
         } else {
            Debug.println(Debug.ADAPTOR, Debug.WARNING,
                          this + "Warning: unknown auth type: " + 
                          request.getArg(0));
         }
      } else if (commandsSinceAuth == 2) {
         // decrypt the password
         byte[] protectedPass = hexDecode(request.getCommand().getBytes());
         byte[] password = cipher.crypt(protectedPass);
         request.replaceCommand(password);

         super.handleRequest(request);

         // no more to do in this stream
         return false;
      }

      return super.handleRequest(request);
   }

   public static String getKeyLabel(String parameters) {
      return Pop3RequestProtector.getKeyLabel(parameters);
   }
   
   public static byte[] generateKey(String parameters) {
      return Pop3RequestProtector.generateKey(parameters);
   }

}
