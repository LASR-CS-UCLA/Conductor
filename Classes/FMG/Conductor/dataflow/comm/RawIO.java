package FMG.Conductor.dataflow.comm;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.dataflow.messages.*;

import java.net.*;
import java.io.*;

public class RawIO extends IO {

   private InetAddress addr;
   private int port;

   /* create RawIO for client end */
   public RawIO(Socket s, ConnID id, 
                Endpoint outputEndpoint, Lock outputLock, IOManager manager) {
      super(outputEndpoint, outputLock, Direction.down, manager);
      setSocket(s);
      startThreads();
   }

   /* create RawIO for server end */
   public RawIO(InetAddress addr, int port, ConnID id,
                Endpoint outputEndpoint, Lock outputLock, IOManager manager) {
      super(outputEndpoint, outputLock, Direction.up, manager);
      this.addr = addr;
      this.port = port;
      startThreads();
   }

   protected void createStreams() {
      try {
         os = new RawDataOutputStream(s.getOutputStream());
         is = new RawDataInputStream(s.getInputStream());
      } catch (IOException e) {
         throw new RuntimeException(e.toString());
      }
   }

   public void handleInputStream() {
      waitForSocket();
      waitForInputEndpoint();
System.out.println("** RawIO: input starting up");
      try {
         while (inputEndpoint != null) {
            Message m = is.readMessage();
System.out.println("RawIO: got " + m);
            putAMessage(m);
         }
System.out.println("** RawIO: input handler ended");
      } catch (IOException e) {
         throw new RuntimeException("Case not handled");
      }
   }

   public void handleOutputStream() {
      try {
         if (s == null) {   /* am I the server end? */
            setSocket(new Socket(addr, port));
         }

System.out.println("** RawIO: output starting up");
         while (outputEndpoint != null) {
            try {
               Message m = getAMessage();
               if (m instanceof SwitchPlan) {
System.out.println("RawIO: got SwitchPlan");
                  SwitchPlan sp = (SwitchPlan) m;
                  if (! sp.secondLeg) {
System.out.println("RawIO: turning around SwitchPlan");
                     sp.secondLeg = true;
                     manager.forwardSwitchPlan(sp);
                  }
               } else if ((m instanceof EOF) && ((EOF) m).flowDir().isUp()) {
                  is.shutdown();
               } else if (m != null) {
System.out.println("RawIO: delivering " + m);
                  os.writeMessage(m);
               }
            } catch (InterruptedException e) {}
System.out.println("** RawIO: output handler ended");
         }
      } catch (IOException e) {
// TODO: need to generate an EOF here
         throw new RuntimeException("Case not handled");
      }
   }
}
