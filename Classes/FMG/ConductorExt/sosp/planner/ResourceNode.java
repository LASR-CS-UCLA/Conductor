/*
 * Copyright (c) 2001 The Regents of the University of California.
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 * 1. Redistributions of source code must retain the above copyright
 *    notice, this list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright
 *    notice, this list of conditions and the following disclaimer in the
 *    documentation and/or other materials provided with the distribution.
 * 3. All advertising materials mentioning features or use of this software
 *    must display the following acknowledgement:
 *      This product includes software developed by the University of
 *      California, Los Angeles and its contributors.
 * 4. Neither the name of the University nor the names of its contributors
 *    may be used to endorse or promote products derived from this software
 *    without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE REGENTS AND CONTRIBUTORS ``AS IS'' AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED.  IN NO EVENT SHALL THE REGENTS OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS
 * OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION)
 * HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT
 * LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY
 * OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF
 * SUCH DAMAGE.
 */

package FMG.ConductorExt.sosp.planner;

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
