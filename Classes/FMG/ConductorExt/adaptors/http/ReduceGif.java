package FMG.ConductorExt.adaptors.http;

import java.util.Enumeration;
import java.io.*;


import java.awt.image.*;
import java.awt.color.*;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

import FMG.ConductorExt.adaptors.tools.*;

/**
 * This adaptor reduces the quality of GIF images in an HTTP stream.
 * Various tools are used to decode and then re-encode a degraded
 * version.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @author Kevin Eustice (kfe@fmg.cs.ucla.edu)
 * @version  
 */

public class ReduceGif extends HttpResponseAdaptor {

   public ReduceGif(AdaptorWindow window) {
      super(window);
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
      contentLength = reduceGifQuality(window, currentPos, contentLength, 1);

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
System.out.println("Decoding image");
         GifImageDecoder decoder = new GifImageDecoder(is);
         BufferedImage image = decoder.buffImage;

	 System.out.println("Encoding image (at low quality)");
         ColorConvertOp cco = new ColorConvertOp(image.getColorModel().getColorSpace(),ColorSpace.getInstance(ColorSpace.CS_GRAY),null);
	 GIFEncoder encoder = new GIFEncoder(cco.filter(image,null));
 
	 encoder.Write(os);
         os.close();

         return os.bytesWritten();
      } catch (Exception e) {
         e.printStackTrace();     
	 throw new RuntimeException("Case not handled.");
      }
   }
}






