package FMG.Conductor.extensions.security.util;

import java.io.*;

/**
 * This BytesReader class reads bytes from a stream into a buffer.
 *
 * @author Jun Li (lijun@fmg.cs.ucla.edu)
 * @version $Revision: 1.2 $
 */
public class BytesReader {

    /** 
     * Reads bytes from a stream into a buffer.
     *
     * @param dis    the input stream to read bytes from
     * @param buf    the buffer where the read data to store
     * @param bufLen the size of the buffer
     * @return the number of bytes read from the stream.
     * @exception  java.io.IOException if an error occurs while reading from the stream.
     */
    public static int getFrom(DataInputStream dis, byte[] buf, int bufLen) throws IOException
    {
        int len = dis.readInt();
        if ( bufLen < len ) {
            System.err.println("[BytesReader] Insufficient size buffer");
            System.exit(1);
        }

        int pos = 0;
        while (pos < len) {
            pos += dis.read(buf, pos, len-pos);
        }

        return len;
    }

    /** 
     * Reads bytes from a stream into a buffer.
     *
     * @param dis    the input stream to read bytes from
     * @return a buffer with read bytes from the stream
     * @exception  java.io.IOException if an error occurs while reading from the stream.
     */
    public static byte[] getFrom(DataInputStream dis)  throws IOException {
        byte[] buf;

        int len = dis.readInt();
        buf      = new byte[len];
        int pos = 0;
        while (pos < len) {
            pos += dis.read(buf, pos, len-pos);
        }

        return buf;
    }

}
