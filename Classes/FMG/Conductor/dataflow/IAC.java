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

   public void store(String key, Object o) {
      entries.put(key, o);
   }

   public void remove(String key) {
      entries.remove(key);
   }
}
