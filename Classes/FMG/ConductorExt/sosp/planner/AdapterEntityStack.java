package FMG.Conductor.extensions.sosp.planner;

import java.io.*;
import java.util.*;

class AdapterEntityStack extends Vector{

    public void Print() {
	int Size=this.size();
	for(int i=0;i<Size;i++) {
	    AdaptationEntity AE=(AdaptationEntity)this.elementAt(i);
	    AE.Print();
	}
    }

}
