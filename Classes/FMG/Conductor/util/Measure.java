package FMG.Conductor.util;

/**
 * The Measure class provides some useful functions for measuring the 
 * performance of the code.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.4 $
 */

public final class Measure {

   /** Indicates whether measurement is currently on or off.  It is 
    *  publically accessible so the code can check whether measurement is 
    *  turned on before calling costly functions (like println).
    */
   public static boolean on = false;

   /**
    * Load the native function implementations.
    */
   static {
      System.loadLibrary("condutil");
   }

   /**
    * Switches the status of measurement to on.
    */
   public static void turnOn() {
      on = true;
   }

   /**
    * Output a measurement checkpoint.  The timestamp will be the current time.
    * @param s The string which identifies this timestamp.
    * @return No return value.
    */
   public static void println(String s) {
      println(s, getTime());
   }

   /**
    * Output a measurement checkpoint with the given timestamp.
    * @param s The string which identifies this timestamp.
    * @param time A previously measured timestamp to use for this checkpoint.
    * @return No return value.
    */
   public static void println(String s, long time) {
      StringBuffer sb = new StringBuffer();

      sb.append("MEASUREMENT (");
      sb.append(time);
      sb.append(" ms): ");
      sb.append(s);

      System.out.println(sb.toString());
   }

   /**
    * Get the current time in milliseconds.  It is not clear whether this
    * is superior to System.getTimeMillis(), but it is convenient to roll it
    * into this class.
    * @return No return value.
    */
   public static native long getTime();
}
