package FMG.Conductor.planning.comm;

import java.io.*;

import FMG.Conductor.planning.messages.*;

class PlanningOutputStream {
   DataOutputStream os;

   PlanningOutputStream(OutputStream os) {
      super();
      this.os = new DataOutputStream(os);
   }

   void writeMessage(PlanningMessage m) throws IOException {
      os.write(m.type());
      m.writeToStream(os);
   }
}
