package FMG.Conductor.extensions.security.util;
import java.io.*;

/**
 * This ReadableBytesOutputStream class implements a stream after which
 * every one byte converts into two printable bytes. For instance, the byte
 * 0x9F will be converted to byte '9' and 'F'(with '9' first).
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @author Jun  Li     ( lijun@fmg.cs.ucla.edu)  (mainly adding comments)
 * @version $Revision: 1.2 $
 * @see ReadableBytesInputStream
 */

public class ReadableBytesOutputStream extends FilterOutputStream {

    /**
     * Creates a new ReadableBytesOutputStream from a given output stream.
     *
     * @param out the output stream on which this stream works.
     */
    public ReadableBytesOutputStream(OutputStream out) {
        super(out);
    }
    
    /**
     * Writes a byte to this ReadableBytesOutputStream.
     * <p>
     * In fact two separate bytes will be written.
     *
     * @param b the byte to write
     * @return no return value.
     * @exception java.io.IOException if an error occurs while writing to
     *                                the stream.
     */
    public void write(int b) throws IOException {
        writePrintable(b);
    }
    
    /**
     * Writes <code>len</code> bytes from the byte array <code>b</code>,
     * starting at index </code>off</code>, to this
     * ReadableBytesOutputStream.
     *
     * @param b   The byte array containing bytes to be written
     * @param off The index in <code>b</code> at which to start getting bytes to
     *            be written.
     * @param len The number of bytes to write.
     * @exception java.io.IOException if an error occurs while writing to
     *                                the stream.
     */
    public void write(byte b[], int off, int len) throws IOException {
        for (int i = 0 ; i < len ; i++) {
            writePrintable(b[off + i]);
        }
    }
    
    /*
     * private functions
     */
    
    /**
     * Converts a positive integer(less than 15) to the corresponding hex byte.
     *
     * @param n the integer to convert, 0<=n<=15
     * @return the hex byte
     */
    private int intToHex(int n) {
        return (n>9 ? n+'a'-10 : n+'0');
    }
    
    /**
     * Writes an integer to output stream.
     *
     * @param b the integer to write
     * @return no return value
     * @exception java.io.IOException if error happens when attempting to
     *                                write to the output stream.
     */
    private void writePrintable(int b) throws IOException {
        out.write(intToHex((b>>4)&0xf));
        out.write(intToHex(b & 0xf));
    }
    
}
