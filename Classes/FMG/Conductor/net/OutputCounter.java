package FMG.Conductor.net;

import java.io.*;

public class OutputCounter extends FilterOutputStream {
   long count = 0;

   public OutputCounter(OutputStream out) {
      super(out);
   }

   public void write(byte b[]) throws IOException {
      count+=b.length;
      out.write(b);
   }

   public void write(byte b[], int off, int len) throws IOException {
      count+=len;
      out.write(b, off, len);
   }

   public void write(int b) throws IOException {
      count++;
      out.write(b);
   }

   public long bytesWritten() {
      return count;
   }

}
