package FMG.Conductor.extensions.adaptors.tools;
      
import java.io.*;
import FMG.Conductor.dataflow.*;

public class WindowOutputStream extends OutputStream {

   protected BlockModPointer writePos;
   protected AdaptorWindow window;

   private WindowInputStream is;

   private byte[] oneByte = new byte[1];

   protected boolean supressFlush = false;

   protected int bytesWritten = 0;

   public WindowOutputStream(WindowInputStream is) {
      this.is = is;
      writePos = is.getPointer();
      window = is.getWindow();
   }

   public void write(int b) throws IOException {
      oneByte[0]=(byte) b;
      writePos.insertBytes(oneByte, 0, 1);
      bytesWritten++;
   }

   public void write(byte b[],
                     int off,
                     int len) throws IOException {
      writePos.insertBytes(b, off, len);
      bytesWritten+=len;
   }

   public void flush() throws IOException {
      if (! supressFlush) {
         window.contract(writePos);
      }
   }

   public void supressFlush(boolean ToF) {
      supressFlush = ToF;
   }

   public void close() throws IOException {
      is.close();
      writePos = null;
   }

   public int bytesWritten() {
      return bytesWritten;
   }

}
