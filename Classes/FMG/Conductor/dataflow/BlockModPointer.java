package FMG.Conductor.dataflow;

import FMG.Conductor.dataflow.messages.DataFragment;
import FMG.Conductor.util.Direction;

// TODO: deal with segment numbering issues

public class BlockModPointer extends DataAccessPointer {

   public void insertBytes(byte[] bytes, int sourceStart, int sourceLen) {
      StreamElem pos = next(Direction.up);

      while (sourceLen > 0) {
         DataFragment newFragment = DataFragment.getNewMessage(bytes,
                                                       sourceStart, sourceLen);
         sourceLen -= newFragment.length();
         sourceStart += newFragment.length();
         pos.insert(newFragment, Direction.down);
      }
   }
}
