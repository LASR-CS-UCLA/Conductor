package FMG.Conductor.monitor.basic;

import java.util.*;
import java.io.*;
import java.net.*;

import FMG.Conductor.util.Debug;
import FMG.Conductor.comm.*;
import FMG.Conductor.Conductor;
import FMG.Conductor.planning.messages.PlanningInfo;
import FMG.Conductor.monitor.EnvMonitor;

public class BasicMonitor extends EnvMonitor implements Runnable {

   public static final long PROBE_FREQ =
                     Conductor.getIntProperty("BasicMonitor.ProbeFreq", 20000);

   private Hashtable nextNodes = new Hashtable();
   private NodeID thisNode = NodeID.getNewLocalID();

   private ByteArrayOutputStream baos = new ByteArrayOutputStream();
   private DataOutputStream dos = new DataOutputStream(baos);

   public BasicMonitor() {
      ProbeHandler.createAndStart(this);
      (new Thread(this)).start();
   }

   public PlanningInfo getLocalInfo(ConnID connID, NodeID nodeID, 
                                    NodeID prevNode, NodeID nextNode, 
                                    boolean isPlanner, boolean isRoot) {
      return PlanningInfo.getNewMessage(connID, nodeID, prevNode, nextNode, 
                                        isPlanner, isRoot);
   }

   public synchronized void registerOutputStream(NodeID nextNode, 
                                    BasicMessageOutputStream outputStream) {
      CommStats nodeStats = (CommStats) nextNodes.get(nextNode);

System.out.println("Monitor: registering " + nextNode);

      if (nodeStats == null) {
         nodeStats = new CommStats(nextNode);
         nextNodes.put(nextNode, nodeStats);
      }

      nodeStats.addStream(outputStream);
   }

   public synchronized void unregisterOutputStream(
                                    BasicMessageOutputStream outputStream) {
      Enumeration statList = nextNodes.elements();
      while (statList.hasMoreElements()) {
         ((CommStats) statList.nextElement()).removeStream(outputStream);
      }
   }

   void handleProbeResults(NodeID sourceNode, long delay, 
                                              long interPacketTime) {
      ((CommStats) nextNodes.get(sourceNode)).
                        updateWithProbeResults(delay, interPacketTime);
   }

   protected DatagramPacket createProbe(CommStats nodeStats, int probeNum) {
      try {
         baos.reset();
         dos.write(probeNum);                                /* the probe # */
         thisNode.writeSelf(dos);                             /* my node id */
         dos.writeInt(nodeStats.probeCount());                  /* probe id */
         dos.writeLong(System.currentTimeMillis());           /* probe time */
         byte[] buf = baos.toByteArray();
         return new DatagramPacket(buf, buf.length, 
                                   nodeStats.nodeAddress(), 
                                   ProbeHandler.MONITOR_PORT);
      } catch (IOException e) {
         throw new RuntimeException("This shouldn't happen");
      }
   }

   protected void doProbe(DatagramSocket s, CommStats nodeStats) {
      try {
         s.send(createProbe(nodeStats, 1));
         s.send(createProbe(nodeStats, 2));
      } catch (IOException e) {
         if (Debug.level > Debug.WARNING) {
            Debug.println("Monitor: probe send failed.");
         }
      }

      nodeStats.incProbeCount();
   }

   public void run() {
      Random rand = new Random();
      DatagramSocket s;
      Thread myThread = Thread.currentThread();

      try {
         s = new DatagramSocket();
      } catch (IOException e) {
         throw new RuntimeException("This shouldn't happen");
      }

      while (true) {
         long startTime = System.currentTimeMillis();

         Enumeration nodeStats = nextNodes.elements();

         while (nodeStats.hasMoreElements()) {
            CommStats cs = (CommStats) nodeStats.nextElement();
            doProbe(s, cs);
            cs.updateLocalInfo();
         }

         // wait for next probe time
         try {
            /* probe freq +- a random element - time spent working */
            myThread.sleep(PROBE_FREQ
                           + (rand.nextLong() % (PROBE_FREQ / 10))
                           - (System.currentTimeMillis() - startTime));
         } catch (InterruptedException ignore) {}
      }
   }
}
