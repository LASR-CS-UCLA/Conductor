package FMG.Conductor.net;

import java.io.*;
import java.net.*;

public class ServerSocketControl {

   static {
      System.loadLibrary("netctl");
   }

   public static native void addProxyPort(ServerSocket s, int port) 
                                                    throws IOException;
}
