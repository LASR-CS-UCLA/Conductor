package FMG.Conductor.net;

import java.io.*;

public class FWControl {

   static {
      System.loadLibrary("netctl");
   }

   public static void addTCPProxy(int destPort, int proxyPort) 
                                                     throws IOException {
      addProxy(destPort, proxyPort, true);
   }

   public static void addUDPProxy(int destPort, int proxyPort) 
                                                     throws IOException {
      addProxy(destPort, proxyPort, false);
   }

   public static native void addProxy(int destPort, int proxyPort, 
                                        boolean isTCP) throws IOException;

   public static void delTCPProxy(int destPort, int proxyPort) 
                                                     throws IOException {
      delProxy(destPort, proxyPort, true);
   }

   public static void delUDPProxy(int destPort, int proxyPort) 
                                                     throws IOException {
      delProxy(destPort, proxyPort, true);
   }

   public static native void delProxy(int destPort, int proxyPort, 
                                        boolean isTCP) throws IOException;

   public static native void resetInputFW() throws IOException;
}
