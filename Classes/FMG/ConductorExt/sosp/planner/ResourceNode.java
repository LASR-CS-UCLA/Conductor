package FMG.Conductor.extensions.sosp.planner;

import java.io.*;
import java.util.*;

class ResourceNode {

    // Node Resources
    // CPU power (cycles per second ?)
    int CPUPower;
    // Memory (MB)
    int Memory;
    // HD
    int HD;
    public ResourceNode() {}
    public ResourceNode(int CPU,int Mem,int HDrive) {
	CPUPower=CPU;
	Memory=Mem;
	HD=HDrive;
    }
    public ResourceNode(ResourceNode RN) {
	CPUPower=RN.CPUPower;
	Memory=RN.Memory;
	HD=RN.HD;
    }
    public void Print() {
	System.out.println("Resource of Node: ");
	System.out.println("CPUPower:"+CPUPower);
	System.out.println("Memory: "+Memory);
	System.out.println("HD: "+HD);
    }
    public int Compare(ResourceNode D) {
	if(D.CPUPower>CPUPower&&D.Memory>Memory&&D.HD>HD) {
	    System.out.println("Not enough resources on the Node");
	    this.Print();
	    D.Print();
	    return 0;
	} else return 1;
    }

    public void ReturnResources(AdaptationEntity AE) {
	CPUPower=CPUPower+AE.Adapter.AdapterDesires.CPUPower;
	Memory=Memory+AE.Adapter.AdapterDesires.Memory;
	HD=HD+AE.Adapter.AdapterDesires.HD;
    }

    public void TakeResources(AdaptationEntity AE) {
	CPUPower=CPUPower-AE.Adapter.AdapterDesires.CPUPower;
	Memory=Memory-AE.Adapter.AdapterDesires.Memory;
	HD=HD-AE.Adapter.AdapterDesires.HD;

    }
    public void sendSelf(DataOutputStream is) throws IOException {
	is.writeInt(CPUPower);
	is.writeInt(Memory);
	is.writeInt(HD);
    }

    public void receiveSelf(DataInputStream os) throws IOException {
	CPUPower=os.readInt();
	Memory=os.readInt();
	HD=os.readInt();
    }
}
