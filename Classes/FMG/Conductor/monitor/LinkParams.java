package FMG.Conductor.monitor;

public class LinkParams {

   public static LinkParams MAX_PARAMS = new LinkParams(0, Double.MAX_VALUE);

   public long latency;
   public double bandwidth;  /* in bytes/ms */

   public LinkParams(long latency, double bandwidth)  {
      this.latency = latency;
      this.bandwidth = bandwidth;
   }
}
