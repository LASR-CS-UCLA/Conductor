package FMG.Conductor.util;

public final class Debug {
   public static int level;

// TODO: clean up INFO and HANDLING levels and use DATA_DETAIL when appropriate

   /* levels above which these events are reported */
   public static final int RECYCLING = 1;
   public static final int SANITY_CHECK = 0;
   public static final int PATH_OPEN_CLOSE = 0;
   public static final int PATH_DATA = 2;
   public static final int ADAPTOR_OPEN_CLOSE = 1;
   public static final int ADAPTOR_DATA = 6;
   public static final int ADAPTOR_INFO = 3;
   public static final int DATAFLOW_OPEN_CLOSE = 2;
   public static final int DATAFLOW_MESSAGE_INFO = 3;
   public static final int DATAFLOW_MESSAGE_HANDLING = 4;
   public static final int DATA_DETAIL = 6;
   public static final int WARNING = 0;

   public static void setLevel(int newLevel) {
      level = newLevel;
   }

   public static void print(String msg) {
      System.out.print(msg);
      System.out.flush();
   }

   public static void println(String msg) {
      System.out.println(msg);
   }

   public static void timedPrintln(String msg) {
      System.out.print("%% ");
      System.out.print(System.currentTimeMillis());
      System.out.print(": ");
      System.out.println(msg);
   }

   public static void timedPrint(String msg) {
      System.out.print("%% ");
      System.out.print(System.currentTimeMillis());
      System.out.print(": ");
      System.out.print(msg);
   }

   public static String printableString(byte[] bytes, int first, int last) {
      StringBuffer sb = new StringBuffer(last - first + 1);
      for (int i=first; i<=last; i++) {
         sb.append(printableChar(bytes[i]));
      }
      return sb.toString();
   }

   public static char printableChar(byte b) {
      if ((b >= 32) && (b <= 126)) {
         return (char) b;
      } else {
         return '.';
      }
   }

}
