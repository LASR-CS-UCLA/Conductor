package FMG.Conductor.extensions.security.messages;

import FMG.Conductor.planning.messages.PlanningMessage;

public abstract class SecurityMessage extends PlanningMessage {

    /**
     * Determine whether this object is understood by the Path object.
     * @return Always returns false.
     */
    public boolean handledByPath() {
        return false;
    }

}
