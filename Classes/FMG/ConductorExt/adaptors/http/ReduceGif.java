/*
 * Copyright (c) 2001 The Regents of the University of California.
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 * 1. Redistributions of source code must retain the above copyright
 *    notice, this list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright
 *    notice, this list of conditions and the following disclaimer in the
 *    documentation and/or other materials provided with the distribution.
 * 3. All advertising materials mentioning features or use of this software
 *    must display the following acknowledgement:
 *      This product includes software developed by the University of
 *      California, Los Angeles and its contributors.
 * 4. Neither the name of the University nor the names of its contributors
 *    may be used to endorse or promote products derived from this software
 *    without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE REGENTS AND CONTRIBUTORS ``AS IS'' AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED.  IN NO EVENT SHALL THE REGENTS OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS
 * OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION)
 * HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT
 * LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY
 * OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF
 * SUCH DAMAGE.
 */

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
 * @version  $Revision: 1.7 $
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






