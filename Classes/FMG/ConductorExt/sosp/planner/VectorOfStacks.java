package FMG.Conductor.extensions.sosp.planner;

import java.io.*;
import java.util.*;

class VectorOfStacks extends Vector{

    public void Print() {
	int Size=this.size();
	for(int i=0;i<Size;i++) {
	    AdapterEntityStack AES=(AdapterEntityStack)this.elementAt(i);
	    System.out.println("******************LAYERLayer # "+i);
	    AES.Print();
	}
    }

}
