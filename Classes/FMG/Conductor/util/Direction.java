package FMG.Conductor.util;

public class Direction {

   public static Direction up = new Direction(true);
   public static Direction down = new Direction(false);

   private boolean isUp;

   private Direction(boolean isUp) {
      this.isUp = isUp;
   }

   public boolean isUp() {
      return isUp;
   }

   public boolean isDown() {
      return !isUp;
   }

   public Direction reverse() {
      return (isUp ? down : up);
   }

   public boolean equals(Direction other) {
      return (isUp == other.isUp);
   }

   public String toString() {
      return (isUp ? "up" : "down");
   }

}
