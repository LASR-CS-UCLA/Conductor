package FMG.Conductor.util;

public class LLElem extends Recyclable {
   /* 
    * subclasses should only read the next and prev pointers
    * direct access is provided for efficiency only
    */
   protected LLElem next;
   protected LLElem prev;

   private static Recycler recycler = new Recycler(LLElem.class);

   /* insert newElem (or list containing newElem) after self */
   public void insertAfter(LLElem newElem) {
      /* newElem may be a list, find first and last elem */
      LLElem first = newElem;
      while (first.prev != null) {
         first = first.prev;
      }
      LLElem last = newElem;
      while (last.next != null) {
         last = last.next;
      }

      /* now insert the list or element */
      if (next != null) {
         next.prev = last;
         last.next = next;
      }
      first.prev = this;
      next = first;
   }

   /* insert newElem (or list containing newElem) before self */
   public void insertBefore(LLElem newElem) {
      /* newElem may be a list, find first and last elem */
      LLElem first = newElem;
      while (first.prev != null) {
         first = first.prev;
      }
      LLElem last = newElem;
      while (last.next != null) {
         last = last.next;
      }

      if (prev != null) {
         prev.next = first;
         first.prev = prev;
      }
      last.next = this;
      prev = last;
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

   public void printReverseList() {
      LLElem p = this;
   
      // find start
      while (p.next != null) {
         p = p.next;  
      }

      Debug.print("[");

      // run through list
      while (p != null) {
         Debug.print("" + p);
         if (p.prev != null) {
            Debug.print(", ");
         }
         p = p.prev;
      }
   
      Debug.println("]");
   }

   public void printList() {
      LLElem p = this;
   
      // find start
      while (p.prev != null) {
         p = p.prev;  
      }

      Debug.print("[");

      // run through list
      while (p != null) {
         Debug.print("" + p);
         if (p.next != null) {
            Debug.print(", ");
         }
         p = p.next;
      }
   
      Debug.println("]");
   }

}
