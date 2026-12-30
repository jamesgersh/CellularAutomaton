import java.util.UUID;

public class Agent
{
    /*
     This class implements an Agent in an Agent Based Simulation. Software simulation agents are autonomous,
     software-based entities designed to act within a virtual environment, simulating real-world behaviors of
     individuals, organizations, or systems. They are a core component of agent-based modeling (ABM), used to
     study complex systems where individual entities interact, learn, and adapt, allowing researchers to observe
     how micro-level actions generate macro-level patterns.
    */

    private String name;            // name of this Agent
    private UUID ID;                // unique identifier of this Agent
    private int currentState;       // the current state value of this Agent
    private Agent leftNeighbor;     // the Agent to our immediate left
    private Agent rightNeighbor;    // the Agent to our immediate right


    public  Agent()
    {
        /*
         Default constructor.
        */
        ID = UUID.randomUUID();
        this.currentState  = -1;
        this.leftNeighbor  = null;
        this.rightNeighbor = null;
        this.name = "unknown";
    }


    public Agent(Agent other)
    {
        /*
         Copy constructor
         */
        ID = UUID.randomUUID();
        this.name          = other.getName();
        this.currentState  = other.getCurrentState();
        this.leftNeighbor  = other.getLeftNeighbor();
        this.rightNeighbor = other.getRightNeighbor();
    }


    public Agent(int state)
    {
        /*
         Create an Agent with the given stage.
         */
        ID = UUID.randomUUID();
        this.currentState  = state;
    }


    public Agent(String name,
                 int state,
                 Agent leftNeighbor,
                 Agent rightNeighbor) throws IllegalArgumentException
    {
        /*
         Constructor which sets private attributes.
        */
        if (state < 0 || state > 1)
            throw new IllegalArgumentException("a Agent's current-state must be either 0 or 1: " + state);

        this.currentState = state;
        this.leftNeighbor = leftNeighbor;
        this.rightNeighbor = rightNeighbor;
    }


    public void  setCurrentState(int state) throws IllegalArgumentException
    {
        /*
         Set this Agent's current state.
        */
        if (state < 0 || state > 1)
            throw new IllegalArgumentException("a Agent's current-state must be either 0 or 1: " + state);

        this.currentState = state;
    }


    public void  setLeftNeighbor(Agent neighbor) throws IllegalArgumentException
    {
        /*
         Set our left-hand neighbor.
         */
        this.leftNeighbor = neighbor;
    }


    public void  setRightNeighbor(Agent neighbor) throws IllegalArgumentException
    {
        /*
         Set our right-hand neighbor.
         */
        this.rightNeighbor = neighbor;
    }


    public void setName(String name)
    {
        this.name = name;
    }


    // public accessor methods

    public String getName() { return this.name; }

    public int  getCurrentState()
    {
        return this.currentState;
    }

    public Agent  getLeftNeighbor()
    {
        return this.leftNeighbor;
    }

    public Agent  getRightNeighbor()
    {
        return this.rightNeighbor;
    }

    public UUID  getID()
    {
        return this.ID;
    }

    public boolean  hasLeftNeighbor()
    {
        return this.leftNeighbor != null;
    }

    public boolean  hasRightNeighbor()
    {
        return this.rightNeighbor != null;
    }

}
