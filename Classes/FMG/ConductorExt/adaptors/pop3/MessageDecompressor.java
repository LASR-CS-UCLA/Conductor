package FMG.ConductorExt.adaptors.pop3;
   
import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.Debug;

import FMG.ConductorExt.adaptors.tools.*;

import java.io.*;
import java.util.zip.*;

public class MessageDecompressor extends Pop3ResponseAdaptor {

   static final String COMPRESSED_RESULT = 
                                    MessageCompressor.COMPRESSED_RESULT;

   public MessageDecompressor(AdaptorWindow window) {
      super(window);
   }

   protected void decompressMessage() throws AsyncEventException {

      WindowInputStream wis = new WindowInputStream(window, currentPos);
      WindowOutputStream wos = new WindowOutputStream(wis);
      wos.setAutoFlush(true);
      InflaterInputStream is = new InflaterInputStream(wis);

      byte[] buf = new byte[10240];

      try {
         while(true) {
            int len = is.read(buf);
            if (len == -1) {
               break;
            }
            wos.write(buf, 0, len);
         }
         wos.close();
      } catch (IOException e) {
         throw new RuntimeException("This shouldn't happen");
      }

   }

   protected boolean handleResponse(ReadOnlyRequest request, 
                                    boolean isInitialHandshake)
                                                 throws AsyncEventException {
      if (! isInitialHandshake && 
          response.getResult().equals(COMPRESSED_RESULT)) {
         response.setSuccessfulResult();
         writeResponse();

         decompressMessage();
         return true;
      }

      // if we didn't handle it above
      return super.handleResponse(request, isInitialHandshake);
   }

}
