package FMG.ConductorExt.adaptors.http;

import java.util.Enumeration;
import java.io.*;
import java.awt.*;
import com.sun.image.codec.jpeg.*;
import java.awt.image.BufferedImage;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

import FMG.ConductorExt.adaptors.tools.*;

/**
 * This adaptor reduces the quality of JPEG images in an HTTP stream.
 * Standard tools from Sun are used to decode and then reencode the
 * images (with a lower quality level).
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.2 $      
 */
public class AsciiJpeg extends HttpResponseAdaptor {

   public static final String ORIG_ENCODING_HEADER = JpegAscii.ORIG_ENCODING_HEADER;
   public static final String ASCII_ART_ENCODING = "asciiart";

   public AsciiJpeg(AdaptorWindow window) {
      super(window);
   }

   protected void handleContent(int contentLength, String contentType,
                                                   String contentEncoding)  
     throws AsyncEventException {
       if (contentType.startsWith("image/jpeg") && (contentEncoding != null) &&
	   contentEncoding.equalsIgnoreCase(ASCII_ART_ENCODING)) {
	 System.out.println(this + "AsciiArt -> JPEG");
	 
	 convertToJpeg(contentLength);
	 
       } else {  // I don't know what it is, just forward it
	System.out.println(this + "Handling unknown data");
         writeHeaders();
         forwardContent(contentLength);
      }

       System.out.println(this + ": Done with content");
     }

   protected void convertToJpeg(int contentLength) throws AsyncEventException {
      contentLength = buildJpeg(window, currentPos, contentLength, 
                                                               (float) 0.9);

      header.replaceHeaderValue("Content-Length", "" + contentLength);
      header.replaceHeaderValue("Content-Encoding","");

      
      String origEncoding = header.getHeaderValue(ORIG_ENCODING_HEADER);
      
      if (origEncoding != null) {
	header.replaceHeaderValue("Content-Encoding", origEncoding);
	header.deleteHeader(ORIG_ENCODING_HEADER);
      }

      writeHeaders();

      forwardContent(contentLength);
   }

   static int buildJpeg(AdaptorWindow window, 
                                DataAccessPointer currentPos, 
                                int contentLength, float qualityLevel) {
      WindowInputStream is = new WindowInputStream(window, 
                                           currentPos, contentLength);
      WindowOutputStream os = new WindowOutputStream(is);
      os.setSupressFlush(true);
      os.setAutoFlush(false);

      try {
	BufferedImage img;
	char chararray[] = new char[contentLength];
	InputStreamReader isr = new InputStreamReader(is);
	isr.read(chararray,0,contentLength);
	System.out.println(chararray);

	
	is.close();
//	JPEGEncodeParam param = JPEGCodec.getDefaultJPEGEncodeParam(image);
//	param.setQuality(qualityLevel, false);
	
//	JPEGImageEncoder encoder = JPEGCodec.createJPEGEncoder(os, param);
//	encoder.encode(image);
         
	os.close();

	return os.bytesWritten();
      } catch (IOException e) {
         throw new RuntimeException("Case not handled.");
      } catch (ImageFormatException e) {
         e.printStackTrace();
         throw new RuntimeException("Case not handled.");
      }
   }
}
