package FMG.Conductor.dataflow.comm;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.messages.*;
import FMG.Conductor.net.*;

public class RawDataOutputStream extends MessageOutputStream {

   OutputStream os;

   public RawDataOutputStream(OutputStream os) {
      this.os = os;
   }

   public void writeMessage(Message m) throws IOException {
      if (m instanceof RawData) {
         ((RawData) m).writeRawBytes(os);
      } else if (m instanceof DataFlowClose) {
         if (((DataFlowClose) m).reverse) {
//            is.shutdown();
         } else {
            shutdown();
         }
      } else {
         throw new RuntimeException("RawDataOutputStream cannot handle " + 
                                    "message type " + m.getClass());
      }
   }

   public void shutdown() {
      try {
         SocketControl.shutdown(os);
      } catch (IOException e) {
         throw new RuntimeException("Unexpected exception during shutdown: " +
                                    e);
      }
   }

}
