package FMG.ConductorExt.adaptors.http;

public class RenderAsciiImage {
	static {
	System.loadLibrary("condext");
	}

public static native char[] RenderAscii(int []input);
}
