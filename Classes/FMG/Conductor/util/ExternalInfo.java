package FMG.Conductor.util;

/**
 * Obtain system information or other information external to Conductor.
 *
 * @author Mark Yarvis (yarvis@fmg.c.sucla.edu)
 * @version $Revision: 1.6 $
 */

public class ExternalInfo {

   /**
    * Load the utilities native library.
    */
   static {
      System.loadLibrary("condutil");
      System.loadLibrary("crypt");
      System.loadLibrary("crypto");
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
    * <p>
    * TODO: this should be able to be private soon.
    * @param username The name of the desired user.
    * @return The home directory of that user or NULL if the user is not known.
    */
   public static native String getUserHomedir(String username);

   /**
    * Verify that username is a valid user of the system and that his 
    * password is the given password.
    * @param username The name of the user to verify.
    * @param password A guess as to the user's password.
    * @return true iff the given user is valid and has the given password.
    */
   static native boolean verifyPassword(String username, String password);

   /**
    * Get the uid for the named user.
    * @param username The name of a user of the system.
    * @return The uid for the named user, or -1 if no such user exists.
    */
   static native int getUsersID(String username);

   /**
    * Get the gid of the default group for the named user.
    * @param username The name of a user of the system.
    * @return The gid of the default group for the named user, 
    *         or -1 if no such user exists.
    */
   static native int getUsersDefaultGroup(String username);

}
