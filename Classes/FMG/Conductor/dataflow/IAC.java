package FMG.Conductor.dataflow;

import FMG.Conductor.comm.ConnID;
import java.util.Hashtable;

/**
 * The IAC class provides a primitive form a Intra-Adaptor Communication.
 * Communication takes the form of objects.  An object handle can be stored
 * into the an IAC object with an associated key.  The key is simply a
 * string which has meaning only to the user.  Object handles can then
 * be retreived by the same or a different entity.  Both blocking and
 * non-blocking retreival methods are provided.
 * <p>
 * The IAC class also maintains one IAC object as a node-golbal communication
 * mechanism.  It is created at initialization time.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.9 $
 */
public class IAC {

   /** The stream-global IAC object */
   private static IAC nodeIAC = new IAC();

   /** The data stored in an IAC instance, indexed by user-slected strings */
   private Hashtable entries = new Hashtable();

   /**
    * Get the global IAC object.
    * @return The IAC object global to all streams.
    */
   static IAC getNodeIAC() {
      return nodeIAC;
   }

   /**
    * Get an object that was previously recorded under this key string.
    * If no such value was recorded, null is returned.
    * @param key The key used to store the desired object.
    * @return The object stored under the desired key, or null if there is
    *         no such beast.
    */
   public Object lookup(String key) {
      return entries.get(key);
   }

   /**
    * Get an object that was previously recorded under this key string.
    * If no such value has yet been recorded, wait for it to be recorded.
    * @param key The key used to store the desired object.
    * @return The object stored under the desired key.
    * @exception java.lang.InterruptedException if the thread is interrupted
    *                                           while blocked waiting on a 
    *                                           particular key.
    */
   public synchronized Object waitFor(String key) throws InterruptedException {
      while (true) {
         Object entry = entries.get(key);
         if (entry != null) {
            return entry;
         }
         wait();
      }
   }

   /**
    * Store an object under a particular key.  Notify all threads that might
    * be waiting for an object to be stored under this key.
    * @param key The key for storage and retreival
    * @param o The object to store
    * @return No return value.
    */
   public synchronized void store(String key, Object o) {
      entries.put(key, o);
      notifyAll();
   }

   /**
    * Store an object under a particular key.  Only overwrite existing
    * objects if the overwrite parameter is true.  Notify all threads that
    * might be waiting for an object to be stored under this key.
    * @param key The key for storage and retreival
    * @param o The object to store
    * @param overwrite Indicates whether to overwrite an existing value
    * @return No return value.
    */
   public synchronized void store(String key, Object o, boolean overwrite) {
      if (entries.containsKey(key) && ! overwrite) {
         return;
      }

      store(key, o);
   }

   /**
    * Remove an object stored under a particular key.
    * @return No return value.
    */
   public void remove(String key) {
      entries.remove(key);
   }
}
