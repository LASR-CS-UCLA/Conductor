package FMG.Conductor.dataflow;

import FMG.Conductor.util.Direction;

public class Endpoint extends StreamElem {

   Direction dir;
   Direction otherDir;

   public Endpoint(Direction dir) {
      this.dir = dir;
      otherDir = dir.opposite();
   }

   public Endpoint(Endpoint opposite) {
      dir = opposite.otherDir;
      otherDir = opposite.dir;
      insert(opposite, otherDir);
   }

   public void proceed() {
      throw new RuntimeException("This shouldn't happen");
   }

   public boolean isBoundary() {
      return true;
   }

   public Direction flowDir() {
      return Direction.neutral;
   }

}
