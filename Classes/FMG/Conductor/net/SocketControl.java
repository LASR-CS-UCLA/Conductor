package FMG.Conductor.net;

import java.io.*;
import java.net.*;

public class SocketControl {

   static {
      System.loadLibrary("netctl");
   }

   public static void shutdown(InputStream is) throws IOException {
      if (is instanceof FileInputStream) {
         shutdownInputStream((FileInputStream) is);
      } else {
         throw new IOException("Invalid operation");
      }
   }

   public static void shutdown(OutputStream os) throws IOException {
      if (os instanceof FileOutputStream) {
         shutdownOutputStream((FileOutputStream) os);
      } else {
         throw new IOException("Invalid operation");
      }
   }

   public static void shutdownInput(Socket s) throws IOException {
      shutdownSock(s, 0);
   }

   public static void shutdownOutput(Socket s) throws IOException {
      shutdownSock(s, 1);
   }

   public static Socket createUnproxiedSocket(InetAddress destAddr, 
             int destPort) throws IOException {
      return createUnproxiedSocket(destAddr, destPort, null, 0);
   }


   protected static native void shutdownInputStream(FileInputStream is)
                                                    throws IOException;
   protected static native void shutdownOutputStream(FileOutputStream os)
                                                    throws IOException;
   protected static native void shutdownSock(Socket s, int mode) 
                                                    throws IOException;

   public static native Socket createUnproxiedSocket(InetAddress destAddr, 
                            int destPort, InetAddress srcAddr, int srcPort)
                                         throws IOException;

   public static native InetAddress getLocalAddress(Socket s);

   public static native int getLocalPort(Socket s);

   public static native InetAddress getPeerAddress(Socket s) throws IOException;

   public static native int getPeerPort(Socket s) throws IOException;
}
