package FMG.Conductor.extensions.security.util;

import java.io.*;
import java.lang.reflect.*;

import FMG.Conductor.comm.Message;

/**
 * This ObjSerializer class serializes an object to byte array.
 *
 * @author Jun Li (lijun@fmg.cs.ucla.edu)
 * @version $Revision: 1.2 $
 */
public class ObjSerializer {

    private static ByteArrayOutputStream baos = new ByteArrayOutputStream();

    /**
     * Serializes an object.
     * <p>
     * The object must implements the method "sendSelf" or "writeSelf" to
     * be serialized.
     *
     * @param o the object to serialize.
     * @return a buffer containing bytes converted from the object.
     */
    static public byte[] serialize(Object o) {

        baosSetup(o);

        return baos.toByteArray();
        // Internally copy baos.count bytes from baos.buf to a new allocated buffer

    }

    /**
     * Serializes an object into a given buffer.
     * <p>
     * The object must implements the method "sendSelf" or "writeSelf" to
     * be serialized.
     *
     * @param o the object to serialize.
     * @param outBuf the buffer where the serialization result should go
     * @param offset the offset of the buffer to start with
     * @param max    the maximum number of bytes that the buffer can accomodate
     * @return the number of bytes transfered into the buffer after serialization
     */
    static public int serialize(Object o, byte[] outBuf, int offset, int max) {
        byte[] tmp = serialize(o);

        if ( offset + tmp.length > max ) {
            System.err.println("[ObjSerializer] Insufficient memory");
            System.exit(1);
        }
        System.arraycopy(tmp, 0, outBuf, offset, tmp.length);
        return tmp.length;
    }

    /** 
     * Serializes an array of objects into a given buffer.
     * <p>
     * The object must implements the method "sendSelf" or "writeSelf" to
     * be serialized.
     *
     * @param objs   the array of objects to serialize.
     * @param outBuf the buffer where the serialization result should go
     * @param offset the offset of the buffer to start with
     * @param max    the maximum number of bytes that the buffer can accomodate
     * @return the number of bytes transfered into the buffer after serialization
     */
    static public int serialize(Object[] objs, byte[] outBuf, int offset, int max) {
        int total = 0;
        for ( int i=0; i<objs.length; i++ )
            total+= serialize(objs[i], outBuf, offset+total, max);

        return total;
    }

    /*
     * private functioins
     */

    /**
     * Gets the method used for serialization for a given object.
     * <p>
     * The object has to have the "sendSelf" or "writeSelf" implemented.
     *
     * @param o  the object for which a serialization method is to find
     * @return   the serialization method for the object.
     */
    private static Method getSerialMethod(Object o) {

        Class c = o.getClass();

        String methodname;
        if ( o instanceof Message ) {
            methodname = "sendSelf";
        } else {
            methodname = "writeSelf";
        }

        Method m = null;
        Class[] parameters = { DataOutputStream.class };
        try {
            m=c.getMethod(methodname, parameters);
        } catch (NoSuchMethodException e) {
            System.err.println("[ObjSerializer] "+e);
            System.exit(1);
        }    

        return m;
    }

    /**
     * Sets up a byte array stream for serialization of a particular
     * object.
     * <p>
     * When this method exits, the byte array stream should already
     * contain the serialized results of the object, which is done by
     * outputing the object to the stream with the serialization method of
     * the object.
     *
     * @param o the object to serialize, used for setting up the byte
     *          array stream.
     * @return no return value.
     */
    private static void baosSetup(Object o) {

        Method m = getSerialMethod(o);
        try {
            baos.reset();
            DataOutputStream dos = new DataOutputStream(baos);
            Object[] args = {dos};
            m.invoke( o, args );
            dos.flush();
            dos.close();
        } catch (IllegalAccessException e) {
            System.err.println("[ObjSerialier] "+e);
            System.exit(1);
        } catch (InvocationTargetException e) {
            System.err.println("[ObjSerialier] "+e);
            System.exit(1);
        } catch (IOException e) {
            System.err.println("[ObjSerialier] Error serializing[" + e + "]");
            System.exit(1);
        }
    }

}
