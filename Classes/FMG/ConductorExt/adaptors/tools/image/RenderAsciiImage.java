package FMG.ConductorExt.adaptors.tools.image;

public class RenderAsciiImage {
	static {
	System.loadLibrary("condaa");
	}

public static synchronized native char[] RenderAscii(int []input);
}
