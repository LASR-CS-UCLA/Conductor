package FMG.ConductorExt.adaptors.tools;

import java.io.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.Debug;

/*
 * This class provides a glue between code that expects an InputStream and
 * the AdaptorWindow.  This allows code not written for Conductor to be
 * glued into an adaptor.  Typically this class is used together with
 * a WindowOutputStream.  Data from the window can be read via a 
 * WindowInputStream modified and then written back to the window using
 * a WindowOutputStream.  Because Conductor can't know what was done to
 * the stream, the data produced will be one big segment.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.10 $      
 */

public class WindowInputStream extends InputStream {

   protected AdaptorWindow window;
   protected BlockModPointer readPos;

   protected int bytesRead = 0;

   boolean isLimited = false;
   int bytesRemaining;

   WindowOutputStream os;

   public WindowInputStream(AdaptorWindow w, int pos) {
      super();
      window = w;
      readPos = new BlockModPointer();

      window.insertPointer(readPos);
      readPos.advance(pos);
      readPos.blockModStart();
   }

   void setOutputStream(WindowOutputStream os) {
      this.os = os;
   }

   public WindowInputStream(AdaptorWindow w, int pos, int distanceAllowed) {
      this(w, pos);
      isLimited = true;
      bytesRemaining = distanceAllowed;
   }

   public WindowInputStream(AdaptorWindow w, DataAccessPointer p) {
      super();
      window = w;

      readPos = new BlockModPointer();
      p.insertPointer(readPos);
      readPos.blockModStart();
   }

   public WindowInputStream(AdaptorWindow w, DataAccessPointer p, 
                                             int distanceAllowed) {
      this(w, p);
      isLimited = true;
      bytesRemaining = distanceAllowed;
   }

   BlockModPointer getPointer() {
      return readPos;
   }

   AdaptorWindow getWindow() {
      return window;
   }

   public int read() throws IOException {
      if (readPos == null) {
         return -1;
      }

      if (isLimited && (bytesRemaining <= 0)) {
         return -1;
      }

      if (window.countRemaining(readPos)==0) {
         try {
            window.expand();
         } catch (AsyncEventException e) {
            if (window.inputClosed()) {
               return -1;
            }

            if (window.switchPlanInWindow()) {
               throw new IOException();
            }
         }
      }

      byte ret = readPos.getByte(0);
      readPos.deleteBytes(1);
      bytesRead++;

      if (isLimited) {
         bytesRemaining--;

         if (Debug.on && (bytesRemaining < 0)) {
            Debug.println(Debug.ADAPTOR, Debug.WARNING, 
                          "WindowInputStream: overran input limit");
         }
      }

      return (ret & 0xff);
   }

   public int read(byte buf[], int bufOff, int bufLen) throws IOException {
      if (readPos == null) {
         return -1;
      }

      if (isLimited && (bytesRemaining <= 0)) {
         return -1;
      }

      getAvailableData();

      int dataLen = window.countRemaining(readPos);

      while (dataLen == 0) {
         if (window.inputClosed()) {
            return -1;
         }
         try {
            window.expand();
         } catch (AsyncEventException e) {
            if (window.switchPlanInWindow()) {
               throw new IOException();
            }
            if (window.inputClosed()) {
               return -1;
            }
            // if output closed, just go around again
         }

         dataLen = window.countRemaining(readPos);
      }

      // transfer the min of dataLen, bufLen, and bytesRemaining
      dataLen = (dataLen > bufLen ? bufLen : dataLen);
      if (isLimited) {
         dataLen = (dataLen > bytesRemaining ? bytesRemaining : dataLen);
      }

      readPos.getBytes(buf, bufOff, 0, dataLen);

      readPos.deleteBytes(dataLen);

      bytesRead += dataLen;

      if (isLimited) {
         bytesRemaining -= dataLen;

         if (Debug.on && (bytesRemaining < 0)) {
            Debug.println(Debug.ADAPTOR, Debug.WARNING, 
                          "WindowInputStream: overran input limit");
         }
      }

      return dataLen;
   }

   public long skip(long n) throws IOException {
      // TODO: fix this!!!
      if (n > Integer.MAX_VALUE) {
         throw new RuntimeException("Case not handled");
      }

      if (readPos == null) {
         return -1;
      }

      if (isLimited && (bytesRemaining <= 0)) {
         return -1;
      }

      if (isLimited) {
         // don't try to skip beyond where we're allowed to go
         n = (n > bytesRemaining ? bytesRemaining: n);
      }

      ensureSufficientBytes((int) n);

      int dataLen = window.countRemaining(readPos);

      // skip the min of dataLen, requested data to skip
      dataLen = (n<dataLen ? (int) n : dataLen);

      readPos.deleteBytes(dataLen);

      bytesRead += dataLen;

      if (isLimited) {
         bytesRemaining -= dataLen;

         if (Debug.on && (bytesRemaining < 0)) {
            Debug.println(Debug.ADAPTOR, Debug.WARNING, 
                          "WindowInputStream: overran input limit");
         }
      }

      return dataLen;
   }

   private final void ensureSufficientBytes(int needed) throws IOException {
      needed -= window.countRemaining(readPos);

      if (needed > 0) {
         try {
            window.expand(needed);
         } catch (AsyncEventException e) {
            if (window.switchPlanInWindow()) {
               throw new IOException();
            }
         }
      }
   }

   private final void getAvailableData() throws IOException {
      if (window.dataAvailable()) {
         try {
            window.expand(-1);
         } catch (AsyncEventException e) {
            if (window.switchPlanInWindow()) {
               throw new IOException();
            }
            // don't worry if the window is closed
         }
      }
   }

   public int available() throws IOException {
      if (readPos == null) {
         return -1;
      }

      getAvailableData();

      int available = window.countRemaining(readPos);

      // don't report more data than we're allowed to read
      if (isLimited) {
         available = (available > bytesRemaining ? bytesRemaining : available);
      }

      return available;
   }

   public void close() throws IOException {
      if (os.isClosed()) {
         os.cleanup();
      }
      readPos = null;
   }

   public boolean isClosed() {
      return (readPos == null);
   }

   public int bytesRead() {
      return bytesRead;
   }

}
