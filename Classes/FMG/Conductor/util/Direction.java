package FMG.Conductor.util;

import java.io.*;

public final class Direction {

   private static final int UP = 0;
   private static final int DOWN = 1;
   private static final int NEUTRAL = 2;

   public static Direction up = new Direction(UP);
   public static Direction down = new Direction(DOWN);
   public static Direction neutral = new Direction(NEUTRAL);

   private int dir;

   private Direction(int dir) {
      this.dir = dir;
   }

   public boolean isUp() {
      return (dir == UP);
   }

   public boolean isDown() {
      return (dir == DOWN);
   }

   public boolean isNeutral() {
      return (dir == NEUTRAL);
   }

   public Direction opposite() {
      return (dir == UP ? down : up);
   }

   public boolean equals(Direction other) {
      return (dir == other.dir);
   }

   public String toString() {
      switch (dir) {
         case UP: return "up";
         case DOWN: return "down";
         case NEUTRAL: return "neutral";
         default: throw new RuntimeException("This shouldn't happen");
      }
   }

   public static Direction readDir(DataInputStream is) throws IOException {
      int dir = is.readInt();

      switch (dir) {
         case UP: return up;
         case DOWN: return down;
         case NEUTRAL: return neutral;
         default: throw new RuntimeException("This shouldn't happen");
      }
   }

   public void writeSelf(DataOutputStream os) throws IOException {
      os.writeInt(dir);
   }

}
