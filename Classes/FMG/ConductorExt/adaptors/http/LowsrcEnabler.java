package FMG.ConductorExt.adaptors.http;

import java.util.Enumeration;
import java.io.*;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

public class LowsrcEnabler extends HtmlAdaptor {

   static final String LOW_SRC_SUFFIX = "__LoWsRc";

   public LowsrcEnabler(AdaptorWindow window) {
      super(window);
   }

   protected void handleContent(int contentLength, String contentType,
                                                   String contentEncoding)  
                                              throws AsyncEventException {
      if (contentType.startsWith("text/html") &&
          contentEncoding == null) {
System.out.println(this + ": Handling HTML");
         String contentLengthStr = getHeaderValue("Content-Length");

         if (contentLengthStr == null) {
            writeHeaders();
            addLowsrcAttrs(contentLength);
         } else {
System.out.println("Old content length is " + contentLength);
            contentLength += addLowsrcAttrs(contentLength);
            replaceHeaderValue("Content-Length", "" + contentLength);
System.out.println("New content length is " + contentLength);
            writeHeaders();
         }
      }

System.out.println(this + ": Forwarding modified content");
      // forward any and all content
      try {
         forwardContent(contentLength);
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
}
