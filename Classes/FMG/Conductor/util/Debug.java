package FMG.Conductor.util;

public class Debug {
   public static int level;

   /* levels above which these events are reported */
   public static final int RECYCLING = 1;
   public static final int SANITY_CHECK = 0;
   public static final int PATH_RECEIVED = 1;
   public static final int PATH_CLOSED = 0;
   public static final int ADAPTOR_OPEN_CLOSE = 1;
   public static final int ADAPTOR_DATA = 2;
   public static final int COMM_OPEN_CLOSE = 1;
   public static final int COMM_MESSAGE_HANDLING = 2;
   public static final int DATAFLOW_OPEN_CLOSE = 2;
   public static final int DATAFLOW_MESSAGE_HANDLING = 2;
   public static final int WARNING = 0;

   public static void setLevel(int newLevel) {
      level = newLevel;
   }

   public static void print(String msg) {
      System.out.print(msg);
   }

   public static void println(String msg) {
      System.out.println(msg);
   }

}
