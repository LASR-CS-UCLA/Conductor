package FMG.Conductor.monitor.basic;

import java.net.*;
import java.util.*;

import FMG.Conductor.comm.*;

class CommStats {

   private class StreamInfo {
      BasicMessageOutputStream stream;
      long bytesSoFar;

      private StreamInfo(BasicMessageOutputStream stream) {
         bytesSoFar = 0;
         this.stream = stream;
      }
   }

   Hashtable streamInfoTable = new Hashtable();
   NodeID nextNode = new NodeID();
   long lastLocalUpdate;

   protected int probeCount;

   CommStats(NodeID nextNode) {
      this.nextNode.copy(nextNode);
      lastLocalUpdate = System.currentTimeMillis();
   }

   void addStream(BasicMessageOutputStream newStream) {
      streamInfoTable.put(newStream, new StreamInfo(newStream));
   }

   void removeStream(BasicMessageOutputStream stream) {
      streamInfoTable.remove(stream);
   }

   void updateLocalInfo() {
      long currentTime = System.currentTimeMillis();
      long bytesWritten = 0;

      // fetch number of bytes written from all streams
      Enumeration e = streamInfoTable.elements();
      while (e.hasMoreElements()) {
         StreamInfo sti = (StreamInfo) e.nextElement();
         long current = sti.stream.bytesSent();
         bytesWritten = current - sti.bytesSoFar;
         sti.bytesSoFar = current;
      }

      System.out.println("Monitor: BW used to " + nextNode + " was " + 
                         (double) bytesWritten / 
                                  (currentTime - lastLocalUpdate));

      lastLocalUpdate = currentTime;
   }

   void updateWithProbeResults(long delay, long interPacketTime) {
      System.out.println("Monitor: probe results for " + nextNode + ":");
      System.out.println("      delay: " + delay + 
                         ", interpacket time: " + interPacketTime);
      // update for congestion, delay, and update loss
   }

   int probeCount() {
      return probeCount;
   }

   void incProbeCount() {
      probeCount++;
   }

   InetAddress nodeAddress() {
      return nextNode.getAddress();
   }

}
