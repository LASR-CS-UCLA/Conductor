package FMG.Conductor.util;

public class SparseTable {

   private class Element {
      int index;
      Object data;
      Element next;

      Element(int index, Object data) {
         this.index = index;
         this.data = data;
         next = null;
      }
   }

   Element table = null;

   public void put(int index, Object data) {
      Element newItem = new Element(index, data);

      /* insert item at head of list */
      newItem.next = table;
      table = newItem;
   }

   public Object get(int index) {
      for (Element elem = table; elem != null; elem = elem.next) {
         if (elem.index == index) {
            return elem.data;
         }
      }
      return null;
   }

   public void remove(int index) {
      if (table.index == index) {
         table = table.next;
      } else {
         for (Element elem = table; elem.next != null; elem = elem.next) {
            if (elem.next.index == index) {
               elem.next = elem.next.next;
            }
         }
      }
   }
}
