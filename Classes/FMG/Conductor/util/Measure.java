package FMG.Conductor.util;

public final class Measure {
   public static boolean on = false;

   static {
      System.loadLibrary("condutil");
   }

   public static void turnOn() {
      on = true;
   }

   public static void println(String s) {
      System.out.print("MEASUREMENT");
      System.out.println(s);
   }

   public static native long getTime();
}
