package FMG.Conductor.util;

public class ExternalInfo {

   static {
      System.loadLibrary("condutil");
   }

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

   public static int getServicePort(String name) {
      if (name.length() == 0) {
         return -1;
      }

      if (isNumber(name)) {
         return Integer.parseInt(name);
      }

      return doServiceLookup(name);
   }

   private static native int doServiceLookup(String name);

}
