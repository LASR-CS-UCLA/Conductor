package FMG.Conductor.comm;

import java.io.*;
import java.util.Hashtable;
import java.lang.reflect.*;

public abstract class MessageFactory {

   private Object[] consArgs = new Object[1];

   protected Class[] recognizedMessages = {};

   protected Constructor[] construc =
                           new Constructor[recognizedMessages.length];
   protected Hashtable idTable = new Hashtable();

   protected MessageFactory() {
      super();
      setupHashtable();
      setupConstructorArray();
   }

   private void setupHashtable() {
      for (int i=0; i<recognizedMessages.length; i++) {
         idTable.put(recognizedMessages[i], new Integer(i));
      }
   }

   private void setupConstructorArray() {
      Class[] consArgTypes = { DataInputStream.class };
      int i = 0;

      try {
         for (i=0; i<recognizedMessages.length; i++) {
            Constructor c = recognizedMessages[i].
                                getConstructor(consArgTypes);
            construc[i]=c;
         }
      } catch (NoSuchMethodException e) {
         throw new RuntimeException("Couldn't get constructor for class " +
                                    recognizedMessages[i].getName());
      }
   }

   public Message readMessage(DataInputStream is) throws IOException {
      int type = is.read();

      if (type<0) {
         throw new IOException("Bad read");
      }

System.out.println("Got message type:" + type);
      if ((type >= construc.length) || (construc[type] == null)) {
         throw new RuntimeException("Got message of unknown type:" + type);
      } else {
         try {
            consArgs[0]=is;
            return (Message) construc[type].newInstance(consArgs);
         } catch (InvocationTargetException e) {
            Throwable origE = e.getTargetException();
            if (origE instanceof IOException) {
               throw (IOException) origE;
            } else {
               throw new RuntimeException("Constructor threw unexpected " +
                                          "exception: " + origE);
            }
         } catch (Exception e) {
            throw new RuntimeException("Error constructing message object: " 
                                        + e);
         }
      }
   }

   public void writeMessage(DataOutputStream os, Message m) 
                                                         throws IOException {
      Integer i = (Integer) idTable.get(m.getClass());

      if (i == null) {
         throw new RuntimeException("Received unknown message type: " + 
                                    m.getClass());
      }

      os.write(i.intValue());
      m.writeToStream(os);
   }
}
