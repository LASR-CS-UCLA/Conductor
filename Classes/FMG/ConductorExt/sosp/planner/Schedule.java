package FMG.Conductor.sosp;

import java.io.*;
import java.util.*;

class Schedule {
    public AdaptationVector AV;
    private final float Requirement=(float)1.0;
    private final String PROBLEM="SCHEDULE";
    public Schedule() {
	AV=new AdaptationVector();
    }
    public AdaptationVector evaluate(ProblemVectorNode PVN, 
				    AdapterDB ADB) {
	RulesAssociation RulesA=new RulesAssociation("RulesSchedule1");
	if(PVN.Wireless==1) {
	    // Define Problem
	    // Fetch Htable of solutions from AdapterDB
	    // Apply Rules and find the correct Vector of Adapter
	    Hashtable AFT=(Hashtable)((ADB.DBF).get(PROBLEM));

	    for(int i=0;i<RulesA.size();i++) {
		AdaptationVector AVector=
		    (AdaptationVector)AFT.get(((Rule)RulesA.elementAt(i)).Key);
		// Scan Vector to find out what Adapter is the more 
		// sufficient to fix the problem
		System.out.println("AAAAAAA");
		AVector.Print();
		for(int j=0;j<AVector.size();j++) {
		    Adaptation A=(Adaptation)AVector.elementAt(j);
		    if((PVN.Source==1 || PVN.Destination==1)&&
		       ((ResourceNode)PVN.RNode).Compare(A.AdapterDesires)==0)
			continue;
		    Adaptation adapter=new Adaptation(A);
		    adapter.Location(new String("Left"),0);
		    AV.insertElementAt(adapter,0);
		    break;
		}
	    }
	    if(AV==null) {
		System.out.println("Appropriate adapters were not found");
	    }
	}
	return AV;
    }
}
