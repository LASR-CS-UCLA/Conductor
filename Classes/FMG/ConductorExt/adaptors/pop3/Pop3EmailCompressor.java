package FMG.ConductorExt.adaptors.pop3;
   
import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.Debug;

import FMG.ConductorExt.adaptors.tools.*;

import java.io.*;
import java.util.zip.*;

public class Pop3EmailCompressor extends Pop3ResponseAdaptor {

   static final String COMPRESSED_RESULT = "*COMP";

   public Pop3EmailCompressor(AdaptorWindow window) {
      super(window);
   }

   protected int compressMessage(Response result) throws AsyncEventException {
      MultiLine data = new MultiLine(result.getPostPointer());
      int origLen = data.length();

      WindowInputStream wis = new WindowInputStream(window, 
                                                    data.getPrePointer(), 
                                                    origLen);
      WindowOutputStream wos = new WindowOutputStream(wis);
      wos.setSupressFlush(true);
      wos.setAutoFlush(false);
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

      int newLen = wos.bytesWritten();

      data.getPostPointer().removeSelf();

      result.replaceResult(COMPRESSED_RESULT);

      return newLen;
   }

   protected int handleResponse(Response result, ReadOnlyRequest request, 
                                                 boolean isInitialHandshake)
                                                 throws AsyncEventException {
      if (! isInitialHandshake && result.successfulResult()) {
         String command = request.getCommand();
         if (command.equalsIgnoreCase("TOP") || 
             command.equalsIgnoreCase("RETR")) {
            return compressMessage(result);
         }
      }

      // if we didn't handle it above
      return super.handleResponse(result, request, isInitialHandshake);
   }

}
