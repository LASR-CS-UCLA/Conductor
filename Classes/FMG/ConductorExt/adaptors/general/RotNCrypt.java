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

package FMG.ConductorExt.adaptors.general;

import FMG.Conductor.util.*;
import FMG.Conductor.comm.*;
import FMG.Conductor.dataflow.*;

/**
 * This adaptor provides rot-n encryption.  It should be used in pairs where
 * the the first adaptor receives a + argument and the second receives a -
 * argument.  Arguments take the form +num and -num, where num is a value
 * from 0 to 255 to add to or subtract from each byte in the stream.
 * <p>
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.3 $
 */

public class RotNCrypt extends Adaptor {

   DataAccessPointer pointer = new DataAccessPointer();

   boolean add;
   byte offset;

   public RotNCrypt(AdaptorWindow window, String parameter) {
      super(window, parameter);

      if (Debug.on) {
         Debug.println(Debug.ADAPTOR, Debug.INFO, this + " instantiated");
      }

      if (parameter == null) {
         throw new RuntimeException(this + " requires a parameter");
      }

      if (parameter.charAt(0) == '+') {
         add = true;
         offset = (byte) Integer.parseInt(parameter.substring(1));
      } else if (parameter.charAt(0) == '-') {
         add = false;
         offset = (byte) Integer.parseInt(parameter.substring(1));
      } else {
         throw new RuntimeException(this + " invalid parameter: " + 
                                           parameter);
      }
   }

   void processWindow(int len) {
      for (int i = 0; i < len ; i++) {
         if (add) {
            pointer.replaceByte(i, (byte) (pointer.getByte(i) + offset));
         } else {
            pointer.replaceByte(i, (byte) (pointer.getByte(i) - offset));
         }
      }
      pointer.advance(len);
   }

   public void handleFlow() {
      if (Debug.on) {
         Debug.print(Debug.ADAPTOR, Debug.INFO, "(");
      }

      window.insertPointer(pointer);

      while (true) {
         try {
            int len = window.expand();
            if (Debug.on) {
               Debug.println(Debug.ADAPTOR, Debug.DETAIL, 
                             this + ": moving " + len + " bytes");
            }
            processWindow(len);
            window.contract(pointer);
         } catch (ClosureException e) {
            if (Debug.on) {
               Debug.print(Debug.ADAPTOR, Debug.INFO, ")");
            }

            pointer.removeSelf();

            if (! window.outputClosed()) {
               window.contract();
            }
            window.closeOutput();
            return;
         } catch (PlanChangedException e) {
            processWindow(window.size());
            pointer.removeSelf();
            window.advanceSwitchPlan();
            window.insertPointer(pointer);
         } catch (RollbackOccurredException e) {
            Debug.println(this + " Rollback occurred.");
            window.insertPointer(pointer);
            if (window.size()!=0) {
               processWindow(window.size());
            }
         } catch (AsyncEventException e) {
            throw new RuntimeException("Unexpected exception: " + e);
         }
      }
   }

   public static CompositionType compositionType(String parameters) {
      if (parameters.charAt(0) == '+') {
         return CompositionType.PUSH;
      } else if (parameters.charAt(0) == '-') {
         return CompositionType.POP;
      } else {
         return CompositionType.NONE;
      }
   }
}
