package FMG.Conductor.extensions.sosp.planner;

import java.io.*;
import java.util.*;

class VectorAdaptationStack extends Vector{

    public void Print() {
	int Size=this.size();
	for(int i=0;i<Size;i++) {
	    AdaptationVector AV=(AdaptationVector)this.elementAt(i);
	    System.out.println("Next Adaptation Stack of result # "+i);
	    AV.Print();
	}
    }

}
