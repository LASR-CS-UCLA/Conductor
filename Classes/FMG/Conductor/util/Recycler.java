package FMG.Conductor.util;

import java.util.Vector;

public class Recycler {
   Vector cache = new Vector();
   Class objectClass;

   public Recycler(Class objectClass) {
      this.objectClass = objectClass;
   }

   public Object getOne() {
      if (cache.isEmpty()) {
         try {
            return objectClass.newInstance();
         } catch (InstantiationException e) {
            throw new RuntimeException("Could not instantiate class " + 
                                       objectClass + ": " + e);
         } catch (IllegalAccessException e) {
            throw new RuntimeException("Could not instantiate class " + 
                                       objectClass + ": " + e);
         }
      } else {
         Object o = cache.firstElement();
         cache.removeElementAt(0);
         return o;
      }
   }

   public void reclaim(Object o) {
      cache.addElement(o);
   }
}
