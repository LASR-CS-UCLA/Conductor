package FMG.Conductor.comm;

import java.io.*;
import java.util.Hashtable;

public abstract class MessageOutputStream {

   protected Hashtable idTable = new Hashtable();
   protected DataOutputStream os;

   protected MessageOutputStream(OutputStream os, Hashtable idTable) {
      this.os = new DataOutputStream(os);
      this.idTable = idTable;
   }

   protected static Hashtable makeIDTable(Class[] recognizedMessages) {
      Hashtable table = new Hashtable();

      for (int i=0; i<recognizedMessages.length; i++) {
         table.put(recognizedMessages[i], new Integer(i));
      }

      return table;
   }

   public void writeMessage(Message m) throws IOException {
      Integer i = (Integer) idTable.get(m.getClass());

      if (i == null) {
         throw new RuntimeException("Received unknown message type: " + 
                                    m.getClass());
      }

      os.write(i.intValue());
      m.sendSelf(os);
   }
}
