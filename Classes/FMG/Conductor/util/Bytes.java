package FMG.Conductor.util;

/**
 * This class provides a variety of useful operations for bytes and byte 
 * arrays.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.1 $
 */

public abstract class Bytes {

   /**
    * Determine whether the given byte is whitespace.
    * @param b The byte in question.
    * @return True, iff the byte is a space or tab.
    */
   public static boolean isWhitespace(byte b) {
      return ((b == ' ') || (b == '\t'));
   }     

   /**
    * Perform a forward search of a byte array for whitespace (space or tab)
    * from the given starting position.
    * @param buf The array to search.
    * @param startPos The index of the first byte to test.
    * @return The position of the first whitespace at or after the given 
    *         starting position, or -1 if no whitespace is found.
    */
   public static int findWhitespace(byte[] buf, int startPos) {
     int pos = startPos;
     while (pos < buf.length) {
        if ((buf[pos]==' ') || (buf[pos]=='\t')) {
           return pos;
        }
        pos++;
     }
     return -1;
  }

   /**
    * Perform a forward search of a byte array for non-whitespace (anything
    * except space or tab) from the given starting position.
    * @param buf The array to search.
    * @param startPos The index of the first byte to test.
    * @return The position of the first whitespace at or after the given 
    *         starting position, or -1 if no non-whitespace is found.
    */
   public static int findNonWhitespace(byte[] buf, int startPos) {
      int pos = startPos;
      while (pos < buf.length) {
         if ((buf[pos]!=' ') && (buf[pos]!= '\t')) {
            return pos;
         }
         pos++;
      }
      return -1;
   }

   /**
    * Performa reverse search of a byte array for whitespace (space or tab)
    * from the given starting position.
    * @param buf The array to search.
    * @param startPos The index of the first byte to test.
    * @return The position of the first whitespace at or before the given 
    *         starting position, or -1 if no whitespace is found.
    */
   public static int revfindWhitespace(byte[] buf, int startPos) {
      int pos = startPos;
      while (pos > 0) {
         if ((buf[pos]==' ') || (buf[pos]=='\t')) {
            return pos;
         }
         pos--;
      }
      return -1;
   }

   /**
    * Perform a reverse search of a byte array for non-whitespace (anything
    * except space or tab) from the given starting position.
    * @param buf The array to search.
    * @param startPos The index of the first byte to test.
    * @return The position of the first whitespace at or before the given 
    *         starting position, or -1 if no non-whitespace is found.
    */
   public static int revfindNonWhitespace(byte[] buf, int startPos) {
      int pos = startPos;
      while (pos > 0) {
         if ((buf[pos]!=' ') && (buf[pos]!='\t')) {
            return pos;
         }
         pos--;
      }
      return -1;
   }

}
