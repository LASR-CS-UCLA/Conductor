package FMG.Conductor.extensions.sosp.planner;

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
