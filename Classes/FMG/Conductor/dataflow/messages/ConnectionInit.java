package FMG.Conductor.dataflow.messages;

import java.io.*;
import java.net.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;

public class ConnectionInit extends Recyclable implements Message {

   public ConnID connID = new ConnID();
   public Direction dir;

   private static Recycler recycler = new Recycler(ConnectionInit.class);

   private static int messageID = -1;

   public static void registerSelf() {
      messageID = BasicMessageInputStream.
                        registerMessagePrototype((Message) recycler.getOne());
   }

   public int getMessageID() {
      return messageID;
   }

   public Message readNewMessage(DataInputStream is) throws IOException {
      return ConnectionInit.getNewMessage(is);
   }
   
   public static ConnectionInit getNewMessage(ConnID connID, Direction dir) {
      ConnectionInit m = (ConnectionInit) recycler.getOne();
      m.dir = dir;
      m.connID.copy(connID);
      return m;
   }

   /* This is a big hack to read a message before the DataFlowInputStream 
      is created */
   public static ConnectionInit getNewMessage(Socket s) throws IOException {
      DataInputStream is = new DataInputStream(s.getInputStream());
      is.read();  /* read and discard the message type identifier */
      return getNewMessage(is);
   }

   public static ConnectionInit getNewMessage(DataInputStream is) 
                                                      throws IOException {
      ConnectionInit m = (ConnectionInit) recycler.getOne();
      m.receiveSelf(is);
      return m;
   }

   public void receiveSelf(DataInputStream is) throws IOException {
      connID.readSelf(is);
      dir = Direction.readDir(is);
   }

   public void sendSelf(DataOutputStream os) throws IOException {
      connID.writeSelf(os);
      dir.writeSelf(os);
   }

   public void writeToRaw(OutputStream os) throws IOException {
      throw new RuntimeException("This souldn't happen!!!");
   }
}
