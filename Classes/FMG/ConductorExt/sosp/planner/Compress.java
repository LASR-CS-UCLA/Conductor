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

class  Compress {
    public AdaptationVector AV;
    private final String PROBLEM="COMPRESS";
    public Compress() {
	AV=new AdaptationVector();
    }
    public AdaptationVector evaluate(ProblemVectorNode PVN, 
				    AdapterDB ADB) {
	RulesAssociation RulesA=new RulesAssociation("RulesCompress1");
	if(PVN.Throughput < PVN.ThroughputDesired) {
	    //System.out.println("AAAAAAAAAAAAAAAAAAAAAA");
	    // Define Problem
	    // Fetch Htable of solutions from AdapterDB
	    float Requirement=(float)PVN.Throughput/PVN.ThroughputDesired;
	    // Apply Rules and find the correct Vector of Adapter
	    Hashtable AFT=(Hashtable)((ADB.DBF).get(PROBLEM));
	    float Aratio=(float)1.0;
	    Adaptation AdaptationChosen;
	    for(int i=0;i<RulesA.size();i++) {
		String key=((Rule)RulesA.elementAt(i)).Key;
		Enumeration e=AFT.keys();
		//while(e.hasMoreElements())
		//  System.out.println((String)e.nextElement());
		//  System.out.println("SSSSSSSSS"+key+" "+AFT.containsKey(key)+" "+Aratio+" "+Requirement);
		if(!AFT.containsKey(key))continue;
		AdaptationVector AVector=
		    (AdaptationVector)AFT.get(key);
		// Scan Vector to find out what Adapter is the more 
		// sufficient to fix the problem
		AdaptationChosen=null;
		float Ratio=(float)1.0;
		int flag=0;
		for(int j=0;j<AVector.size();j++) {
		    Adaptation A=(Adaptation)AVector.elementAt(j);
		    if((PVN.Source==1 || PVN.Destination==1)&&
		       ((ResourceNode)PVN.RNode).Compare(A.AdapterDesires)==0)
			continue;

		    if(Ratio>A.ReduceEnlargeData) {
			AdaptationChosen=A;
			Ratio=A.ReduceEnlargeData;
			if(Aratio*A.ReduceEnlargeData<Requirement) {
			    Adaptation adapter=new Adaptation(A);
			    flag=1;
			    AV.insertElementAt(adapter,0);
			    Aratio*=A.ReduceEnlargeData;
			    break;
			}
		    }
		    
		}
		if(flag==0) {
		    if(AdaptationChosen!=null) {
			Adaptation adapter=new Adaptation(AdaptationChosen);
			AV.insertElementAt(adapter,0);
			Aratio=Aratio*AdaptationChosen.ReduceEnlargeData;
		    }
		} else {
		    break;
		}
	    }
	    if(Aratio>Requirement) {
		System.out.println("Appropriate adapters were not found");
	    }

	}
	return AV;
    }
}
