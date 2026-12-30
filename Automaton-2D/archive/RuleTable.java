public class RuleTable
{
    /*
     This class implements a Rule Table. A Rule Table describes the behavior of a
     particular Rule. It is a mapping of each possible input state to the resulting
     output state. Each unique Rule has a corresponding (unique) Rule Table.
    */

    private static final int LEFT_STATE_COLUMN = 0;
    private static final int CURRENT_STATE_COLUMN = 1;
    private static final int RIGHT_STATE_COLUMN = 2;
    private static final int ACTION_COLUMN = 3;

    /*
      Each row holds the 4 integer fields of a Rule: leftState, currentState, rightState, action. It
      identifies a particular situation in the simulation. A situation is defined by the Agent's
      current state, the state of its left-hand nearest neighbor and the state of its right-hand
      nearest neighbor.
     */
    private int[][] situations = new int[8][4]; ;


    public RuleTable()
    {
        /* class constructor */

    }


    public int  addRule(int leftState,
                        int currentState,
                        int rightState,
                        int action) throws IllegalArgumentException
    {
        /*
         Add a row to this Rule's ruleset. All arguments represent a binary choice. Therefore, each
         must be either 0 or 1. We choose not to make these parameters type bool for future extension of
         this class. Returns the ID of the added row.
        */
        if (currentState < 0 || currentState > 1)
            throw new IllegalArgumentException("a Rule's currentState must be either 0 or 1: " + currentState);
        if (leftState < 0 || leftState > 1)
            throw new IllegalArgumentException("a Rule's leftState must be either 0 or 1: " + leftState);
        if (rightState < 0 || rightState > 1)
            throw new IllegalArgumentException("a Rule's rightState must be either 0 or 1: " + rightState);
        if (action < 0 || action > 1)
            throw new IllegalArgumentException("a Rule's action must be either 0 or 1: " + action);

        /*
           Figure out which row in our ruleset to update. The leftState, currentState and rightState
           (in that order) identify which row to update. For example, leftState=0, currentState=1 and
           rightState=0 equates to the third row in the ruleset (the first row is 000).
        */
        int row = (leftState << 2) | (currentState << 1) | rightState;

        this.situations[row][LEFT_STATE_COLUMN]    = leftState;
        this.situations[row][CURRENT_STATE_COLUMN] = currentState;
        this.situations[row][RIGHT_STATE_COLUMN]   = rightState;
        this.situations[row][ACTION_COLUMN]        = action;

        return row;
    }


    public int  getAction(int leftState,
                          int currentState,
                          int rightState) throws IllegalArgumentException
    {
        /*
         Get the action associated with the specified left-hand neighbor state, Agent state
         and right-hand neighbor state.
         */
        if (currentState < 0 || currentState > 1)
            throw new IllegalArgumentException("a Rule's currentState must be either 0 or 1: " + currentState);
        if (leftState < 0 || leftState > 1)
            throw new IllegalArgumentException("a Rule's leftState must be either 0 or 1: " + leftState);
        if (rightState < 0 || rightState > 1)
            throw new IllegalArgumentException("a Rule's rightState must be either 0 or 1: " + rightState);

        /*
           Figure out which row's action is requested.
        */
        int row = (leftState << 2) | (currentState << 1) | rightState;

        return this.situations[row][ACTION_COLUMN];
    }

}
