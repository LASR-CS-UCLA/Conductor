package FMG.ConductorExt.adaptors.tools;

import java.io.*;

/**
 * This class implements an input stream capable of decoding a base64 
 * encoded stream as defined in the MIME spec.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.3 $      
 */

public class Base64InputStream extends FilterInputStream {

   private static final int DEFAULT_BUFFER_SIZE = 10240;

   int inLen = 0;
   int inPos = 0;

   // bytes that have yet to be decoded
   byte[] inBuf;

   int outLen = 0;
   int outPos = 0;

   // bytes that were decoded but not delivered
   byte[] outBuf = new byte[3];

   public Base64InputStream(InputStream is, int bufferSize) {
      super(is);
      inBuf = new byte[bufferSize];
   }

   public Base64InputStream(InputStream is) {
      this(is, DEFAULT_BUFFER_SIZE);
   }

   // returns true if at eof
   boolean refillInputBuffer() throws IOException {
      // get at least 4 bytes in the buffer
      while (inLen - inPos < 4) {
         if (inPos != 0) {
            // push remaining bytes to the end
            for (int i=0; i < inLen - inPos; i++) {
               inBuf[i] = inBuf[i+inPos];
            }
            inLen = inLen - inPos;
            inPos = 0;
         }

         int numRead = in.read(inBuf, inLen, inBuf.length - inLen);

         if (numRead == -1) {
            return false;
         }

         inLen += numRead;
      }
      return true;
   }

   int getNextByte() {
      if (outLen - outPos > 0) {
         return ((int) outBuf[outPos++]) & 0xff;
      } else {
         if (! convertFourToThree()) {
            return -1;
         } else {
            return getNextByte();
         }
      }
   }

   int getValue(byte b) {
      if ((b >= 'A') && (b <= 'Z')) {
         return (b - 'A');
      } else if ((b >= 'a') && (b <= 'z')) {
         return (b - 'a' + 26);
      } else if ((b >= '0') && (b <= '9')) {
         return (b - '0' + 52);
      } else if (b == '+') {
         return 62;
      } else if (b == '/') {
         return 63;
      } else if (b == '=') {
         return 0; // special case!
      } else {
         return -1;
      }
   }

   // return true on success
   boolean convertFourToThree() {
      long decoder = 0;

      int numBytesDecoded = 0;
      int newInPos = inPos;
      int numEqualsSigns = 0;

      while ((numBytesDecoded < 4) && (newInPos < inLen)) {
         if (inBuf[newInPos] == '=') {
            numEqualsSigns++;
         }
         int value = getValue(inBuf[newInPos]);
         if (value != -1) {
            numBytesDecoded++;
            decoder <<= 6;
            decoder += value;
         } else {
         }

         newInPos++;
      }

      // there weren't four decodable bytes
      if (numBytesDecoded < 4) {
         return false;
      }

      inPos = newInPos;

      for (int i = 2; i >=0; i--) {
         outBuf[i] = (byte) (decoder & 0xff);
         decoder >>= 8;
      }

      outLen = 3 - numEqualsSigns;
      outPos = 0;

      return true;
   }

   public int available() throws IOException {
// TODO: this is probably wrong!!!
      return (((super.available() + outLen) * 2) / 3);
   }

   public boolean markSupported() {
      return false;
   }

   public int read() throws IOException {
      int b = getNextByte();
      if (b == -1) {
         if (!refillInputBuffer()) {
            return -1;
         } else {
            b = getNextByte();
         }
      }

      return b;
   }

   public int read(byte[] buf, int off, int len) throws IOException {
      if (len == 0) {
         return 0;
      }

      int b = getNextByte();

      // need to refill our buffer
      if (b == -1) {
         refillInputBuffer();
         b = getNextByte();
         if (b == -1) {
            return -1;
         }
      }

      int numBytes = 0;
      while ((b!=-1) && (numBytes < len)) {
         buf[off+numBytes]=(byte)b;
         numBytes++;
         b = getNextByte();
      }

      return numBytes;
   }

   public long skip(long n) throws IOException {
// TODO: finish
      return 0;
   }

   // test function
   public static void main(String[] args) {
      Base64InputStream b64in = new Base64InputStream(System.in);
      try {
         byte[] buf = new byte[10240];

         while (true) {
            int len = b64in.read(buf);
            if (len == -1) {
               return;
            }
            System.out.write(buf, 0, len);
         }
      } catch (IOException e) {
         e.printStackTrace();
      }
   }
}
