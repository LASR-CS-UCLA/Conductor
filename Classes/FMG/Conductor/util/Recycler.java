package FMG.Conductor.util;

import java.util.Vector;

public class Recycler {
   protected Vector cache = new Vector();
   protected Class objectClass;

   // for debugging only
   private int instanceCount = 0;
   private int instance100s = 0;

   public Recycler(Class objectClass) {
      if (Debug.level > Debug.SANITY_CHECK) {
         for (Class c = objectClass; 
              (c != null) && !c.equals(Recyclable.class); 
              c = c.getSuperclass());
         if (objectClass == null) {
            throw new RuntimeException("Recycler can only accept " + 
                                       "subclasses of Recyclable.");
         }
      }

      this.objectClass = objectClass;
   }

   public Recyclable getOne() {
      if (cache.isEmpty()) {
         try {

            // for debugging only
            if (Debug.level >= Debug.RECYCLING) {
               if (++instanceCount >= 100) {
                  instanceCount=0;
                  instance100s++;
                  Debug.println("" + instance100s + "00 instances of " +
                                     objectClass + " created");
               }
            }

            Recyclable r = (Recyclable) objectClass.newInstance();
            r.setRecycler(this);
            return r;
         } catch (InstantiationException e) {
            throw new RuntimeException("Could not instantiate class " + 
                                       objectClass + ": " + e);
         } catch (IllegalAccessException e) {
            throw new RuntimeException("Could not instantiate class " + 
                                       objectClass + ": " + e);
         }
      } else {
         Recyclable o = (Recyclable) cache.firstElement();
         cache.removeElementAt(0);
         return o;
      }
   }

   public void reclaim(Recyclable o) {
      cache.addElement(o);
   }
}
