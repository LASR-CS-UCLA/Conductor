package FMG.Conductor.monitor.basic;

import java.io.*;
import java.net.*;
import java.util.Hashtable;

import FMG.Conductor.comm.NodeID;
import FMG.Conductor.Conductor;
import FMG.Conductor.util.Debug;

class ProbeHandler extends Thread {

   private class FirstPacketInfo {
      long sendTime;
      long receiveTime;
      int seqNum;

      FirstPacketInfo(int seqNum, long sendTime, long receiveTime) {
         this.sendTime = sendTime;
         this.receiveTime = receiveTime;
         this.seqNum = seqNum;
      }
   }

   Hashtable firstPacketHistory = new Hashtable();
   BasicMonitor monitor;

   NodeID thisNode = NodeID.getNewLocalID();

   DatagramSocket s;
   private ByteArrayOutputStream baos = new ByteArrayOutputStream();
   private DataOutputStream dos = new DataOutputStream(baos);

   static final int MONITOR_PORT = 
                Conductor.getIntProperty("BasicMonitor.MonitorPort", 4447);
   static final int MAX_PACKET_LEN = 200;

   static void createAndStart(BasicMonitor monitor) {
      (new ProbeHandler(monitor)).start();
   }

   protected ProbeHandler(BasicMonitor monitor) {
      this.monitor = monitor;
   }

   protected void handleFirstProbe(DataInputStream dis, long receiveTime) {
      try {
         NodeID sourceNode = new NodeID();
         sourceNode.readSelf(dis);
         int probeId = dis.readInt();
         long sentTime = dis.readLong();

System.out.println("Got first probe from " + sourceNode);

         firstPacketHistory.put(sourceNode, 
                                new FirstPacketInfo(probeId, 
                                                    sentTime, receiveTime));
      } catch (IOException e) {
         if (Debug.level > Debug.WARNING) {
            Debug.println("Warning: failed reading probe packet");
         }
      }
   }

   protected void handleSecondProbe(DataInputStream dis, long receiveTime) {
      try {
         NodeID sourceNode = new NodeID();
         sourceNode.readSelf(dis);
         int probeId = dis.readInt();
         long sentTime = dis.readLong();

System.out.println("Got second probe from " + sourceNode);

         FirstPacketInfo savedInfo = 
                     (FirstPacketInfo) firstPacketHistory.remove(sourceNode);
         if ((savedInfo != null) && (probeId == savedInfo.seqNum)) {
            baos.reset();
            dos.write(3);                                  /* send response */
            thisNode.writeSelf(dos);
            dos.writeLong(savedInfo.sendTime);
            dos.writeLong(receiveTime - savedInfo.receiveTime);

System.out.println("Sending ack to " + sourceNode);

            byte[] buf = baos.toByteArray();
            s.send(new DatagramPacket(buf, buf.length, 
                                      sourceNode.getAddress(), MONITOR_PORT));
         }
      } catch (IOException e) {
         if (Debug.level > Debug.WARNING) {
            Debug.println("Warning: failed reading probe packet");
         }
      }
   }

   protected void handleProbeAck(DataInputStream dis, long receiveTime) {
      try {
         NodeID sourceNode = new NodeID();
         sourceNode.readSelf(dis);
         long origSentTime = dis.readLong();
         long interPacketTime = dis.readLong();

System.out.println("Got probe ack from " + sourceNode);

         //     give results to monitor
         monitor.handleProbeResults(sourceNode, 
                                    receiveTime - origSentTime, 
                                    interPacketTime);
      } catch (IOException e) {
         if (Debug.level > Debug.WARNING) {
            Debug.println("Warning: failed reading probe packet");
         }
      }
   }

   public void run() {
      try {
         s = new DatagramSocket(MONITOR_PORT);
      } catch (IOException e) {
         System.err.println("Monitor couldn't get port");
         return;
      }

      byte[] buf = new byte[MAX_PACKET_LEN];
      ByteArrayInputStream bais = new ByteArrayInputStream(buf);
      DataInputStream dis = new DataInputStream(bais);
      DatagramPacket pack;

      while (true) {
         try {
            /* unfortunately, we can't re-use packets */
            pack = new DatagramPacket(buf, MAX_PACKET_LEN);

            bais.reset();
            s.receive(pack);

            long receiveTime = System.currentTimeMillis();

            switch (dis.read()) {
               case 1:
                  handleFirstProbe(dis, receiveTime);
                  break;
               case 2:
                  handleSecondProbe(dis, receiveTime);
                  break;
               case 3:
                  handleProbeAck(dis, receiveTime);
                  break;
            }
         } catch (IOException e) {
            if (Debug.level > Debug.WARNING) {
               Debug.println("Warning: failure receiving probe packet");
            }
         }
      }
   }

}
