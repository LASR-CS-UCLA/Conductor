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

package FMG.ConductorExt.sosp.planner;

import java.io.*;

import FMG.Conductor.comm.*;
import FMG.Conductor.planning.messages.PlanningInfo;
import FMG.Conductor.util.Recycler;

public class PlanInfo extends PlanningInfo {

   private static Recycler recycler = new Recycler(PlanInfo.class);

   ProblemVectorNode PVN;

   private static int messageID = 101;

   public static void registerSelf() {
      BasicMessageInputStream.registerMessagePrototype(
                                       (Message) recycler.getOne(), messageID);
   }

   public int getMessageID() {
      return messageID;
   }

   public Message readNewMessage(DataInputStream is) throws IOException {
      return PlanInfo.getNewMessage(is);
   }

   public static PlanInfo getNewMessage(ConnID connID, NodeID addr, 
                                        NodeID prev, NodeID interfaceToPrev,
                                        NodeID next, NodeID interfaceToNext,
                                        boolean isPlanner, boolean isRoot,
                                        ProblemVectorNode pvn) {
      PlanInfo pi = (PlanInfo) recycler.getOne();
      pi.initMessage(connID, addr, prev, 
                     interfaceToPrev, next, interfaceToNext, 
                     isPlanner, isRoot);
      pi.PVN = pvn;
      return pi;
   }

   public static PlanningInfo getNewMessage(DataInputStream is) 
                                                      throws IOException {
      PlanInfo pi = (PlanInfo) recycler.getOne();
      pi.receiveSelf(is);
      return pi;
   }

   public void receiveSelf(DataInputStream is) throws IOException {
      super.receiveSelf(is);
      PVN = new ProblemVectorNode();
      PVN.receiveSelf(is);
   }

   public void sendSelf(DataOutputStream os) throws IOException {
      super.sendSelf(os);
      PVN.sendSelf(os);
   }

   public String toString() {
      return "PlanInfo(" + node + ")";
   }

}
