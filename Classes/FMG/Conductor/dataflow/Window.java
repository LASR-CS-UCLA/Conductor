package FMG.Conductor.dataflow;

import java.util.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.messages.*;

public class Window extends BiDirHandler {

   protected Vector messages = new Vector();

   protected boolean inputClosed = false;
   protected boolean outputClosed = false;

   protected String name;

   public Window(String name) {
      // spawn this adaptor
   }

   public String name() {
      return name;
   }

   public void expandWindow() throws AsyncEventException {
      DataFlowMessage m;
      try {
         m = getNextMessage();
      } catch (MessageFlowClosed e) {
         throw new RuntimeException("TODO: case not handled");
      }

      if (m.reverse) {
         if (m instanceof DataFlowClose) {
            outputClosed = true;
            m.recycle();
            throw new AsyncEventException();
         } else {
            System.err.println("Unexpected reverse message received: " + m);
         }
      } else {
         if (m instanceof DataFlowClose) {
            inputClosed = true;
            m.recycle();
            throw new AsyncEventException();
         } else {
            messages.addElement(m);
         }
      }
   }

   public void contractWindow() throws AsyncEventException {
      DataFlowMessage m = (DataFlowMessage) messages.firstElement();
      try {
         nextGap.handleMessage(m);
      } catch (MessageFlowClosed e) {
         // TODO: is this right, or should we just throw MessageFlowClosed?
         throw new AsyncEventException();
      }
      messages.removeElementAt(0);
   }

   public void closeInput() {
      inputClosed = true;
      prevGap.handleReverseMessage(DataFlowClose.getNewMessage(true));
   }

   public void closeOutput() throws AsyncEventException {
      while (!messages.isEmpty()) {
         contractWindow();
      }

      try {
         nextGap.handleMessage(DataFlowClose.getNewMessage(false));
      } catch (MessageFlowClosed e) {
         // TODO: is this right, or should we just throw MessageFlowClosed?
         throw new AsyncEventException();
      }
   }
}
