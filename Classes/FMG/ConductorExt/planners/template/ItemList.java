package FMG.Conductor.extensions.planners.template;

import java.util.*;

class ItemList {
   String[] items;

   ItemList(Hashtable source, String baseName) {
      Vector values = new Vector();
      for (int i=0; true; i++) {
         String val = (String) source.get(baseName + i);
         if (val == null) {
            break;
         }
         values.addElement(val);
      }

      items = new String[values.size()];
      values.copyInto(items);
   }

   String[] getItems() {
      return items;
   }

   boolean contains(String target) {
      for (int i=0; i<items.length; i++) {
         if (items[i].equals(target)) {
            return true;
         }
      }
      return false;
   }

   boolean containsAll(ItemList other) {
      for (int i=0; i<other.items.length; i++) {
         if (! contains(other.items[i])) {
            return false;
         }
      }
      return true;
   }

   int size() {
      return items.length;
   }

   String item(int i) {
      return items[i];
   }

   int getIndex(String target) {
      for (int i = 0; i< items.length; i++) {
         if (items[i].equals(target)) {
            return i;
         }
      }

      return -1;
   }
}
