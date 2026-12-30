import org.junit.jupiter.api.Test;
import org.json.simple.parser.ParseException;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class SimulationTest
{
    // --- Constructor ---

    @Test
    public void testConstructor_validGridSize()
    {
        Rule rule22 = new Rule(22);
        assertDoesNotThrow(() -> new Simulation("test", rule22, 8, false));
    }

    @Test
    public void testConstructor_gridSizeOfOne()
    {
        Rule rule22 = new Rule(22);
        assertDoesNotThrow(() -> new Simulation("test", rule22, 1, false));
    }

    @Test
    public void testConstructor_zeroGridSizeThrows()
    {
        Rule rule22 = new Rule(22);
        assertThrows(IllegalArgumentException.class, () -> new Simulation("test", rule22, 0, false));
    }

    @Test
    public void testConstructor_negativeGridSizeThrows()
    {
        Rule rule22 = new Rule(22);
        assertThrows(IllegalArgumentException.class, () -> new Simulation("test", rule22, -1, false));
    }

    @Test
    public void testConstructor_initialStateIsCreated()
    {
        Rule rule22 = new Rule(22);
        Simulation sim = new Simulation("test", rule22, 4, false);
        assertEquals(Simulation.State.CREATED, sim.getCurrentState());
    }

    // --- addAgent ---

    @Test
    public void testAddAgent_gridSizeIsOneAfterFirstAdd()
    {
        Rule rule22 = new Rule(22);
        Simulation sim = new Simulation("test", rule22, 4, false);
        sim.addAgent(new Agent());
        assertEquals(1, sim.getGridList().getGrid(0).getSize());
    }

    @Test
    public void testAddAgent_gridSizeIncrementsWithEachAdd()
    {
        Simulation sim = new Simulation("test", new Rule(22), 4, false);
        sim.addAgent(new Agent());
        assertEquals(1, sim.getGridList().getGrid(0).getSize());
        sim.addAgent(new Agent());
        assertEquals(2, sim.getGridList().getGrid(0).getSize());
        sim.addAgent(new Agent());
        assertEquals(3, sim.getGridList().getGrid(0).getSize());
    }

    @Test
    public void testAddAgent_stateRemainsInitializingUntilFull()
    {
        Simulation sim = new Simulation("test", new Rule(22), 4, false);
        sim.addAgent(new Agent());
        sim.addAgent(new Agent());
        sim.addAgent(new Agent());
        assertEquals(Simulation.State.INITIALIZING, sim.getCurrentState());
    }

    @Test
    public void testAddAgent_stateChangesToReadyWhenFull()
    {
        Simulation sim = new Simulation("test", new Rule(22), 4, false);
        sim.addAgent(new Agent());
        sim.addAgent(new Agent());
        sim.addAgent(new Agent());
        sim.addAgent(new Agent());
        assertEquals(Simulation.State.READY, sim.getCurrentState());
    }

    @Test
    public void testAddAgent_throwsWhenNotInInitializingState()
    {
        Simulation sim = new Simulation("test", new Rule(22), 2, false);
        sim.addAgent(new Agent());
        sim.addAgent(new Agent());  // fills grid, transitions to READY
        assertThrows(IllegalArgumentException.class, () -> sim.addAgent(new Agent()));
    }

    // --- addRandomAgents ---

    @Test
    public void testAddRandomAgents_doesNotThrowInCreatedState()
    {
        Simulation sim = new Simulation("test", new Rule(22), 4, false);
        assertDoesNotThrow(() -> sim.addRandomAgents());
    }

    @Test
    public void testAddRandomAgents_stateIsReadyAfterCall()
    {
        Simulation sim = new Simulation("test", new Rule(22), 4, false);
        sim.addRandomAgents();
        assertEquals(Simulation.State.READY, sim.getCurrentState());
    }

    @Test
    public void testAddRandomAgents_fillsGridToCapacity()
    {
        Simulation sim = new Simulation("test", new Rule(22), 4, false);
        sim.addRandomAgents();
        assertEquals(4, sim.getGridList().getGrid(0).getSize());
    }

    @Test
    public void testAddRandomAgents_agentsHaveValidStates()
    {
        Simulation sim = new Simulation("test", new Rule(22), 8, false);
        sim.addRandomAgents();
        for (Agent agent : sim.getGridList().getGrid(0).getAgents())
        {
            int state = agent.getCurrentState();
            assertTrue(state == 0 || state == 1, "Agent state must be 0 or 1, was: " + state);
        }
    }

    @Test
    public void testAddRandomAgents_throwsWhenAlreadyReady()
    {
        Simulation sim = new Simulation("test", new Rule(22), 4, false);
        sim.addRandomAgents();
        assertThrows(IllegalArgumentException.class, () -> sim.addRandomAgents());
    }

    @Test
    public void testAddRandomAgents_throwsWhenInitializing()
    {
        Simulation sim = new Simulation("test", new Rule(22), 4, false);
        sim.addAgent(new Agent(0));  // transitions CREATED -> INITIALIZING
        assertThrows(IllegalArgumentException.class, () -> sim.addRandomAgents());
    }

    // --- addAgents ---

    @Test
    public void testAddAgents_doesNotThrowWithValidGrid()
    {
        Simulation sim = new Simulation("test", new Rule(22), 4, false);
        assertDoesNotThrow(() -> sim.addAgents(makeFullGrid(4)));
    }

    @Test
    public void testAddAgents_stateIsReadyAfterCall()
    {
        Simulation sim = new Simulation("test", new Rule(22), 4, false);
        sim.addAgents(makeFullGrid(4));
        assertEquals(Simulation.State.READY, sim.getCurrentState());
    }

    @Test
    public void testAddAgents_throwsForGridWithWrongSize()
    {
        Simulation sim = new Simulation("test", new Rule(22), 4, false);
        assertThrows(IllegalArgumentException.class, () -> sim.addAgents(makeFullGrid(3)));
    }

    @Test
    public void testAddAgents_throwsWhenAlreadyReady()
    {
        Simulation sim = new Simulation("test", new Rule(22), 4, false);
        sim.addRandomAgents();
        assertThrows(IllegalArgumentException.class, () -> sim.addAgents(makeFullGrid(4)));
    }

    @Test
    public void testAddAgents_throwsWhenInitializing()
    {
        Simulation sim = new Simulation("test", new Rule(22), 4, false);
        sim.addAgent(new Agent(0));  // transitions CREATED -> INITIALIZING
        assertThrows(IllegalArgumentException.class, () -> sim.addAgents(makeFullGrid(4)));
    }

    // --- execute ---

    @Test
    public void testExecute_throwsIllegalStateExceptionWhenNotReady()
    {
        Rule rule = new Rule(110);
        Simulation sim = new Simulation("test", rule, 4, false);
        // simulation is still INITIALIZING - no agents added yet
        assertThrows(IllegalStateException.class, () -> sim.execute(2));
    }

    @Test
    public void testExecute_throwsIllegalArgumentExceptionForOneStep()
    {
        Simulation sim = makeReadySimulation(4);
        assertThrows(IllegalArgumentException.class, () -> sim.execute(1));
    }

    @Test
    public void testExecute_throwsIllegalArgumentExceptionForZeroSteps()
    {
        Simulation sim = makeReadySimulation(4);
        assertThrows(IllegalArgumentException.class, () -> sim.execute(0));
    }

    @Test
    public void testExecute_throwsIllegalArgumentExceptionForNegativeSteps()
    {
        Simulation sim = makeReadySimulation(4);
        assertThrows(IllegalArgumentException.class, () -> sim.execute(-1));
    }

    @Test
    public void testExecute_doesNotThrowWithValidArguments()
    {
        Simulation sim = makeReadySimulation(4);
        assertDoesNotThrow(() -> sim.execute(2));
    }

    @Test
    public void testExecute_returnsNumberOfStepsExecuted()
    {
        Simulation sim = makeReadySimulation(4);
        assertEquals(3, sim.execute(3));
    }

    @Test
    public void testExecute_stateRemainsReadyAfterExecution()
    {
        Simulation sim = makeReadySimulation(4);
        sim.execute(2);
        assertEquals(Simulation.State.READY, sim.getCurrentState());
    }

    // --- State enum ---

    @Test
    public void testStateEnum_valuesExist()
    {
        assertNotNull(Simulation.State.INITIALIZING);
        assertNotNull(Simulation.State.READY);
        assertNotNull(Simulation.State.RUNNING);
        assertNotNull(Simulation.State.COMPLETE);
    }

    // --- helpers ---

    private Grid makeFullGrid(int size)
    {
        Grid grid = new Grid(size);
        for (int i = 0; i < size; i++)
        {
            grid.addAgent(new Agent(0));
        }
        return grid;
    }

    private Simulation makeReadySimulation(int size)
    {
        Rule rule = new Rule(110);
        Simulation sim = new Simulation("test", rule, size, false);
        for (int i = 0; i < size; i++)
        {
            sim.addAgent(new Agent(0));
        }
        return sim;
    }
}
