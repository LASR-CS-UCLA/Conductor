package FMG.ConductorExt.adaptors.pop3;
   
import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.Debug;

import FMG.ConductorExt.adaptors.tools.*;

import java.io.*;
import java.util.zip.*;

public class MessageCompressor extends Pop3ResponseAdaptor {

   static final String COMPRESSED_RESULT = "*COMP";

   public MessageCompressor(AdaptorWindow window) {
      super(window);
   }

   protected void compressMessage() throws AsyncEventException {
// TODO: elminate this, since it requires the entire message to be read first
      int origLen = getRemainingMultiLineLen();

      WindowInputStream wis = new WindowInputStream(window, currentPos,
                                                               origLen);
      WindowOutputStream wos = new WindowOutputStream(wis);
      wos.setAutoFlush(true);
      DeflaterOutputStream os = new DeflaterOutputStream(wos);

      byte[] buf = new byte[10240];

      try {
         while(true) {
            int len = wis.read(buf);
            if (len == -1) {
               os.finish();
               break;
            }
            os.write(buf, 0, len);
         }
         wos.close();
      } catch (IOException e) {
         throw new RuntimeException("This shouldn't happen");
      }
   }

   protected boolean handleResponse(ReadOnlyRequest request, 
                                    boolean isInitialHandshake)
                                                 throws AsyncEventException {

      if (! isInitialHandshake && response.successfulResult()) {
         String command = request.getCommand();
         if (command.equalsIgnoreCase("TOP") || 
             command.equalsIgnoreCase("RETR")) {

            response.replaceResult(COMPRESSED_RESULT);
            writeResponse();

            compressMessage();
            return true;
         }
      }

      // if we didn't handle it above
      return super.handleResponse(request, isInitialHandshake);
   }

}
