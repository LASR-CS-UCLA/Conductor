package FMG.Conductor.extensions.adaptors.tools;

import java.io.*;
import FMG.Conductor.dataflow.*;

public class WindowInputStream extends InputStream {

   protected AdaptorWindow window;
   protected BlockModPointer readPos;

   protected int bytesRead = 0;

   public WindowInputStream(AdaptorWindow w, int pos) {
      super();
      window = w;
      readPos = new BlockModPointer();

      window.insertPointer(readPos);
      readPos.advance(pos);
      readPos.blockModStart();
   }

   public WindowInputStream(AdaptorWindow w, DataAccessPointer p) {
      super();
      window = w;

      readPos = new BlockModPointer();
      p.insertPointer(readPos);
      readPos.blockModStart();
   }

   BlockModPointer getPointer() {
      return readPos;
   }

   AdaptorWindow getWindow() {
      return window;
   }

   public int read() throws IOException {
      if (readPos == null) {
         throw new IOException("Already closed");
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
      return ret;
   }

   public int read(byte buf[], int bufOff, int bufLen) throws IOException {
      if (readPos == null) {
         throw new IOException("Already closed");
      }

      getAvailableData();

      int dataLen = window.countRemaining(readPos);

      if (dataLen == 0) {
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
         }

         dataLen = window.countRemaining(readPos);
      }

      // transfer the min of dataLen and bufLen
      dataLen = (dataLen > bufLen ? bufLen : dataLen);

      readPos.getBytes(buf, bufOff, 0, dataLen);

      readPos.deleteBytes(dataLen);

      bytesRead += dataLen;

      return dataLen;
   }

   public long skip(long n) throws IOException {
      // TODO: fix this!!!
      if (n > Integer.MAX_VALUE) {
         throw new RuntimeException("Case not handled");
      }

      ensureSufficientBytes((int) n);

      int dataLen = window.countRemaining(readPos);

      // skip the min of dataLen and requested data to skip
      dataLen = (n<dataLen ? (int) n : dataLen);

      readPos.deleteBytes(dataLen);

      bytesRead += dataLen;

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
            window.expand();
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
         throw new IOException("Already closed");
      }

      getAvailableData();

      return window.countRemaining(readPos);
   }

   public void close() throws IOException {
      readPos.blockModEnd();
      readPos.removeSelf();
      readPos = null;
   }

   public int bytesRead() {
      return bytesRead();
   }

}
