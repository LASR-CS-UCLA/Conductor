package FMG.Conductor.extensions.sosp.planner;

import java.io.*;
import java.util.*;
import java.lang.*;


class Rule {
    public String Name;
    public String Key;
    public Rule(){}
    public Rule RuleRead(DataInputStream inFile) {
	String line;
	try {
	    line=inFile.readLine();
	    if(line!=null) {
		Name=line.substring(0,line.indexOf(":"));
		Key=line.substring(line.indexOf(":")+1, line.length());
	    }
	} catch (IOException e) { 
	    System.out.println("IO is suffered ");
	}
	return this;
    }
    public void Print() {
	System.out.println(Name+":"+Key);
    }
}
