package FMG.ConductorExt.planners.template;

import java.util.*;

import FMG.Conductor.util.Debug;

class Requirements {

   ItemList preferredDataMods;
   ItemList badDataMods;

   AttrCompList netRequirements;

   Requirements(Hashtable infoTable) {
      preferredDataMods = new ItemList(infoTable, 
                                       "UserPrefs.DataMods.Preferred.");
      badDataMods = new ItemList(infoTable, "UserPrefs.DataMods.Bad.");

      try {
         netRequirements = new AttrCompList(infoTable, 
                                         "UserPrefs.LinkRequirement.");
      } catch (FieldFormatException e) { 
         if (Debug.on) {
            Debug.println(Debug.WARNING, 
                          "Bad network requriement in user prefs: " + e);
         }
      }
   }

   boolean hasAcceptableDataMods(Template t) {
      String[] mods = t.getDataMods().getItems();

      for (int i = 0; i < mods.length; i++) {
         if (badDataMods.contains(mods[i])) {
            return false;
         }
      }

      return true;
   }

   int getDataModRanking(String mod) {
      int rank = preferredDataMods.getIndex(mod);
      if (rank < 0) {
         return preferredDataMods.size() + 1;
      } else {
         return rank + 1;
      }
   }

   AttrCompList getNetRequirements() {
      return netRequirements;
   }

   public String toString() {
      StringBuffer sb = new StringBuffer("Requirements[");
      sb.append("preferredMods:");
      sb.append(preferredDataMods.toString());
      sb.append("badMods:");
      sb.append(badDataMods.toString());
      sb.append("netReqs:");
      sb.append(netRequirements.toString());
      sb.append("]");
      return sb.toString();
   }

}
