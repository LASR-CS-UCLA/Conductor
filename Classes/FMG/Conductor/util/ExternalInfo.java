package FMG.Conductor.util;

/**
 * Obtain system information or other information external to Conductor.
 *
 * @author Mark Yarvis (yarvis@fmg.c.sucla.edu)
 * @version $Revision: 1.3 $
 */

public class ExternalInfo {

   /**
    * Load the utilities native library.
    */
   static {
      System.loadLibrary("condutil");
   }

   /**
    * Is this string a number?
    * @param s The string to test.
    * @return True iff the sting only contains decimal digits.
    */
   private static boolean isNumber(String s) {
      if (s.length() == 0) {
         return false;
      }

      byte[] buf = s.getBytes();

      for (int i=0; i<buf.length; i++) {
         if ((buf[i] < (byte) '0') || (buf[i] > (byte) '9')) {
            return false;
         }
      }

      return true;
   }

   /**
    * Obtain the port number associated with the given service name.  If 
    * the given string contains only a number, the number is simply parsed
    * and returned.  If any characters are in the name, it is looked up
    * using doServiceLookup().
    * @param name A string containint the name or number of a service port.
    * @return Either the numeric port number of the given service name, or
    *         -1 if no such service exists.
    */
   public static int getServicePort(String name) {
      if (name.length() == 0) {
         return -1;
      }

      if (isNumber(name)) {
         return Integer.parseInt(name);
      }

      return doServiceLookup(name);
   }

   /**
    * Use the native library function getservbyname() to obtain the port 
    * number for the given name.
    * @param name The name of the desired service.
    * @return Either the numeric port number of the given service name, or
    *         -1 if no such service exists.
    */
   private static native int doServiceLookup(String name);

   /**
    * Use the native library function getpwnam() to obtain a user's home 
    * directory
    * @param username The name of the desired user.
    * @return The home directory of that user or NULL if the user is not known.
    */
   public static native String getUserHomedir(String username);

}
