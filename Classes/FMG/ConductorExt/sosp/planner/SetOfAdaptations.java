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
import java.util.*;

class  SetOfAdaptations {

    private final int LR=0;
    private final int RL=1;

    public VectorOfStacks VectorOfStacksLR;
    public VectorOfStacks VectorOfStacksRL;
    // VectorStacks contains stacks of AdaptationEntity's
    // Stack is also vector

    public SetOfAdaptations(ProblemVector PV,
			    AdapterDB ADB) {

	// Process ProblemVector PV
	int Size=PV.size();
	    VectorOfStacksLR=new VectorOfStacks();
	    VectorOfStacksRL=new VectorOfStacks();

	for(int i=0;i<Size;i++) {
	    // Stacks that keep Adaptations for this Link&Node
	    AdapterEntityStack AESLR=new AdapterEntityStack();
	    AdapterEntityStack AESRL=new AdapterEntityStack();

	    // Convert link&node description into Problem
	    ProblemVectorNode PVN=(ProblemVectorNode)PV.elementAt(i);
	    
	    AdaptationVector Adapters=LinkNodeDescriptionToProblem(PVN,
								   ADB);
	    
	    int Size1=Adapters.size();
	    for(int j=0;j<Size1;j++) {
		// Put adapter into AdapterEntity's(one for LR, one for RL)
		Adaptation A=(Adaptation)Adapters.elementAt(j);
		AdaptationEntity AELR=new AdaptationEntity(A,
							   PVN.NodeIDN,
							   i,
							   PVN.NextNeighbor,
							   i+1,
							   LR,
							   Size);
		AdaptationEntity AERL=new AdaptationEntity(new Adaptation(A),
							   PVN.NodeIDN,
							   i,
							   PVN.NextNeighbor,
							   i+1,
							   RL,
							   Size);
		AELR.Instruction(LR);
		AERL.Instruction(RL);
		//System.out.println("LLLLLLLLLLLLLLLLLLL");
		//AELR.Print();
		//AERL.Print();
		//System.out.println("KKKKKKKKKKKKKKKKKKK");
		// Put AdapterEntities into Stacks
		AESLR.addElement(AELR);
		//System.out.println("KKKKKKKKKKKKKKKKKKK");
		AESRL.addElement(AERL);
		//System.out.println("KKKKKKKKKKKKKKKKKKK");
	    }
	    // Put Stacks into VectorStacks
	    VectorOfStacksLR.addElement(AESLR);
	    VectorOfStacksRL.insertElementAt(AESRL,0);
	}
	//System.out.println("VECTORS OF ADAPTER STACKSRL");
	//VectorOfStacksRL.Print();
	//System.out.println("VECTORS OF ADAPTER STACKSLR");
	//VectorOfStacksLR.Print();
    }

    private AdaptationVector 
	LinkNodeDescriptionToProblem(
				     ProblemVectorNode PVN,
				     AdapterDB ADB){
	AdaptationVector A=new AdaptationVector();
	AdaptationVector AA=new AdaptationVector();

	Compress COMPRESS=new Compress();
	Encrypt ENCRYPT=new Encrypt();
	Schedule SCHEDULE=new Schedule();

	if((AA=COMPRESS.evaluate(PVN,ADB))!=null) {
	    for(int i=0;i<AA.size();i++)A.addElement(AA.elementAt(i));
	}
	if((AA=ENCRYPT.evaluate(PVN,ADB))!=null) {
	    for(int i=0;i<AA.size();i++)A.addElement(AA.elementAt(i));
	}
	if((AA=SCHEDULE.evaluate(PVN,ADB))!=null) {
	    for(int i=0;i<AA.size();i++)A.addElement(AA.elementAt(i));
	}

	return A;
    }
    public VectorOfStacks AdapterVectorLR() {
	return VectorOfStacksLR;
    }

    public VectorOfStacks AdapterVectorRL() {
	return VectorOfStacksRL;
    }
}
