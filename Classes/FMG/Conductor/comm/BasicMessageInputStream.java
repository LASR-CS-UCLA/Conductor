package FMG.Conductor.comm;

import java.io.*;
import java.lang.reflect.*;

import FMG.Conductor.net.*;

public abstract class BasicMessageInputStream extends MessageInputStream {

   private static final int MAX_MESSAGE_LEN = 10240;
   private static final String creationMethodName = "getNewMessage";
   private Object[] creationArgs = new Object[1];
   protected Method[] creators;
   protected DataInputStream is;
   protected InputStream origIS;

   protected BasicMessageInputStream(InputStream is, Method[] creators) {
      origIS = is;
      this.is = new DataInputStream(new BufferedInputStream(is, 10240));
      this.creators = creators;
      creationArgs[0] = this.is;
   }

   protected static Method[] makeCreatorsArray(Class[] recognizedMessages) {
      Class[] argTypes = { DataInputStream.class };
      Method[] carray = new Method[recognizedMessages.length];
      int i = 0;

      try {
         for (i=0; i<recognizedMessages.length; i++) {
            carray[i] = recognizedMessages[i].
                                getMethod(creationMethodName, argTypes);
         }
      } catch (NoSuchMethodException e) {
         throw new RuntimeException("Couldn't get method " +
                                    creationMethodName + "(...) " +
                                    "for class " +
                                    recognizedMessages[i].getName());
      }

      return carray;
   }

   public synchronized Message readMessage() throws IOException {
      is.mark(MAX_MESSAGE_LEN);

      try {
         int type = is.read();

         if (type<0) {
            throw new IOException("Bad read");
         }

         if ((type >= creators.length) || (creators[type] == null)) {
            throw new RuntimeException("Got message of unknown type:" + type);
         } else {
            try {
               return (Message) creators[type].invoke(null, creationArgs);
            } catch (InvocationTargetException e) {
               Throwable origE = e.getTargetException();
               if (origE instanceof IOException) {
                  throw (IOException) origE;
               } else if (origE instanceof RuntimeException) {
                  throw (RuntimeException) origE;
               } else {
                  throw new RuntimeException(creationMethodName + 
                                             " threw unexpected exception: " + 
                                             origE);
               }
            } catch (Exception e) {
               throw new RuntimeException("Error calling " + 
                                          creationMethodName + 
                                          " on object: " + e);
            }
         }
      } catch (InterruptedIOException e) {
         is.reset();
         e.bytesTransferred=0;
         throw e;
      }
   }

   public synchronized void shutdown() {
      try {
// TODO: This is wrong!  Both flows must cose first (in datacomm)!
//       implement in sublcass
         SocketControl.shutdown(origIS);
      } catch (IOException e) {
         System.err.println("Caught exception shutting down message " + 
                            "input stream: " + e);
      }
   }
}
