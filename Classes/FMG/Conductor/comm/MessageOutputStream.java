package FMG.Conductor.comm;

import java.io.*;

public abstract class MessageOutputStream {

   public abstract synchronized void writeMessage(Message m) 
                                                  throws IOException;
   public abstract synchronized void shutdown();

}
