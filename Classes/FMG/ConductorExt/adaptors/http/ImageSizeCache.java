package FMG.ConductorExt.adaptors.http;

import java.util.Hashtable;
import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

/**
 * This adaptor caches the sizes of images that pass by and uses this 
 * information to augment future HTML pages.  When an image size is known,
 * width and height attributes are added to IMG tags.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.2 $
 */

public class ImageSizeCache extends HtmlAdaptor {

   Hashtable sizeCache;
   IAC iac;

   protected static final String CACHE_KEY = "ImageSizeCache";

   private class Dimensions {
      int width;
      int height;

      Dimensions(int width, int height) {
         this.width = width;
         this.height = height;
      }
   }

   public ImageSizeCache(AdaptorWindow window) {
      super(window);
 
      iac = getStreamIAC();

      IAC nodeIAC = getNodeIAC();

      sizeCache = (Hashtable) nodeIAC.lookup(CACHE_KEY);
      if (sizeCache == null) {
         nodeIAC.store(CACHE_KEY, new Hashtable(), false);
         // avoid the race condition and use whatever is actually in the IAC
         sizeCache = (Hashtable) nodeIAC.lookup(CACHE_KEY);
      }
   }

   protected void handleContent(int contentLength, String contentType, 
                                                   String contentEncoding) 
                                               throws AsyncEventException {
      if (contentEncoding == null) {
         if (contentType.startsWith("image/gif")) {
            writeHeaders();
            String currentURL = (String) iac.lookup(URLIdentifier.COMM_TAG);
            // cache image size
            cacheGifImageSize(currentURL);
         } else if (contentType.startsWith("text/html")) {
            // add cached sizes to IMG tags
            String contentLengthStr = header.getHeaderValue("Content-Length");
            if (header.getHeaderValue("Content-Length") == null) {
               writeHeaders();
               addImageSizes(contentLength);
            } else {
               contentLength += addImageSizes(contentLength);
               header.replaceHeaderValue("Content-Length", "" + contentLength);
               writeHeaders();
            }
         } else {
            writeHeaders();
         }
      } else {
         writeHeaders();
      }

      forwardContent(contentLength);
   }

   protected void cacheGifImageSize(String currentURL) 
                                             throws AsyncEventException {
      int availableBytes = window.countRemaining(currentPos);
      if (availableBytes < 8) {
         window.expand(8-availableBytes);
      }

      byte[] buf = new byte[8];

      int width = (buf[4] & 0xFF) | ((buf[5] & 0xFF) << 8);
      int height = (buf[6] & 0xFF) | ((buf[7] & 0xFF) << 8);

      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.INFO, 
                       this + "Cached: " + currentURL + 
                       " size " + width + "x" + height);
      }

      sizeCache.put(currentURL, new Dimensions(width, height));
   }

   // returns change in size
   protected int addImageSizes(int contentLength) throws AsyncEventException {
      int sizeChange = 0;

      DataAccessPointer p = new DataAccessPointer();
      currentPos.insertPointer(p);
      TagParser tag = new TagParser();

      try {
         while (true) {
            try {
               contentLength -= advanceToTag(p, contentLength);
            } catch (ClosureException e) {
               return sizeChange;
            }

            if (contentLength <= 0) {
               return sizeChange;
            }

            tag.setTagStart(p);
            if (tag.getName().equalsIgnoreCase("img")) {
               String src = tag.getAttrValue("src");
               if (src.substring(0,7).equalsIgnoreCase("http://")) {
                  Dimensions dim = 
                         (Dimensions) sizeCache.get(src.substring(7));
                  if (dim != null) {
                      if (Debug.on) {
                         Debug.println(Debug.ADAPTOR, Debug.INFO, this + 
                                       ": Found cached size for " + src);
                      }

                      if (tag.getAttrValue("width") == null) {
                         if (Debug.on) {
                            Debug.println(Debug.ADAPTOR, Debug.INFO, this + 
                                          ": Adding width attribute of  " + 
                                          dim.width);
                         }

                         int mod = tag.addAttr("width", "" + dim.width);
                         contentLength += mod;
                         sizeChange += mod;
                      }
                      if (tag.getAttrValue("height") == null) {
                         if (Debug.on) {
                            Debug.println(Debug.ADAPTOR, Debug.INFO, this + 
                                          ": Adding height attribute of  " + 
                                          dim.height);
                         }

                         int mod = tag.addAttr("height", "" + dim.height);
                         contentLength += mod;
                         sizeChange += mod;
                      }
                  }
               }
            }
         }
      } finally {
         p.removeSelf();
      }
   }
}
