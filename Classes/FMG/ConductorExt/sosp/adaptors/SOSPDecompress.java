package FMG.Conductor.dataflow.adaptors;

import java.util.zip.*;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;

/*
 * NOTE: this adaptor probably still violates the rules of segmentation.
 *       we need more consistent use a BlockModPointer.
 */

public class SOSPDecompress extends Adaptor {

   static int instances = 0;
   static byte echochars[] = { '.', ',', ';', ':', '|'};

   byte e;
   Inflater inflater = new Inflater(true);
   int buflen = 1000000;
   byte[] inbuf = new byte[buflen];
   byte[] outbuf = new byte[buflen];

   public SOSPDecompress(AdaptorWindow window) {
      super(window);
      if (Debug.level > Debug.ADAPTOR_OPEN_CLOSE) {
         Debug.println("New SOSPDecompress instantiated");
      }
      if (Debug.level > Debug.ADAPTOR_DATA) {
         e = echochars[(instances++) % echochars.length];
      }
   }

   public void uncompressBlock(BlockModPointer pointer, int len)
                         throws InterruptedException, AsyncEventException {

      if (window.countRemaining(pointer) == 0) {
//System.out.println("Getting more bytes");
         window.expand();
//System.out.println("Got em");
      }

      try {
         while (len > 0) {
//System.out.println("Still looking for " + len + " bytes");
            int inlen = min(buflen, window.countRemaining(pointer));
            pointer.getBytes(inbuf, 0, 0, inlen);
            inflater.setInput(inbuf, 0, inlen);
   
            int outlen = inflater.inflate(outbuf, 0, buflen);
            pointer.insertBytes(outbuf, 0, outlen);
            pointer.advance(outlen);
            window.contract(pointer);
            len -= outlen;

           while (outlen > 0) {
//System.out.println("Processing remaining bytes from buffer");
               outlen = inflater.inflate(outbuf, 0, buflen);
               pointer.insertBytes(outbuf, 0, outlen);
               pointer.advance(outlen);
               window.contract(pointer);
               len -= outlen;
            }

//System.out.println("Deleting used up bytes");
            if (len == 0) {
               int bytesUsed = inlen - inflater.getRemaining();
               /* should be delete! */
               pointer.replaceBytes(outbuf, 0, 0, 0, bytesUsed);
            } else if (len > 0) {
               /* should be delete! */
               pointer.replaceBytes(outbuf, 0, 0, 0, inlen);
               window.expand();
            } else {
               throw new RuntimeException("This shouldn't happen");
            }
         }
      } catch (DataFormatException e) {
         throw new RuntimeException("This shouldn't happen");
      }

      Debug.println("Decompressed " + inflater.getTotalIn() + 
                    " bytes to " + inflater.getTotalOut() + " bytes");

      inflater.reset();
   }

   private int min(int i, int j) {
      return (i>j? j : i);
   }

   private int min(int i, int j, int k) {
      return (i<j ? (i<k ? i : k) : (j<k ? j : k));
   }

   private void getNextLine(BlockModPointer pointer) 
                           throws InterruptedException, AsyncEventException {
      if (pointer.distanceTo((byte) '\n') == -1) {
         window.expand((byte) '\n');
      }
   }

   private int readInt(BlockModPointer pointer) {
      byte b;
      int result = 0;

      int i = 0;
      b = pointer.getByte(i++);  
      while ((b != (byte) ' ') && (b != (byte) '\n')) {
         result = (result * 10) + b - (byte) '0';
         b = pointer.getByte(i++);
      }     

      return result;
   }

   public void handleFlow() {

      if (Debug.level > Debug.ADAPTOR_OPEN_CLOSE) {
         Debug.print("(");
      }

      BlockModPointer pointer = new BlockModPointer();
      window.insertPointer(pointer);

      try {
         while (true) {
            try {
               getNextLine(pointer);               /* get query/result id */
//System.out.println("Handling a query/result record");
               pointer.movePastByte((byte) '\n');
               window.contract(pointer);           /* push it out */

               getNextLine(pointer);               /* get # of samples */
               int numSamples = readInt(pointer);
               pointer.movePastByte((byte) '\n');
               window.contract(pointer);           /* push it out */

//System.out.println("There are " + numSamples + " images in this record");
               for (int i=0; i<numSamples; i++) {
                  getNextLine(pointer);             /* get image dimensions */
                  int size = 3;
                  size *= readInt(pointer);
                  pointer.movePastByte((byte) ' ');
                  size *= readInt(pointer);
                  pointer.movePastByte((byte) '\n');
                  window.contract(pointer);        /* push them out */
//System.out.println("Image " + i + " has " + size + " bytes");

                  uncompressBlock(pointer, size);
               }
//System.out.println("Finished handling a query/result record");

            } catch (AsyncEventException e) {
               if (window.inputClosed()) {
                  pointer.removeSelf();
                  window.contract();
                  if (Debug.level > Debug.ADAPTOR_OPEN_CLOSE) {
                     Debug.print(")");
                  }
                  window.closeOutput();
                  return;
               }

               if (window.outputClosed()) {
                  window.closeInput();
                  return;
               }
               if (window.switchPlanInWindow()) {
                  throw new RuntimeException("Not implemented");
               }
            }
         }
      } catch (InterruptedException ignore) {
         throw new RuntimeException("Case not handled");
      }
   }
}
