package FMG.Conductor.util;

import java.util.Vector;

public final class Recycler {
   protected Vector cache = new Vector();
   protected Class objectClass;

   protected boolean hasLimit = false;
   protected int instanceLimit;
   protected int instanceCount = 0;

   // for debugging only
   private int debugCount = 0;
   private int debug100s = 0;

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

   public Recycler(Class objectClass, int instanceLimit) {
      this(objectClass);
      hasLimit = true;
      this.instanceLimit = instanceLimit;
   }

   private Recyclable createOne() {
      try {

         // for debugging only
         if (Debug.level >= Debug.RECYCLING) {
            if (++debugCount >= 100) {
               debugCount=0;
               debug100s++;
               Debug.println("" + debug100s + "00 instances of " +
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
   }

   public Recyclable getOne() {
      if (hasLimit) {
         synchronized (this) {
            while (true) {
               if (cache.isEmpty()) {
                  if (instanceCount < instanceLimit) {
                     instanceCount++;
                     return createOne();
                  } else {
                     try {
                        wait();
                     } catch (InterruptedException e) {}
                  }
               } else {
                  Recyclable o = (Recyclable) cache.firstElement();
                  cache.removeElementAt(0);
                  return o;
               }
            }
         }
      } else {
         if (cache.isEmpty()) {
            return createOne();
         } else {
            Recyclable o = (Recyclable) cache.firstElement();
            cache.removeElementAt(0);
            return o;
         }
      }
   }

   public void reclaim(Recyclable o) {
      if (hasLimit) {
         synchronized (this) {
            cache.addElement(o);
            notify();
         }
      } else {
         cache.addElement(o);
      }
   }
}
