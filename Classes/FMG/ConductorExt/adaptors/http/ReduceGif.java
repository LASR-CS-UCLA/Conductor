package FMG.ConductorExt.adaptors.http;

import java.util.Enumeration;
import java.io.*;


import java.awt.image.*;
import java.awt.color.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

import FMG.ConductorExt.adaptors.tools.*;
import FMG.ConductorExt.adaptors.tools.image.*;

/**
 * This adaptor reduces the quality of GIF images in an HTTP stream.
 * Various tools are used to decode and then re-encode a degraded
 * version.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @author Kevin Eustice (kfe@fmg.cs.ucla.edu)
 * @version  $Revision: 1.6 $
 */

public class ReduceGif extends HttpResponseAdaptor {

   public ReduceGif(AdaptorWindow window, String parameter) {
      super(window, parameter);
   }

   protected void handleContent(int contentLength, String contentType,
                                                   String contentEncoding)  
                                              throws AsyncEventException {
      if (contentType.startsWith("image/gif")) {
System.out.println(this + "Handling GIF");

         handleGif(contentLength);

      } else {  // I don't know what it is, just forward it
System.out.println(this + "Handling unknown data");
         writeHeaders();
         forwardContent(contentLength);
      }

System.out.println(this + ": Done with content");
   }

   protected void handleGif(int contentLength) throws AsyncEventException {
      contentLength = reduceGifQuality(window, currentPos, contentLength, 4);

      header.replaceHeaderValue("Content-Length", "" + contentLength);

      writeHeaders();
      forwardContent(contentLength);
   }

   static int reduceGifQuality(AdaptorWindow window, 
                                DataAccessPointer currentPos, 
                                int contentLength, int qualityLevel) {
      WindowInputStream is = new WindowInputStream(window, 
                                           currentPos, contentLength);
      WindowOutputStream os = new WindowOutputStream(is);
      os.setSupressFlush(true);
      os.setAutoFlush(false);

      try {
	    int h,w;
	    int bits=qualityLevel;
	    int color;
	    int fullcolor;
	    GifImageDecoder decoder = new GifImageDecoder(is,bits);
	    BufferedImage image = decoder.buffImage;
	    GIFEncoder encoder = new GIFEncoder(image);
	    encoder.Write(os);
            is.close();
	    os.close();
	    return os.bytesWritten();
      } catch (Exception e) {
         e.printStackTrace();     
	 throw new RuntimeException("Case not handled.");
      }
   }


}






