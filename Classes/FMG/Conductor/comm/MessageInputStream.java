package FMG.Conductor.comm;

import java.io.*;

public abstract class MessageInputStream {

   public abstract synchronized Message readMessage() throws IOException;
   public abstract synchronized void shutdown();

}
