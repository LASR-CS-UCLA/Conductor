package FMG.Conductor.util;

/**
 * The Debug class is intended (surprise, surprise) to support debugging of
 * the system.  The system will, at any moment, be at a given debugging 
 * "level".  A number of constant values are specified which determin what
 * level of verbosity is needed before triggering debug output on particular
 * types of events.  Methods are then provided to help create the debugging
 * output.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.19 $
 */

public final class Debug {
   /**
    * Is debugging enabled (is it compiled in)?
    */
   public static final boolean on = true;

   /**
    * The current debug level of the system.
    */
   public static int level;

      /** The level above which recycling events are reported */
   public static final int RECYCLING = 1;
      /** The level above which sanity checks (ie, assert) are preformed */
   public static final int SANITY_CHECK = 0;
      /** The level above which debugging aids are turned on */
   public static final int DEBUG_AID = 0;
      /** The level above which general planning path info is reported */
   public static final int PATH_INFO = 1;
      /** The level above which planning path opens and closes are reported */
   public static final int PATH_OPEN_CLOSE = 1;
      /** The level above which planning path dataflow is logged */
   public static final int PATH_DATA = 2;
      /** The level above which adaptor starts and stops are reported */
   public static final int ADAPTOR_OPEN_CLOSE = 1;
      /** The level above which adaptor dataflow is reported */
   public static final int ADAPTOR_DATA = 6;
      /** The level above which adaptor status info is reported */
   public static final int ADAPTOR_INFO = 2;
      /** The level above which data path opens and closes are reported */
   public static final int DATAFLOW_OPEN_CLOSE = 2;
      /** The level above which data path info is reported */
   public static final int DATAFLOW_MESSAGE_INFO = 3;
      /** The level above which data path messages are logged */
   public static final int DATAFLOW_MESSAGE_HANDLING = 4;
      /** The level above which data path messages are logged in detail */
   public static final int DATA_DETAIL = 6;
      /** The level above which security actions are reported */
   public static final int SECURITY = 2;
      /** The level above which major plan formulation events are reported */
   public static final int PLANNING_INFO = 1;
      /** The level above which warning messages are produced */
   public static final int WARNING = 0;

   /**
    * Sets the current debugging level of the system.
    * @param newLevel The new debugging level.
    * @return No return value
    */
   public static void setLevel(int newLevel) {
      level = newLevel;
   }

   /**
    * Print the message if the current level is above the threshold.
    * @param threshold The verbosity threshold above which to print messages.
    * @param msg The string to print.
    * @return No return value
    */
   public static void print(int threshold, String msg) {
      if (level > threshold) {
         print(msg);
      }
   }

   /**
    * Prints the given string without adding a newline.
    * @param msg The string to print.
    * @return No return value
    */
   public static void print(String msg) {
      System.out.print(msg);
      System.out.flush();
   }

   /**
    * Print the message and a newline if the current level is above the 
    * threshold.
    * @param threshold The verbosity threshold above which to print messages.
    * @param msg The string to print.
    * @return No return value
    */
   public static void println(int threshold, String msg) {
      if (level > threshold) {
         println(msg);
      }
   }

   /**
    * Prints the given string with a newline at the end.
    * @param msg The string to print.
    * @return No return value
    */
   public static void println(String msg) {
      System.out.println(msg);
   }

   /**
    * Print the message with a timestamp and a newline if the current level 
    * is above the threshold.
    * @param threshold The verbosity threshold above which to print messages.
    * @param msg The string to print.
    * @return No return value
    */
   public static void timedPrintln(int threshold, String msg) {
      if (level > threshold) {
         timedPrintln(msg);
      }
   }

   /**
    * Prints the given string with a timestamp at the beginning and newline 
    * at the end.
    * @param msg The string to print.
    * @return No return value
    */
   public static void timedPrintln(String msg) {
      System.out.print("%% ");
      System.out.print(System.currentTimeMillis());
      System.out.print(": ");
      System.out.println(msg);
   }

   /**
    * Print the message with a timestamp if the current level 
    * is above the threshold.
    * @param threshold The verbosity threshold above which to print messages.
    * @param msg The string to print.
    * @return No return value
    */
   public static void timedPrint(int threshold, String msg) {
      if (level > threshold) {
         timedPrint(msg);
      }
   }

   /**
    * Prints the given string with a timestamp at the beginning but without
    * a newline at the end.
    * @param msg The string to print.
    * @return No return value
    */
   public static void timedPrint(String msg) {
      System.out.print("%% ");
      System.out.print(System.currentTimeMillis());
      System.out.print(": ");
      System.out.print(msg);
   }

   /**
    * Creates a string, containing only printable characters, from the
    * given byte array.  Non-printable characters will be mapped to a period.
    * @param bytes The source byte array.
    * @param first The position of the first byte to copy.
    * @param last The position of the last byte to copy.
    * @return A new string object representing the specified segment of the
    *         input byte array.
    */
   public static String printableString(byte[] bytes, int first, int last) {
      StringBuffer sb = new StringBuffer(last - first + 1);
      for (int i=first; i<=last; i++) {
         sb.append(printableChar(bytes[i]));
      }
      return sb.toString();
   }

   /**
    * Returns a printable character representing given byte.  If the input 
    * byte represents a non-pritable character, a "period" character is 
    * returned.  Otherwise, the byte is cast to a character.
    * @param b The byte to make printable.
    * @return A character representation of the input byte.
    */
   public static char printableChar(byte b) {
      if ((b >= 32) && (b <= 126)) {
         return (char) b;
      } else {
         return '.';
      }
   }

}
