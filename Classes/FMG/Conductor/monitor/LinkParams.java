package FMG.Conductor.monitor;

/**
 * The LinkParams class is used to specify to an EnvMonitor class the
 * characteristics desired/expected for this data flow.
 * Currently the specification is very limited, reflecting only latency
 * and bandwidth requirements.
 *
 * @author Mark Yarvis (yarvis@fmg.cs.ucla.edu)
 * @version $Revision: 1.3 $
 */

public class LinkParams {

   /** An object that specifies the maximum possible parameters. */
   public static LinkParams MAX_PARAMS = new LinkParams(0, Double.MAX_VALUE);

   /** The expected/desired latency for the datapath (in ms) */
   public long latency;

   /** The expected/desired bandwidth for the datapath (in bytes/ms) */
   public double bandwidth;

   /**
    * Create a new LinkParams object with the given parameters.
    * @param latency The latency to set in this object.
    * @param bandwidth The bandwidth to set in this object.
    */
   public LinkParams(long latency, double bandwidth)  {
      this.latency = latency;
      this.bandwidth = bandwidth;
   }
}
