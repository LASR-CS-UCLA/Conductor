package FMG.Conductor.comm;

import java.io.*;

import FMG.Conductor.util.*;

public interface Message {

// TODO: Implement these two funcs in each message type
//       (also implement a registerSelf() method in each to call
//        registerMessagePrototype(Message m))
   public abstract Message readNewMessage(DataInputStream is) 
                                                     throws IOException;

   public abstract int getMessageID();
//

   public abstract void receiveSelf(DataInputStream is) throws IOException;

   public abstract void sendSelf(DataOutputStream os) throws IOException;

   public abstract void writeToRaw(OutputStream os) throws IOException;

}
