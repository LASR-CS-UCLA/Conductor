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

class AdaptationEntity {

    Adaptation Adapter;
    String StartAddress;
    int StartNode;
    String EndAddress;
    int EndNode;

    public AdaptationEntity(AdaptationEntity AE) {
	Adapter=new Adaptation(AE.Adapter);
	StartAddress=new String(AE.StartAddress);
	StartNode=AE.StartNode;
	EndAddress=new String(AE.EndAddress);
	EndNode=AE.EndNode;  
    }

    public AdaptationEntity(Adaptation A,
			    String NodeIDN,
			    int NodeNumber,
			    String NextNodeID,
			    int NextNodeNumber,
			    int direction,
			    int NumberOfNodes) {
	//Adapter=new Adaptation();
	Adapter=A;
	if(direction==0) {
	    StartAddress=new String(NodeIDN);
	    StartNode=NodeNumber;
	    EndAddress=new String(NextNodeID);
	    EndNode=NextNodeNumber;
	} else {
	    StartAddress=new String(NextNodeID);
	    StartNode=NumberOfNodes-NextNodeNumber-1;
	    EndAddress=new String(NodeIDN);
	    EndNode=NumberOfNodes-NodeNumber-1;
	}
    }
    public int Extensible() {
	return Adapter.extensible();
    }

    public void ChangeEnd(int i) {
	EndNode=i;
    }

    public void ChangeStart(int i) {
	StartNode=i;
    }

    public void Print() {
	System.out.println("ADAPTATION ENTITY************************************");
	Adapter.Print();
	System.out.println("StartAddress "+StartAddress);
	System.out.println("StartNode "+StartNode);
	System.out.println("EndAddress "+EndAddress);
	System.out.println("EndNode "+EndNode);
    }
    public void Instruction(int i) {
	if(((String)Adapter.Problem).indexOf("SCHEDULE")==0) {
	    if(((String)Adapter.Instruction).indexOf("Left")==0 && i==1) {
		//Left node is wireless ;) i=1 means data here goes right to left
		// then trigger is here
		String s=Adapter.Part(4);
		Adapter.Name(s);
	    }
	}
    }
}
