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

class Planning {
    // Problem Vector contains the description of links and nodes
    public ProblemVector ProblemV;
    // Vecotor of Groups of adapters(our artificial classification
    // of adapters
    public GroupVector GroupV;
    // Rules of Association of problems and "solutions"-adapters
    //public RulesAssociation RulesA;
    // Rules of Optimization - interactions between the same kind
    // of adapters on different nodes
    //public RulesOptimization RulesO;
    // Rules of Order  - interations between the adapters of 
    // different kinds
    //public RulesOrder RulesOr;
    // Vector of resources correspondent to nodes involved into
    // the session
    //public ResourceVector ResourceV;
    // 
    // Auxiliary construction with adapters that contain LR and RL
    // directions
    public SetOfAdaptations SAdaptations;

    // Results in the form of the vector of stacks of adapter
    // deployed on the nodes involved into the session
    // from left to right
    //    public AdaptationVector AdaptationVLR;
    // Results of association in the form of the vector of stacks of adapter
    // deployed on the nodes involved into the session
    // from right to left
    //public AdaptationVector AdaptationVRL;
    public VectorAdaptationStack AdaptationStackVLR;
    // Results in the form of the vector of stacks of adapter
    // deployed on the nodes involved into the session
    // from right to left
    public VectorAdaptationStack AdaptationStackVRL;
    public int LR;
    public int RL;

    public Planning(ProblemVector PV, 
		    GroupVector GV, 
		    AdapterDB ADB) {
	LR=0;
	RL=1;
	VectorOfStacks StacksVLR=new VectorOfStacks();
	VectorOfStacks StacksVRL=new VectorOfStacks();
	AdaptationStackVLR=new VectorAdaptationStack();
	AdaptationStackVRL=new VectorAdaptationStack();
	SAdaptations = new SetOfAdaptations(PV,ADB);

	StacksVLR=SAdaptations.AdapterVectorLR();
	StacksVRL=SAdaptations.AdapterVectorRL();
	Exeplan1 PLR=new Exeplan1(StacksVLR,PV);
	ProblemVector PVReversed=new ProblemVector();
	for(int i=0;i<PV.size();i++)PVReversed.insertElementAt(PV.elementAt(i),0);
	Exeplan1 PRL=new Exeplan1(StacksVRL,PVReversed);
	AdaptationStackVLR=PLR.get();
	AdaptationStackVRL=PRL.get();
    }
    public VectorAdaptationStack GetResultLR() {
	return AdaptationStackVLR;
    }
    public VectorAdaptationStack GetResultRL() {
	return AdaptationStackVRL;
    }
}

