package FMG.Conductor.dataflow;

import FMG.Conductor.comm.ConnID;
import java.util.Hashtable;

/* Inter-Adaptor Communication */
public class IAC {

   private static IAC nodeIAC = new IAC();
   private static Hashtable IAClist = new Hashtable();

   private Hashtable entries = new Hashtable();

   static synchronized IAC getStreamIAC(ConnID connID) {
      IAC ret = (IAC) IAClist.get(connID);

      if (ret == null) {
         ret = new IAC();
         IAClist.put(connID, ret);
      }

      return ret;
   }

   static IAC getNodeIAC() {
      return nodeIAC;
   }

   static void removeStreamIAC(ConnID connID) {
      IAClist.remove(connID);
   }

   public Object lookup(String key) {
      return entries.get(key);
   }

   public synchronized Object waitFor(String key) throws InterruptedException {
      while (true) {
         Object entry = entries.get(key);
         if (entry != null) {
            return entry;
         }
         wait();
      }
   }

   public synchronized void store(String key, Object o) {
      entries.put(key, o);
      notifyAll();
   }

   public void remove(String key) {
      entries.remove(key);
   }
}
