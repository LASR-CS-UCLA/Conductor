package FMG.Conductor.util;

public class Debug {
   static int debugLevel;

   public static void setLevel(int level) {
      debugLevel = level;
   }

   public static void print(int level, String msg) {
      if (level <= debugLevel) {
         System.out.print(msg);
      }
   }

   public static void println(int level, String msg) {
      if (level <= debugLevel) {
         System.out.println(msg);
      }
   }

}
