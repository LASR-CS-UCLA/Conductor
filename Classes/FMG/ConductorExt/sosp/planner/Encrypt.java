package FMG.Conductor.extensions.sosp.planner;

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
