package FMG.Conductor.util;

public class LLElem extends Recyclable {
   /* 
    * subclasses should only read the next and prev pointers
    * direct access is provided for efficiency only
    */
   protected LLElem next;
   protected LLElem prev;

   private static Recycler recycler = new Recycler(LLElem.class);

   /* insert newElem after self */
   public void insertAfter(LLElem newElem) {
      if (next != null) {
         next.prev = newElem;
         newElem.next = next;
      }
      newElem.prev = this;
      next = newElem;
   }

   /* insert newElem before self */
   public void insertBefore(LLElem newElem) {
      if (prev != null) {
         prev.next = newElem;
         newElem.prev = prev;
      }
      newElem.next = this;
      prev = newElem;
   }


   public void removeSelf() {
      if (prev != null) {
         prev.next = next;
      }

      if (next != null) {
         next.prev = prev;
      }

      next = null;
      prev = null;
   }

   public void swapWithNext() {
      LLElem target = next;

      if (target == null) {
         throw new RuntimeException("Can't swap with null element");
      }

      /* fix my next to be what target's used to be */
      next = target.next;
      if (next != null) {
         next.prev = this;
      }

      /* fix target's prev to what mine used to be */
      target.prev = prev;
      if (prev != null) {
         prev.next = target;
      }

      /* fix pointers to each other */
      target.next = this;
      prev = target;
   }

   public void swapWithPrev() {
      LLElem target = prev;

      /* fix my prev to what target's used to be */
      prev = target.prev;
      if (prev != null) {
         prev.next = this;
      }

      /* fix target's next to what mine used to be */
      target.next = next;
      if (next != null) {
         next.prev = target;
      }

      /* fix pointers to each other */
      target.prev = this;
      next = target;
   }
}
