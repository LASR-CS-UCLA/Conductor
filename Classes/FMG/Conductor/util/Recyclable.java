package FMG.Conductor.util;

public class Recyclable {
   private int handles = 1;
   private Recycler recycler;

   void setRecycler(Recycler r) {
      recycler = r;
   }

   // prevent this object from being recycled
   public final void retain() {
      handles++;
   }

   public final void recycle() {
      if (recycler == null) {
         throw new RuntimeException("Attempt to recycle object not " + 
                                    "created by a recycler");
      }

      if (handles == 1) {
         recycling();
         recycler.reclaim(this);
      } else {
         handles--;
      }
   }

   // method called for cleanup just before object is reclaimed
   public void recycling() {
   }

}
