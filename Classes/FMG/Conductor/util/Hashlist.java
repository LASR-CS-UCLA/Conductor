package FMG.Conductor.util;

import java.util.Hashtable;
import java.util.Enumeration;

/**
 * This class provides a list of items whose membership can be checked
 * with the speed of a hash lookup.  Elements should implement the
 * <code>hashCode</code> and <code>equals</code> methods.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.3 $
 */

public class Hashlist {
   /** A hash table that stores the entries as keys to the table. */
   protected Hashtable table = new Hashtable();

   /** A dummy object stored in the hashtable under each key. */
   private Object dummy = new Object();

   /**
    * Add a new element to the hash list.  Elements should implement the 
    * <code>hashCode</code> and <code>equals</code> methods.
    * @param elem The new element to add.
    * @return No return value.
    */
   public void addElement(Object elem) {
      table.put(elem, dummy);
   }

   /**
    * Remove a previously added element from the list.
    * @param elem The new element to remove.
    * @return No return value.
    */
   public void removeElement(Object elem) {
      table.remove(elem);
   }

   /**
    * Determine if the given element is in the list.
    * @param elem The new element to look for.
    * @return True iff the given element is currently in the list.
    */
   public boolean isElement(Object elem) {
      return table.containsKey(elem);
   }

   /**
    * Remove all elements from the hashlist, leaving an empty hashlist.
    * @return No return value.
    */
   public void removeAllElements() {
      Enumeration e = table.elements();
      while (e.hasMoreElements()) {
         table.remove(e.nextElement());
      }
   }
}
