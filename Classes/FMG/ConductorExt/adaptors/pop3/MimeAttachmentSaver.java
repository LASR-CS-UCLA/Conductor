package FMG.ConductorExt.adaptors.pop3;

import java.io.*;
import java.net.*;

import FMG.Conductor.dataflow.*;
import FMG.Conductor.util.*;
import FMG.Conductor.Conductor;

import FMG.ConductorExt.adaptors.tools.*;

public class MimeAttachmentSaver extends Pop3MimeFilter {

   protected static final int SAVE_SIZE_THRESHOLD = 10240;

   protected static final String EMERGENCY_BASE_SAVE_PATH = "/tmp/Conductor";

   protected String servername;

   protected File storageDir;

   public MimeAttachmentSaver(AdaptorWindow window) {
      super(window);
   }

   protected void handleMessagePart(Header header, DataAccessPointer endP)
                                               throws AsyncEventException {
      String contentType = header.getHeaderValue("Content-Type");

      // not interested in multipart content (take it appart first)
      if ((contentType != null) &&
          contentType.substring(0, 9).equalsIgnoreCase("multipart")) {
         super.handleMessagePart(header, endP);
         return;
      }

      // not interested in small attachments
      int length = header.getPostPointer().distanceTo(endP);
      if (length < SAVE_SIZE_THRESHOLD) {
         if (Debug.on) {
            Debug.println(Debug.ADAPTOR, Debug.MOREINFO,
                          this + ": Skipping attachment due to small size: " + 
                          length);
         }
         super.handleMessagePart(header, endP);
         return;
      }

      // determine content handling
      WindowInputStream wis;
      InputStream is;
      String contentEncoding = 
                header.getHeaderValue("Content-Transfer-Encoding");
      if ((contentEncoding == null) || 
          (contentEncoding.equalsIgnoreCase("8bit")) ||
          (contentEncoding.equalsIgnoreCase("7bit")) ||
          (contentEncoding.equalsIgnoreCase("binary"))) {
         // save as is
         wis = new WindowInputStream(window, header.getPostPointer(), length);
         is = wis;
      } else if (contentEncoding.equalsIgnoreCase("base64")) {
         // decode and save
         wis = new WindowInputStream(window, header.getPostPointer(), length);
         is = new Base64InputStream(wis);
      } else {
         if (Debug.on) {
            Debug.println(Debug.ADAPTOR, Debug.MOREINFO, 
                          this + ": Skipping attachment due to unknown " + 
                          "encoding: " + contentEncoding);
         }
         super.handleMessagePart(header, endP);
         return;
      }

      // determine name of save file
      File saveFile = getSaveFile(header);

      // save the attachment
      try {
         saveAttachment(is, saveFile);
      } catch (IOException e) {
// TODO: we should put the data back if we fail writing the file
         throw new RuntimeException("Case not handled");
      }

      WindowOutputStream wos = new WindowOutputStream(wis);
      wos.setAutoFlush(false);
      wos.setSupressFlush(true);
      // replace attachment with one of type message/external?
      try {
         replaceAttachment(header, wos, saveFile.getAbsolutePath());
         wos.close();
      } catch (IOException e) {
         throw new RuntimeException("This shouldn't happen");
      }
   }

   protected File getSaveFile(Header header) {
      // get filename from contentDisposition's "filename="
      String filename;
      String contentDisposition = header.getHeaderValue("Content-Disposition");

      String lowerCD = contentDisposition.toLowerCase();
      int filenameStart = lowerCD.indexOf("filename=");

      if (filenameStart == -1) {
         filename = "attachment." + System.currentTimeMillis();
      } else {
         // skip the filename= part
         filenameStart += 9;

         // skip the equals sign
         if (contentDisposition.charAt(filenameStart) == '"') {
            filenameStart++;
         }

         // find end
         int filenameEnd = contentDisposition.length()-1;
         char finalChar = contentDisposition.charAt(filenameEnd);
         while ((finalChar == ' ') || (finalChar == '\t') ||
                (finalChar == '"') || (finalChar == '\r') || 
                (finalChar == '\n')) {
            finalChar = contentDisposition.charAt(--filenameEnd);
         }

         filename = contentDisposition.substring(filenameStart, 
                                                 filenameEnd + 1);
      }

      // make sure it's unique, or uniquify it
      File file = new File(storageDir, filename);
      for (int i = 0; file.exists(); i++) {
         file = new File(storageDir, filename + "." + i);
      }

      return file;
   }

   protected void saveAttachment(InputStream is, File file) 
                                                     throws IOException {
      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.MOREINFO, 
                       this + ": Saving attachment in " + 
                       file.getAbsolutePath());
      }

      FileOutputStream os = new FileOutputStream(file);
      byte[] buf = new byte[10240];

      while (true) {
         int len = is.read(buf);
         if (len < 0) {
            os.close();
            return;
         }
         os.write(buf, 0, len);
      }
   }

   protected void replaceAttachment(Header header, WindowOutputStream wos, 
                                    String filename) {
      // get the local host name
      if (servername == null) {
         try {
            servername = InetAddress.getLocalHost().getHostName();
         } catch (UnknownHostException e) {
            servername = "unknown";
         }
      }

      // remove all headers
      header.deleteHeader("content-type");
      header.deleteHeader("content-transfer-encoding");
      header.deleteHeader("content-id");
      header.deleteHeader("content-description");
      header.deleteHeader("content-disposition");

      // write out new contents
      PrintStream ps = new PrintStream(wos);
      ps.println("This attachment has been removed by Conductor and " + 
                 "stored to a server.");
      ps.println("You can retrieve this file from \n  " + 
                 servername + ":" + filename);
      ps.println();
      ps.flush();
   }

   protected void handleResponse(ReadOnlyRequest request,
                                 boolean isInitialHandshake)
                                                 throws AsyncEventException {
      // if a USER request was issued, save the username
      if (! isInitialHandshake && response.successfulResult()) {
         if (request.getCommand().equalsIgnoreCase("USER")) {
            setUsername(request.getArg(0));
         }
      }

      super.handleResponse(request, isInitialHandshake);
   }

   protected void setUsername(String username) {
      storageDir = Conductor.getWorkingDir(username, "MailAttachments");

      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.INFO, 
                       this + ": Files will be saved in " + storageDir);
      }
   }
}
