package FMG.Conductor.net;

import java.io.*;

/**
 * This class implements an output stream that counts the number of
 * bytes output.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.3 $
 */

public class OutputCounter extends FilterOutputStream {

   /** The number of bytes written so far. */
   private long count = 0;

   /**
    * Create a new counter stream wraped around another output stream.
    * @param out The original output stream through which data will actuall 
    *            flow.
    */
   public OutputCounter(OutputStream out) {
      super(out);
   }

   /**
    * Write a byte array to the underlying output stream and increment the 
    * counter by the size of the array.
    * @param b The byte array to write.
    * @exception java.io.IOException If writing to the underlying output
    *                                array throws an exception, it is 
    *                                forwarded.
    */
   public void write(byte b[]) throws IOException {
      count+=b.length;
      out.write(b);
   }

   /**
    * Write part of a byte array to the underlying output stream and 
    * increment the counter by the amount of data written.
    * @param b The byte array to write from.
    * @param off The starting position of the data to write.
    * @param len The number of bytes to write.
    * @exception java.io.IOException If writing to the underlying output
    *                                array throws an exception, it is 
    *                                forwarded.
    */
   public void write(byte b[], int off, int len) throws IOException {
      count+=len;
      out.write(b, off, len);
   }

   /**
    * Write a byte to the underlying output stream and increment the counter.
    * @param b The byte to write.
    * @exception java.io.IOException If writing to the underlying output
    *                                array throws an exception, it is 
    *                                forwarded.
    */
   public void write(int b) throws IOException {
      count++;
      out.write(b);
   }

   /**
    * Determine the number of bytes written since this stream was created.
    * @return The number of bytes written so far.
    */
   public long bytesWritten() {
      return count;
   }

}
