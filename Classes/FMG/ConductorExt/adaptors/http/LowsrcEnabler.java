package FMG.ConductorExt.adaptors.http;

import java.util.Enumeration;
import java.io.*;

import java.awt.image.BufferedImage;
import com.sun.image.codec.jpeg.*;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

import FMG.ConductorExt.adaptors.tools.*;

public class LowsrcEnabler extends HtmlAdaptor {

   static final String LOW_SRC_SUFFIX = "__LoWsRc";
   static final String COMM_TAG = LowsrcDetector.COMM_TAG;
   static final String TRUE = LowsrcDetector.TRUE;

   protected IAC iac;

   public LowsrcEnabler(AdaptorWindow window) {
      super(window);

      iac = getStreamIAC();
   }

   protected void handleContent(int contentLength, String contentType,
                                                   String contentEncoding)  
                                              throws AsyncEventException {
      try {
         boolean reductionRequested = TRUE.equals(iac.lookup(COMM_TAG));

         if (contentType.startsWith("text/html") &&
             contentEncoding == null) {
System.out.println(this + ": Handling HTML");
            String contentLengthStr = getHeaderValue("Content-Length");

            if (contentLengthStr == null) {
               writeHeaders();
               addLowsrcAttrs(contentLength);
            } else {
               contentLength += addLowsrcAttrs(contentLength);
               replaceHeaderValue("Content-Length", "" + contentLength);
               writeHeaders();
            }
System.out.println(this + ": Forwarding modified content");
            forwardContent(contentLength);
         } else if (reductionRequested && 
                    contentType.startsWith("image/jpeg")) {
System.out.println(this + ": Reducing Jpeg");
            handleJpeg(contentLength);
         } else {
System.out.println(this + ": Forwarding content");
            writeHeaders();
            forwardContent(contentLength);
         }
      } finally {
System.out.println(this + ": Done with content");
      }
   }

   protected int addLowsrcAttrs(int contentLength) throws AsyncEventException {
      int sizeChange = 0;

      DataAccessPointer p = new DataAccessPointer();
      currentPos.insertPointer(p);
      TagParser tag = new TagParser();

      try {
         while (true) {
System.out.println(this + " advancing to next tag");
            try {
               contentLength -= advanceToTag(p, contentLength);
            } catch (ClosureException e) {
System.out.println(this + " got EOF");
               return sizeChange;
            }

            if (contentLength == 0) {
               return sizeChange;
            }

            tag.setTagStart(p);
            if (tag.getName().equalsIgnoreCase("img")) {
System.out.println(this + " found image tag");
               String src = tag.getAttrValue("src");
System.out.println(this + " src is " + src);
               String lowsrc = tag.getAttrValue("lowsrc");
System.out.println(this + " lowsrc is " + lowsrc);
               if ((src != null) && (lowsrc == null)) {
                  lowsrc = src + LOW_SRC_SUFFIX;
System.out.println(this + " adding lowsrc value of " + lowsrc);
                  int mod = tag.addAttr("lowsrc", lowsrc);
                  contentLength += mod;
                  sizeChange += mod;
               }
            }

            contentLength -= p.movePastByte((byte) '>');
         }
      } finally {
         p.removeSelf();
      }
   }

   // code copied from ReduceJpeg
   protected void handleJpeg(int contentLength) throws AsyncEventException {
      WindowInputStream is = new WindowInputStream(window,
                                           currentPos, contentLength);
      WindowOutputStream os = new WindowOutputStream(is);
      os.setSupressFlush(true);
      os.setAutoFlush(false);

      try {
System.out.println("Decoding image");
         JPEGImageDecoder decoder = JPEGCodec.createJPEGDecoder(is);
         BufferedImage image = decoder.decodeAsBufferedImage();

System.out.println("Encoding image (at low quality)");
         JPEGEncodeParam param = JPEGCodec.getDefaultJPEGEncodeParam(image);
         param.setQuality((float) .1, false);
         JPEGImageEncoder encoder = JPEGCodec.createJPEGEncoder(os, param);
         encoder.encode(image);

         replaceHeaderValue("Content-Length", "" + os.bytesWritten());
         writeHeaders();

         os.setSupressFlush(false);
         os.flush();
         os.close();
      } catch (IOException e) {
         throw new RuntimeException("Case not handled.");
      } catch (ImageFormatException e) {
         e.printStackTrace();
         throw new RuntimeException("Case not handled.");
      }
   }

}
