package FMG.ConductorExt.adaptors.http;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.Debug;

/**
 * This adaptor performs a dual adaptation on HTTP response streams toward 
 * a single purpose.  First, it takes any HTML streams an looks for "img"
 * tags.  For each "img" tag, it adds a "lowsrc" attributed with a value
 * that is a mangled version of the "src" attribute.  This mangled URL,
 * when fetched by the browser is identified by the LowsrcDetector adaptor.
 * As it's second function, when a JPEG response is received, and the 
 * LowsrcDetector has detected a mangled URL, the JPEG will be reduced in 
 * quality (and therefore size).
 * <p>
 * This adaptor is typically run on the same node oas a LowsrcDetector.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.8 $      
 */

public class LowsrcEnabler extends HtmlAdaptor {

   static final String LOW_SRC_SUFFIX = "__LoWsRc";
   static final String COMM_TAG = LowsrcDetector.COMM_TAG;
   static final String TRUE = LowsrcDetector.TRUE;

   protected IAC iac;

   public LowsrcEnabler(AdaptorWindow window, String parameter) {
      super(window, parameter);

      iac = getStreamIAC();
   }

   protected void handleContent(int contentLength, String contentType,
                                                   String contentEncoding)  
                                              throws AsyncEventException {
      try {
         boolean reductionRequested = TRUE.equals(iac.lookup(COMM_TAG));

         if (contentType.startsWith("text/html") &&
             contentEncoding == null) {
            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.INFO, 
                             this + "Modifying HTML content");
            }

            String contentLengthStr = header.getHeaderValue("Content-Length");

            if (contentLengthStr == null) {
               writeHeaders();
               addLowsrcAttrs(contentLength);
            } else {
               contentLength += addLowsrcAttrs(contentLength);
               header.replaceHeaderValue("Content-Length", "" + contentLength);
               writeHeaders();
            }

            forwardContent(contentLength);
         } else if (reductionRequested && 
                    contentType.startsWith("image/jpeg")) {
            if (reductionRequested) {
               if (Debug.on) {
                  Debug.println(Debug.ADAPTOR, Debug.INFO, 
                                this + "Reducing Jpeg");
               }

               contentLength = ReduceJpeg.reduceJpegQuality(window, currentPos, 
                                                            contentLength, 
                                                            (float) 0.1);

               header.replaceHeaderValue("Content-Length", "" + contentLength);
            } else {
               if (Debug.on) {
                  Debug.println(Debug.ADAPTOR, Debug.INFO, 
                                this + "Forwarding unreduced Jpeg");
               }
            }

            writeHeaders();
            forwardContent(contentLength);
         } else {
            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.INFO, 
                             this + "Forwarding unchanged content");
            }

            writeHeaders();
            forwardContent(contentLength);
         }
      } finally {
         if (Debug.on) {
            Debug.println(Debug.ADAPTOR, Debug.INFO, 
                          this + "Done with content.");
         }
      }
   }

   protected int addLowsrcAttrs(int contentLength) throws AsyncEventException {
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

            if (contentLength == 0) {
               return sizeChange;
            }

            tag.setTagStart(p);
            if (tag.getName().equalsIgnoreCase("img")) {
               String src = tag.getAttrValue("src");
               String lowsrc = tag.getAttrValue("lowsrc");

               if ((src != null) && (lowsrc == null)) {
                  lowsrc = src + LOW_SRC_SUFFIX;

                  if (Debug.on) {
                     Debug.println(Debug.ADAPTOR, Debug.EXTRAINFO, this + 
                                   " adding lowsrc attribute to image tag: " + 
                                   lowsrc);
                  }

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
}
