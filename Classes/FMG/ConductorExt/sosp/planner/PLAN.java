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

import FMG.Conductor.planning.Planner;
import FMG.Conductor.comm.*;
import FMG.Conductor.planning.messages.*;
import FMG.Conductor.util.Direction;

public class PLAN extends Planner{

    public ProblemVector PV;
    public GroupVector GV;
    public AdapterDB ADB;
    public Planning P;
    public AdaptationVector AdaptationVLR;
    public AdaptationVector AdaptationVRL;
    public VectorAdaptationStack StackVLR;
    public VectorAdaptationStack StackVRL;
    public PlanDistro PD;

    public int PVBuilt;
    public Hashtable HT;

    public PLAN(ConnID connID, NodeID sourceAddr, int sourcePort, 
                               NodeID destAddr, int destPort) {
        super(connID);

	PVBuilt=0;
	HT=new Hashtable();
	PV=new ProblemVector();
	//PV.Print();
	//GV=new GroupVector();
	//GV.Print();
	ADB=new AdapterDB("AdapterDB");
	//ADB.Print();
	PD=PlanDistro.getNewMessage(connID);
    }

    public void addInfo(PlanningInfo pi) {
	//System.out.println("PPPPPPPPPPPPPPPPPPPPPPPPPPPPPPPP");
	ProblemVectorNode PVN=((PlanInfo) pi).PVN;//PVN.Print();
	PVN.addAddresses(pi.prevNode,pi.node,pi.nextNode);
	int flag=0;
	int PVBuilt=0;
	if(PV!=null || ((ProblemVectorNode)PV.lastElement()).Destination!=1) {
	    // The vector of problems is not completed yet
	    // If node source arrived it goes directly to Vector
	    // Otherwise it goes to Vector only if it is next neighbor
	    // for the last element in Vector
	    // Otherwise it goes to Hastable HT to be stored there
	    //PVN.Print();
	    if (PVN.Source==1) {
		// PVN is problem at node 0(SOurce)
		PV.addElement(PVN);
	    } else {
		if(PV.size()>0) {
		    ProblemVectorNode PR=(ProblemVectorNode)PV.lastElement();
		    if(((String)PR.NextNeighbor).compareTo(PVN.NodeIDN)==0) {
			PV.addElement(PVN);
			if(PVN.Destination==1) PVBuilt=1;
		    } else {
			flag=1;
			HT.put(PVN.NodeIDN,PVN);
		    }
		} else {
		    HT.put(PVN.NodeIDN,PVN);
		    flag=1;
		}
	    }
	    // If new element was added to Vector, then we scan HT
	    // May be more element can be removed from HT and added to
	    // Vector
	    if(flag==0) {
		String NextN=PVN.NextNeighbor;
		
		Enumeration e=HT.keys();
		//while(e.hasMoreElements()) {
		//  System.out.println((String)e.nextElement());
		//}
		while(HT.containsKey(NextN)) {
		    ProblemVectorNode P=
			(ProblemVectorNode)HT.get(NextN);
		    NextN=P.NextNeighbor;
		    if(P.Destination==1) PVBuilt=1;
		    PV.addElement(P);
		}
	    }
	} else {
	    // This is the case when new message about the changes
	    // in a particular node&link occur and replanning must be 
	    // done
	    int Size=PV.size();
	    for(int i=0;i<Size;i++) {
		ProblemVectorNode pvn=(ProblemVectorNode)PV.elementAt(i);
		if(pvn.NodeIDN.compareTo(PVN.NodeIDN)==0) {
		    PV.removeElementAt(i);
		    PV.insertElementAt(PVN,i);
		}
	    }
	    PVBuilt=1;
	}
	if(PVBuilt==1) {
	  
	    P=new Planning(PV,GV,ADB);
	    StackVLR=P.GetResultLR();
	    //System.out.println("RESULT OF PLANNING LeftRight");
	    //StackVLR.Print();
	    StackVRL=P.GetResultRL();
	    //System.out.println("RESULT OF PLANNING RightLeft");
	    //StackVRL.Print();
	    StackToPlanDistro();
	}
    }

    public PlanDistro formulatePlan() {
	return PD;
    }

    public void StackToPlanDistro() {
	int VLength=StackVLR.size();
	for(int i=0;i<VLength;i++) {
	    NodeID ND=((ProblemVectorNode)PV.elementAt(i)).NodeIdentification;
	    AdaptationVector AVLR=(AdaptationVector)StackVLR.elementAt(i);
	    String[] adapters=new String[AVLR.size()];
	    for(int j=0;j<AVLR.size();j++) {
		Adaptation A=(Adaptation)AVLR.elementAt(j);
		adapters[j]=A.AdapterName;
	    }
	    if(AVLR.size()>0 || i==0 || i==VLength-1)
		PD.addNode(ND,adapters,Direction.up);
	}

	VLength=StackVRL.size();
	for(int i=0;i<VLength;i++) {
	    NodeID ND=((ProblemVectorNode)PV.elementAt(i)).NodeIdentification;
	    AdaptationVector AVRL=
		(AdaptationVector)StackVRL.elementAt(VLength-i-1);
	    //AVRL.Print();
	    String[] adapters=new String[AVRL.size()];
	    for(int j=0;j<AVRL.size();j++) {
		Adaptation A=(Adaptation)AVRL.elementAt(j);
		adapters[j]=A.AdapterName;
	    }
	    //	    StackVRL.Print();
	    if(AVRL.size()>0 || i==0 || i==VLength-1)
		PD.insertNode(ND,adapters,Direction.down);
	}
    }

    /*
    public static void main(String argv[]) {
	PLAN P = new PLAN();
	ProblemVectorNode PVN;
	try {
	    DataInputStream inFile;
	    inFile = new DataInputStream(
		     new BufferedInputStream(
		     new FileInputStream("ProblemVector")));
	    for(;;) {
		PVN=new ProblemVectorNode(inFile);
		if(PVN.NodeIDN==null)break;
		P.LinkNodeInclude(PVN);
	    }
	} catch (IOException e) { 
	    System.out.println("IO is suffered ");
	}
    }
    */
}

