import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.lang.IllegalStateException;
import java.util.Random;


public class Simulation
{
    /*
     This class implements a 1D simulation of nearest-neighbor cellular automations. It
     contains a GridList, which is a time-sequence of 1D Grids, each containing Agents.
     This object also contains a Rule, which describes how the Simulation's Agents change
     over time.
     */

    public enum State
    {
        CREATED,            // object created, not yet initialized
        INITIALIZING,       // adding Agents, adding Rules
        READY,              // initial Grid full of Agents, RuleTable set
        RUNNING,            // Simulation started
        COMPLETE            // Simulation complete
    }

    private String name;            // name of the simulation

    private GridList gridList;      // list of 1-dimensional grids

    private Rule rule;              // rule that directs Agent state transitions

    private int gridSize;           // length of each grid in our grid list

    private State  currentState;    // the current state of this simulation

    private boolean   monitor;      // if True we display a Session Monitor window


    /*
     Constructor.
     @oaram name: name of the Simulation
     @param rule: 1D Automaton rule to use for this Simulation
     @param numberOfAgents: the number of agents participating in this Simulation
     @param monitor: True to display the simulation as it executes
     */
    public  Simulation(String name,
                       Rule rule,
                       int numberOfAgents,
                       boolean monitor) throws IllegalArgumentException
    {
        // validate argument
        if (numberOfAgents <= 0)
        {
            throw new IllegalArgumentException(String.format("Invalid gridSize %d", numberOfAgents));
        }

        this.name = name;
        this.gridSize = numberOfAgents;
        this.rule = rule;
        this.monitor = monitor;

        this.gridList = new GridList();
        this.currentState = State.CREATED;
        System.out.println("Simulation " + this.name + " CREATED.");
    }


    /*
     Add an Agent to the initial Grid in our GridList. Once this initial Grid is full of Agents
     we can no longer add more.
     @param agent   the Agent to add to our initial Grid
     @return        the number of Agents currently in our initial Grid
     @throws IllegalArgumentException if the Grid is already full
     */
    public void  addAgent(Agent agent) throws IllegalArgumentException
    {
        // verify the initial Grid is not yet full of Agents
        if (this.currentState == State.CREATED)
        {
            this.currentState = State.INITIALIZING;
            this.gridList.addGrid(new Grid(this.gridSize));
            System.out.println("Simulation " + this.name + "INITIALIZING. Adding first Agent.");
        }
        if (this.currentState == State.INITIALIZING)
        {
            this.gridList.getGrid(0).addAgent(agent);
            if (this.gridList.getGrid(0).getSize() == this.gridSize)
            {
                this.currentState = State.READY;
                System.out.println(this.gridSize + " Agents added to Simulation. Simulation READY.");
            }
        }
        else
        {
            throw new IllegalArgumentException(String.format("Invalid state %s", this.currentState.toString()));
        }
    }


    /*
     This method initializes our Simulation with a full Grid of Agents
     */
    public void  addAgents(Grid grid) throws IllegalArgumentException
    {
        if (this.currentState == State.CREATED)
        {
            this.currentState = State.INITIALIZING;
            System.out.println("Simulation " + this.name + "INITIALIZING with Grid full of Agents.");

            // verify the Grid is valid
            if (grid.getSize() != this.gridSize)
            {
                throw new IllegalArgumentException("Invalid gridSize " + gridSize + " attempting to initialize Simulation");
            }

            this.gridList.addGrid(grid);
        }
        else
        {
            throw  new IllegalArgumentException(String.format("Invalid state %s", this.currentState.toString()));
        }

        this.currentState = State.READY;
        System.out.println(this.gridSize + " Agents added to Simulation. Simulation READY.");
    }

    /*
     This method fills our initial Grid with a set of randomly initialized Agents.
     */
    public void  addRandomAgents()
    {
        // verify the simulation is in the correct state
        if (this.currentState == State.CREATED)
        {
            this.currentState = State.INITIALIZING;
            this.gridList.addGrid(new Grid(this.gridSize));
            System.out.println("Simulation " + this.name + "INITIALIZING with random Agents.");
            Random random = new Random();

            // fill the initial Grid with Agents, each with a random state
            for (int i = 0; i < this.gridSize; i++)
            {
                Agent agent = new Agent();
                int state = random.nextInt(2);
                agent.setCurrentState(state);
                agent.setName("Agent" + i);
                this.gridList.getGrid(0).addAgent(agent);
            }
        }
        else
        {
            throw  new IllegalArgumentException(String.format("Invalid state %s", this.currentState.toString()));
        }

        this.currentState = State.READY;
        System.out.println(this.gridSize + " Agents added to Simulation. Simulation READY.");
    }


    public int  execute(int numberOfSteps) throws IllegalArgumentException, IllegalStateException
    {
        // validate arguments
        if (this.currentState != State.READY)
        {
            throw new IllegalStateException(String.format("Cannot execute in %s state", this.currentState));
        }
        if (numberOfSteps <= 1)
        {
            throw new IllegalArgumentException(String.format("Invalid number of steps %d", numberOfSteps));
        }

        if (this.monitor)
        {
            this.gridList.monitor(this.name);
        }

        // execute the simulation for the specified number of steps
        for (int i = 0; i < numberOfSteps; i++)
        {
            this.gridList.execute(this.rule);
        }

        return numberOfSteps;
    }

    /*
     Set the Rule for this Simulation.
     @param rule: the 1D Automaton Rule to use for this Simulation
     */
    public void  setRule(Rule rule)
    {
        this.rule = rule;
    }


    // public accessor methods


    public State  getCurrentState()
    {
        return this.currentState;
    }

    public Rule getRule()
    {
        return this.rule;
    }

    public GridList  getGridList()
    {
        return this.gridList;
    }
}
