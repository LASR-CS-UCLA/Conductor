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
 * Each stream has two IAC tables it may choose to query.  There is a global
 * IAC table intended for use across all streams.  It is created at 
 * initialization time.  There is also a IAC assocaited with each stream.
 * The IAC class keeps track of the stream-specific IAC objects.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.7 $
 */
public class IAC {

   /** The stream-global IAC object */
   private static IAC nodeIAC = new IAC();

   /** A list of IAC objects, indexed by connection ID */
   private static Hashtable IAClist = new Hashtable();

   /** The data stored in an IAC instance, indexed by user-slected strings */
   private Hashtable entries = new Hashtable();

   /**
    * Get the IAC object for a particular stream.  If one doesn't already
    * exist, create it.
    * <p>
    * Note that to prevent an adaptor from gaining access to the data of
    * other streams, this method must be package accessible only.
    * @param connID The connection id of the stream we're interested in.
    * @return The IAC object for the specified stream.
    */
   public static synchronized IAC getStreamIAC(ConnID connID) {
// TODO: this should not be public!!!
      IAC ret = (IAC) IAClist.get(connID);

      if (ret == null) {
         ret = new IAC();
         IAClist.put(connID, ret);
      }

      return ret;
   }

   /**
    * Get the global IAC object.
    * @return The IAC object global to all streams.
    */
   static IAC getNodeIAC() {
      return nodeIAC;
   }

   /**
    * Get rid of the IAC object for a stream.  Presumably, this stream is 
    * going away.
    * @param connID The id of the connection we no longer need an IAC for.
    */
   static void removeStreamIAC(ConnID connID) {
      IAClist.remove(connID);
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
    * @return No return value.
    */
   public synchronized void store(String key, Object o) {
      entries.put(key, o);
      notifyAll();
   }

   /**
    * Remove an object stored under a particular key.
    * @return No return value.
    */
   public void remove(String key) {
      entries.remove(key);
   }
}
