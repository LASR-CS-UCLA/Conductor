package FMG.Conductor.extensions.sosp.planner;

import java.io.*;
import java.util.*;

class  RulesAssociation extends Vector{
    public RulesAssociation(String File) {
	try {
	    DataInputStream inFile;
	    inFile = new DataInputStream(
		     new BufferedInputStream(
		     new FileInputStream(File)));
	    for(;;) {
		Rule R=new Rule();
		R.RuleRead(inFile);
		if(R.Name==null) break;
		this.addElement(R);
	    }
	} catch (IOException e) { 
	    System.out.println("IO is suffered ");
	}
    }
    public void Print() {
	System.out.println("Rules*******");
	for(int i=0;i<this.size();i++) ((Rule)this.elementAt(i)).Print();
    }
}
