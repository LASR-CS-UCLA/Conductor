package FMG.Conductor.extensions.sosp.planner;

import java.io.*;
import java.util.*;

class Planning {
    // Problem Vector contains the description of links and nodes
    public ProblemVector ProblemV;
    // Vecotor of Groups of adapters(our artificial classification
    // of adapters
    public GroupVector GroupV;
    // Rules of Association of problems and "solutions"-adapters
    //public RulesAssociation RulesA;
    // Rules of Optimization - interactions between the same kind
    // of adapters on different nodes
    //public RulesOptimization RulesO;
    // Rules of Order  - interations between the adapters of 
    // different kinds
    //public RulesOrder RulesOr;
    // Vector of resources correspondent to nodes involved into
    // the session
    //public ResourceVector ResourceV;
    // 
    // Auxiliary construction with adapters that contain LR and RL
    // directions
    public SetOfAdaptations SAdaptations;

    // Results in the form of the vector of stacks of adapter
    // deployed on the nodes involved into the session
    // from left to right
    //    public AdaptationVector AdaptationVLR;
    // Results of association in the form of the vector of stacks of adapter
    // deployed on the nodes involved into the session
    // from right to left
    //public AdaptationVector AdaptationVRL;
    public VectorAdaptationStack AdaptationStackVLR;
    // Results in the form of the vector of stacks of adapter
    // deployed on the nodes involved into the session
    // from right to left
    public VectorAdaptationStack AdaptationStackVRL;
    public int LR;
    public int RL;

    public Planning(ProblemVector PV, 
		    GroupVector GV, 
		    AdapterDB ADB) {
	LR=0;
	RL=1;
	VectorOfStacks StacksVLR=new VectorOfStacks();
	VectorOfStacks StacksVRL=new VectorOfStacks();
	AdaptationStackVLR=new VectorAdaptationStack();
	AdaptationStackVRL=new VectorAdaptationStack();
	SAdaptations = new SetOfAdaptations(PV,ADB);

	StacksVLR=SAdaptations.AdapterVectorLR();
	StacksVRL=SAdaptations.AdapterVectorRL();
	Exeplan1 PLR=new Exeplan1(StacksVLR,PV);
	ProblemVector PVReversed=new ProblemVector();
	for(int i=0;i<PV.size();i++)PVReversed.insertElementAt(PV.elementAt(i),0);
	Exeplan1 PRL=new Exeplan1(StacksVRL,PVReversed);
	AdaptationStackVLR=PLR.get();
	AdaptationStackVRL=PRL.get();
    }
    public VectorAdaptationStack GetResultLR() {
	return AdaptationStackVLR;
    }
    public VectorAdaptationStack GetResultRL() {
	return AdaptationStackVRL;
    }
}

