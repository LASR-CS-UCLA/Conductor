package FMG.Conductor.extensions.sosp.planner;

import java.io.*;
import java.util.*;

class AdaptationVector extends Vector {

    public void Print() {
	int Size=this.size();
	for(int i=0;i<Size;i++) {
	    Adaptation A=(Adaptation)this.elementAt(i);
	    A.Print();
	}
    }

}
