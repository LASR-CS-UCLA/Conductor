package FMG.ConductorExt.adaptors.pop3;
   
import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.Debug;

import FMG.ConductorExt.adaptors.tools.*;

import java.io.*;
import java.util.zip.*;

public class Pop3EmailDecompressor extends Pop3ResponseAdaptor {

   static final String COMPRESSED_RESULT = 
                                    Pop3EmailCompressor.COMPRESSED_RESULT;

   public Pop3EmailDecompressor(AdaptorWindow window) {
      super(window);
   }

   protected int decompressMessage(Response result) 
                                             throws AsyncEventException {

      WindowInputStream wis = new WindowInputStream(window, 
                                                    result.getPostPointer());
      WindowOutputStream wos = new WindowOutputStream(wis);
      wos.setAutoFlush(false);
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

      result.setSuccessfulResult();

      return wos.bytesWritten();
   }

   protected int handleResponse(Response result, ReadOnlyRequest request, 
                                                 boolean isInitialHandshake)
                                                 throws AsyncEventException {
      if (! isInitialHandshake && 
          result.getResult().equals(COMPRESSED_RESULT)) {
         return decompressMessage(result);
      }

      // if we didn't handle it above
      return super.handleResponse(result, request, isInitialHandshake);
   }

}
