package FMG.Conductor.comm;

import java.io.*;

public abstract class MessageInputStream {

   public abstract Message readMessage() throws IOException;
   public abstract void shutdown();

}
