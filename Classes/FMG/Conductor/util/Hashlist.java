package FMG.Conductor.util;

import java.util.Hashtable;

public class Hashlist {
   protected Hashtable table = new Hashtable();
   protected Object dummy = new Object();

   public void addElement(Object elem) {
      table.put(elem, dummy);
   }

   public void removeElement(Object elem) {
      table.remove(elem);
   }

   public boolean isElement(Object elem) {
      return table.containsKey(elem);
   }
}
