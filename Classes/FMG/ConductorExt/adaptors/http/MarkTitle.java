package FMG.ConductorExt.adaptors.http;

import java.util.Enumeration;
import java.io.*;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;

/**
 * This adpator looks for HTML content in HTTP streams and adds a "(C)"
 * to the page title.  Presumably this would help the user know that 
 * Conductor is adapting the stream.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.7 $      
 */
public class MarkTitle extends HtmlAdaptor {

   public MarkTitle(AdaptorWindow window, String parameter) {
      super(window, parameter);
   }

   protected void handleContent(int contentLength, String contentType,
                                                   String contentEncoding)  
                                              throws AsyncEventException {
      if (contentType.startsWith("text/html") &&
          contentEncoding == null) {
System.out.println(this + ": Handling HTML");
         String contentLengthStr = header.getHeaderValue("Content-Length");

         if (contentLengthStr == null) {
            writeHeaders();
            markHtmlTitle(Integer.MAX_VALUE);
         } else {
            contentLength += markHtmlTitle(contentLength);
            header.replaceHeaderValue("Content-Length", "" + contentLength);
            writeHeaders();
         }

      } else {
System.out.println(this + " Ignoring content type: " + contentType + " encoding: " + contentEncoding);
         writeHeaders();
      }

      // forward any and all content
      forwardContent(contentLength);

System.out.println(this + ": Done with content");
   }

   int markHtmlTitle(int contentLength) throws AsyncEventException {
      DataAccessPointer startP = new DataAccessPointer();
      DataAccessPointer endP = null;

      currentPos.insertPointer(startP);

      TagParser tag = new TagParser();
      String tagName;

      try {
         while (true) {
            contentLength -= advanceToTag(startP, contentLength);
            if (contentLength == 0) {    // no more tags, stop looking
               return 0;
            }

            tag.setTagStart(startP);
            tagName = tag.getName();
//System.out.println("Got tag: " + tagName);
 
            if (tagName.equalsIgnoreCase("title")) { // found!
               break;
            }

            if (tagName.equalsIgnoreCase("body")) {  // stop looking
               return 0;
            }
            contentLength -= startP.movePastByte((byte) '>');
         }

         // at this point, startP is before <title>

         endP = new DataAccessPointer();
         startP.insertPointer(endP);

         while (true) {
            // find next tag
            contentLength -= endP.movePastByte((byte) '>');
            contentLength -= advanceToTag(endP, contentLength);

            if (contentLength == 0) {  // we didn't find </title>
               return 0;
            }
         
            tag.setTagStart(endP);
            tagName = tag.getName();

            if (tagName.equalsIgnoreCase("/title")) {
               break;                                  // found!
            }

            if (tagName.equalsIgnoreCase("body")) {
               return 0;                               // give up!
            }
         }

         // at this point endP follows the title text.

// TODO: why did calling this method without a direction hang?
         int titleLen = startP.distanceTo(endP, Direction.up);
         byte[] buf = new byte[titleLen + 4];

         startP.getBytes(buf, 0, 0, titleLen);

         // add "(C)" to the end of the title
         buf[titleLen] = (byte) ' ';
         buf[titleLen+1] = (byte) '(';
         buf[titleLen+2] = (byte) 'C';
         buf[titleLen+3] = (byte) ')';

//IOManager.dumpAllDatapaths();
         startP.replaceBytes(buf, 0, titleLen + 4, 0, titleLen);
//IOManager.dumpAllDatapaths();

         // return the change in data size;
         return 4;
      } finally {
         // clean up
         startP.removeSelf();
         if (endP != null) {
            endP.removeSelf();
         }
      }
   }
}
