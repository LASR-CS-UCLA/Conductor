package FMG.ConductorExt.adaptors.tools;
      
import java.io.*;
import FMG.Conductor.dataflow.*;

/*
 * This class provides a glue between code that expects an OutputStream and
 * the AdaptorWindow.  This allows code not written for Conductor to be
 * glued into an adaptor.  Typically this class is used together with
 * a WindowInputStream.  Data from the window can be read via a 
 * WindowInputStream modified and then written back to the window using
 * a WindowOutputStream.  Because Conductor can't know what was done to
 * the stream, the data produced will be one big segment.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.6 $      
 */

public class WindowOutputStream extends OutputStream {

   protected BlockModPointer writePos;
   protected AdaptorWindow window;

   private WindowInputStream is;

   private byte[] oneByte = new byte[1];

   protected boolean supressFlush = false;

   protected boolean autoFlush = true;

   protected int bytesWritten = 0;

   public WindowOutputStream(WindowInputStream is) {
      this.is = is;
      is.setOutputStream(this);
      writePos = is.getPointer();
      window = is.getWindow();
   }

   public void write(int b) throws IOException {
      oneByte[0]=(byte) b;
      writePos.insertBytes(oneByte, 0, 1);
      bytesWritten++;
      if (autoFlush) {
         flush();
      }
   }

   public void write(byte b[],
                     int off,
                     int len) throws IOException {
      writePos.insertBytes(b, off, len);
      bytesWritten+=len;
      if (autoFlush) {
         flush();
      }
   }

   public void flush() throws IOException {
      if (! supressFlush) {
         window.contract(writePos);
      }
   }

   public void setSupressFlush(boolean ToF) {
      supressFlush = ToF;
   }

   public void setAutoFlush(boolean ToF) {
      autoFlush = ToF;
   }

   public void close() throws IOException {
      if (is.isClosed()) {
         cleanup();
      }
      writePos = null;
   }

   void cleanup() throws IOException {
      writePos.blockModEnd();
      if (autoFlush) {
         flush();
      }
      writePos.removeSelf();
   }

   public boolean isClosed() {
      return (writePos == null);
   }

   public int bytesWritten() {
      return bytesWritten;
   }

}
