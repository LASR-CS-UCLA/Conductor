package FMG.Conductor.net;

import java.io.*;
import java.net.*;

public class SocketOps {

   /**
    * Load the native code.
    */
   static {
      System.loadLibrary("condnet");
   }

   /**
    * Performs a half-close on the input side of the file or socket
    * associated with this input stream.  This only works on FileInputStream
    * objects, but it's more convenient to pass an InputStream here.
    * @param is The input stream of the file or socket to shut down.
    * @return No return value
    * @exception java.io.IOException if the input stream is not a
    *                                FileInputStream or if the shutdown()
    *                                call returns an error
    **/
   public static void shutdown(InputStream is) throws IOException {
      if (is instanceof FileInputStream) {
         shutdownInputStream((FileInputStream) is);
      } else {
         throw new IOException("Invalid operation");
      }
   }

   /**
    * Performs a half-close on the output side of the file or socket
    * associated with this input stream.  This only works on FileOutputStream
    * objects, but it's more convenient to pass an OutputStream here.
    * @param is The output stream of the file or socket to shut down.
    * @return No return value
    * @exception java.io.IOException if the input stream is not a
    *                                FileOutputStream or if the shutdown()
    *                                call returns an error
    **/
   public static void shutdown(OutputStream os) throws IOException {
      if (os instanceof FileOutputStream) {
         shutdownOutputStream((FileOutputStream) os);
      } else {
         throw new IOException("Invalid operation");
      }
   }

   /**
    * Performs a half-close on the input side of a socket.
    * @param is The socket to shut down.
    * @return No return value
    * @exception java.io.IOException if the shutdown() call returns an error
    **/
   public static void shutdownInput(Socket s) throws IOException {
      shutdownSock(s, 0);
   }

   /**
    * Performs a half-close on the output side of a socket.
    * @param is The socket to shut down.
    * @return No return value
    * @exception java.io.IOException if the shutdown() call returns an error
    **/
   public static void shutdownOutput(Socket s) throws IOException {
      shutdownSock(s, 1);
   }

   /**
    * Performs a half-close on the input side of the file or socket
    * associated with this input stream.
    * @param is The input stream of the file or socket to shut down.
    * @return No return value
    * @exception java.io.IOException if the shutdown() call returns an error
    **/
   protected static native void shutdownInputStream(FileInputStream is)
                                                    throws IOException;

   /**
    * Performs a half-close on the output side of the file or socket
    * associated with this input stream.
    * @param is The output stream of the file or socket to shut down.
    * @return No return value
    * @exception java.io.IOException if the shutdown() call returns an error
    **/
   protected static native void shutdownOutputStream(FileOutputStream os)
                                                    throws IOException;

   /**
    * Performs a half-close on a socket.
    * @param is The socket to shut down.
    * @param how As in the shutdown() system call, 0 for input, 1 for
    *             output, 2 for both.
    * @return No return value
    * @exception java.io.IOException if the shutdown() call returns an error
    **/
   protected static native void shutdownSock(Socket s, int how)
                                                    throws IOException;

   public static native void setInputBuffer(Socket s, int size) 
                                                    throws IOException;

   public static native void setOutputBuffer(Socket s, int size) 
                                                    throws IOException;

}
