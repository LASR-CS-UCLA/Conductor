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

class Encrypt {
    public AdaptationVector AV;
    private final float Requirement=(float)1.0;;
    private String PROBLEM;

    public Encrypt() {
	PROBLEM=new String("ENCRYPT");  
	AV=new AdaptationVector();
    }
    public AdaptationVector evaluate(ProblemVectorNode PVN, 
				    AdapterDB ADB) {
	RulesAssociation RulesA=new RulesAssociation("RulesEncrypt1");
	if(PVN.LinkUnsafety < Requirement) {
	    // Define Problem
	    // Fetch Htable of solutions from AdapterDB
	    // Apply Rules and find the correct Vector of Adapter
	    Hashtable AFT=(Hashtable)((ADB.DBF).get(PROBLEM));
	    float Aratio=PVN.LinkUnsafety;
	    for(int i=0;i<RulesA.size();i++) {

		AdaptationVector AVector=
		    (AdaptationVector)AFT.get(((Rule)RulesA.elementAt(i)).Key);

		// Scan Vector to find out what Adapter is the more 
		// sufficient to fix the problem
		Adaptation AdaptationChosen=null;
		float Ratio=0;
		int flag=0;
		for(int j=0;j<AVector.size();j++) {
		    Adaptation A=(Adaptation)AVector.elementAt(j);
		    if(Ratio<A.EnlargeSecrecy) {
			AdaptationChosen=A;
			Ratio=A.EnlargeSecrecy;
			if(Aratio*A.EnlargeSecrecy<Requirement) {
			    if((PVN.Source==1 || PVN.Destination==1)&&
			       ((ResourceNode)PVN.RNode).
			       Compare(A.AdapterDesires)==0)continue;
			    Adaptation adapter=new Adaptation(A);
			    flag=1;
			    AV.insertElementAt(adapter,0);
			    Aratio*=A.EnlargeSecrecy;
			    break;
			    
			}
		    }
		}
		if(flag==0) {
		    Adaptation adapter=new Adaptation(AdaptationChosen);

		    AV.insertElementAt(adapter,0);
		    Aratio=Aratio*AdaptationChosen.EnlargeSecrecy;
		} else {
		    break;
		}
	    }
	    if(Aratio<Requirement) {
		System.out.println("Appropriate adapters were not found");
	    }
	}
	return AV;
    }
}
