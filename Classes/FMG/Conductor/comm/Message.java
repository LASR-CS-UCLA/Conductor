package FMG.Conductor.comm;

import java.io.*;

import FMG.Conductor.util.*;

public interface Message {

   public abstract void receiveSelf(DataInputStream is) throws IOException;

   public abstract void sendSelf(DataOutputStream os) throws IOException;

   public abstract void writeToRaw(OutputStream os) throws IOException;

}
