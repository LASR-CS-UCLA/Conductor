package FMG.Conductor.extensions.sosp.planner;

import java.io.*;
import java.util.*;

class ProblemVector extends Vector{

    public void Print() {
	int Size=this.size();
	for(int i=0;i<Size;i++) {System.out.println("AAAAAAAAA "+Size);
	    ProblemVectorNode PVN=(ProblemVectorNode)this.elementAt(i);
	    PVN.Print();
	}
    }
    public void FixResource(AdaptationEntity AE, int i) {
	ProblemVectorNode PVN=new ProblemVectorNode();
	ProblemVectorNode PVN1=new ProblemVectorNode();
	PVN=(ProblemVectorNode)this.elementAt(i);
	if(i<AE.StartNode)PVN1=(ProblemVectorNode)this.elementAt(AE.StartNode);
	if(i>AE.EndNode)PVN1=(ProblemVectorNode)this.elementAt(AE.EndNode);
	PVN1.ReturnResources(AE);
	PVN.TakeResources(AE);
    }
}
