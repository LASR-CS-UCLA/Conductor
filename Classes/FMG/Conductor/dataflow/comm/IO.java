package FMG.Conductor.dataflow.comm;

import java.net.*;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.util.*;
import FMG.Conductor.dataflow.messages.*;

public abstract class IO {

   protected InputJob reader = new InputJob(this);
   protected OutputJob writer = new OutputJob(this);

   protected boolean socketSet = false;
   protected Socket s;

   protected Endpoint inputEndpoint;
   protected Lock inputLock;
   protected Endpoint outputEndpoint;
   protected Lock outputLock;

   protected LockMonitor lockMonitor = new LockMonitor();

   Direction dir;

   protected IOManager manager;

   public IO(Endpoint outputEndpoint, Lock outputLock, Direction dir, 
             IOManager manager) {
      this.outputEndpoint = outputEndpoint;
      this.outputLock = outputLock;
      this.dir = dir;
      this.manager = manager;

      /* NOTE!!!! Lock order must depend on direction, to avoid deadlock! */
      lockMonitor.setLock(outputLock,(dir.isUp()? 1 : 0));
   }

   protected void startThreads() {
      ThreadRecycler.startNewJob(reader);
      ThreadRecycler.startNewJob(writer);
   }

   public synchronized void setSocket(Socket s) {
      this.s = s;
      createStreams();
      socketSet = true;
      notifyAll();
   }  

   protected abstract void createStreams();

   protected synchronized void waitForSocket() {
      while (socketSet == false) {
         try {
            wait();
         } catch (InterruptedException e) {}
      }
   }

   public boolean isConnected() {
      return socketSet;
   }
   
   public synchronized void setInputEndpoint(Endpoint newEndpoint, 
                                             Lock newLock) {

      if (inputLock != null) {
System.out.println("############ IO Removing lock " + inputLock);
         lockMonitor.removeLock(inputLock);
      }

      inputEndpoint = newEndpoint;
      inputLock = newLock;

      /* NOTE!!!! Lock order must depend on direction, to avoid deadlock! */
      lockMonitor.setLock(inputLock,(dir.isUp()? 0 : 1));

      notifyAll();
   }

   public synchronized void waitForInputEndpoint() {
      while (inputEndpoint == null) {
         try {
            wait();
         } catch (InterruptedException e) {}
      }
   }

   public Message getAMessage() throws InterruptedException {
      Message m;

      lockMonitor.lockAll();

      try {
         while (true) {
            /* if there's a reverse message, return that */
            if (inputEndpoint != null) {
               StreamElem nextElem = inputEndpoint.next(Direction.down);
               if ((! nextElem.isBoundary()) && (nextElem.flowDir().isUp())) {

                  if (nextElem instanceof EOF) {
System.out.println("IO got EOF (" + nextElem + ") at input");
                     inputEndpoint = null;
                  }

                  nextElem.removeSelf();

                  return (Message) nextElem;
               }
            }

            /* if there's a forward message, return that */
            if (outputEndpoint != null) {
               StreamElem nextElem = outputEndpoint.next(Direction.up);

// TODO: Currently this doesn't need to happen because messages flowing
//       in the other direction are supposed to fix this in proceed()
//       Which is better?
//       If we go this route, do we have to deal with multiple upflowing 
//       messages?
//       Look for similar code in AdaptorWindow
//
//               if ((! nextElem.isBoundary()) && (nextElem.flowDir().isUp())) {
//                  nextElem.proceed();
//                  outputLock.notifyMonitors();
//                  nextElem = outputEndpoint.next(Direction.up);
//               }

               if ((! nextElem.isBoundary()) && 
                   (! nextElem.flowDir().isUp())) {

                  if (nextElem instanceof EOF) {
System.out.println("IO got EOF (" + nextElem + ") at output");
                     outputEndpoint = null;
                  }

                  if (nextElem instanceof SwitchPlan) {
                     ((SwitchPlan) nextElem).installAdaptors(outputLock);
                  }

                  nextElem.removeSelf();

                  return (Message) nextElem;
               }
            }

            if ((inputEndpoint == null) && (outputEndpoint == null)) {
               return null;
            }
            /* no message was available, wait for something to happen */
            lockMonitor.waitAll();

         }
      } finally {
         lockMonitor.unlockAll();
      }
   }

   public void putAMessage(Message m) {
      StreamElem newElem = (StreamElem) m;

      if (newElem.flowDir().isUp()) {
         if (outputLock == null) {
            throw new RuntimeException("Case not handled");
         }
         try {
            outputLock.lock();
         } catch (InterruptedException e) {
            throw new RuntimeException("Case not handled");
         }

         if (outputEndpoint == null) {
// TODO: figure out what to do here
              newElem.recycle();
System.out.println("WARNING: Strange case hit!!!!");
              return;
//            throw new RuntimeException("Case not handled");
         }

         outputEndpoint.insert(newElem, Direction.up);
         newElem.proceed();

         if (newElem instanceof EOF) {
System.out.println("IO handling EOF (" + newElem + ") put to output");
            outputEndpoint = null;
         }

         outputLock.notifyMonitors();
         outputLock.unlock();

      } else {  /* not an upward moving stream element */
         if (newElem instanceof SwitchPlan) {
            manager.makeInputIO(this);
         }

         if (inputLock == null) {
            throw new RuntimeException("Case not handled");
         }
         try {
            inputLock.lock();
         } catch (InterruptedException e) {
            throw new RuntimeException("Case not handled");
         }

         if (inputEndpoint == null) {
            throw new RuntimeException("Case not handled");
         }

         inputEndpoint.insert(newElem, Direction.down);
         newElem.proceed();

         if (m instanceof EOF) {
System.out.println("IO handling EOF (" + newElem + ") put to output");
            inputEndpoint = null;
         }

         inputLock.notifyMonitors();
         inputLock.unlock();
      }
   }

   public abstract void handleInputStream();
   public abstract void handleOutputStream();

}
