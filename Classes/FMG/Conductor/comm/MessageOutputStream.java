package FMG.Conductor.comm;

import java.io.*;

public abstract class MessageOutputStream {

   public abstract void writeMessage(Message m) throws IOException;
   public abstract void shutdown();

}
