package FMG.Conductor.net;

import java.io.*;
import java.util.zip.DataFormatException;
import java.util.*;

import FMG.Conductor.comm.NodeID;

public class RouteTable {

   private class RouteEntry {
      String iface;
      long dest;
      long gateway;
      long mask;

      /* parse the line to get the entry */
      RouteEntry(String line) throws DataFormatException {
         try {
            StringTokenizer st = new StringTokenizer(line);

            iface = st.nextToken();
            dest = parseAddress(st.nextToken());
            gateway = parseAddress(st.nextToken());
            st.nextToken();                            /* skip flags */
            st.nextToken();                            /* skip ref count */
            st.nextToken();                            /* skip use */
            st.nextToken();                            /* skip metric */
            mask = parseAddress(st.nextToken());
         } catch (NoSuchElementException e) {
            throw new DataFormatException();
         } catch (NumberFormatException e) {
            throw new DataFormatException();
         }
      }

      private void swapBytes(byte[] bytes, int pos1, int pos2) {
         byte tmp;
         tmp = bytes[pos1];
         bytes[pos1] = bytes[pos2];
         bytes[pos2] = tmp;
      }

      private void makeHostByteOrder(byte[] bytes) {
         /* KLUDGE: assumes Intel byte ordering */
         swapBytes(bytes, 0, 6);
         swapBytes(bytes, 1, 7);
         swapBytes(bytes, 2, 4);
         swapBytes(bytes, 3, 5);
      }

      int hexValue(byte b) throws NumberFormatException {
         if ((b >= '0') && (b <= '9')) {
            return (b - '0');
         }

         if ((b >= 'a') && (b <= 'f')) {
            return (b - 'a' + 10);
         }

         if ((b >= 'A') && (b <= 'F')) {
            return (b - 'A' + 10);
         }

         throw new NumberFormatException();
      }

      long parseAddress(String stringRep) throws NumberFormatException {
         byte[] bytes = stringRep.getBytes();

         if (bytes.length != 8) {
            throw new NumberFormatException();
         }

         makeHostByteOrder(bytes);

         long res = 0;
         for (int i = 0; i<8; i++) {
            res = hexValue(bytes[i]) + (res*16);
         }

         return res;
      }

      boolean matchesAddr(long addr) {
         return ((addr & mask) == dest);
      }

      boolean isPreferredOver(RouteEntry other) {
         /* prefer longer bit sequences */
         return ((mask & other.mask) == other.mask);
      }
   }

   Vector entries = new Vector();

   public RouteTable() throws IOException {
      refresh();
   }

   public void refresh() throws IOException {
      entries.removeAllElements();
      BufferedReader input = new BufferedReader(
                                new FileReader("/proc/net/route"));
      input.readLine(); /* skip the header line */
      try {
         while (true) {
            entries.addElement(new RouteEntry(input.readLine()));
         }
      } catch (DataFormatException e) {
        throw new IOException();
      } catch (EOFException e) {
      } catch (IOException e) {
         throw e;
      } finally {
         try {
            input.close();
         } catch (IOException ignore) {}
      }
   }

   protected RouteEntry getBestEntry(NodeID node) {
      RouteEntry best = null;
      int len = entries.size();
      long addr = node.longValue();

      for (int i=0; i<len; i++) {
         RouteEntry re = (RouteEntry) entries.elementAt(i);
         if (re.matchesAddr(addr) && 
             ((best == null)  || (re.isPreferredOver(best)))) {
            best=re;
         }
      }

      return best;
   }

   public String getInterfaceFor(NodeID node) {
      RouteEntry best = getBestEntry(node);

      if (best == null) {
         return null;
      } else {
         return best.iface;
      }
   }

   public NodeID getGatewayTo(NodeID node) {
      RouteEntry best = getBestEntry(node);

      if (best == null) {
         return null;
      } else {
         return new NodeID(best.gateway);
      }
   }
}
