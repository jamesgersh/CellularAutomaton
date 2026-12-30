import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class GridTest
{
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;

    @BeforeEach
    public void redirectStdOut()
    {
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    public void restoreStdOut()
    {
        System.setOut(originalOut);
        outContent.reset();
    }

    // --- Constructor ---

    @Test
    public void testConstructor_validSize()
    {
        assertDoesNotThrow(() -> new Grid(10));
    }

    @Test
    public void testConstructor_sizeOfOne()
    {
        assertDoesNotThrow(() -> new Grid(1));
    }

    @Test
    public void testConstructor_maxSize()
    {
        assertDoesNotThrow(() -> new Grid(128));
    }

    @Test
    public void testConstructor_sizeZeroThrows()
    {
        assertThrows(IllegalArgumentException.class, () -> new Grid(0));
    }

    @Test
    public void testConstructor_negativeSizeThrows()
    {
        assertThrows(IllegalArgumentException.class, () -> new Grid(-1));
    }

    @Test
    public void testConstructor_exceedsMaxSizeThrows()
    {
        assertThrows(IllegalArgumentException.class, () -> new Grid(129));
    }

    // --- Copy constructor ---

    @Test
    public void testCopyConstructor_nullThrows()
    {
        assertThrows(IllegalArgumentException.class, () -> new Grid(null));
    }

    @Test
    public void testCopyConstructor_copiesMaxSize()
    {
        Grid original = new Grid(6);
        Grid copy = new Grid(original);
        assertEquals(original.getMaxSize(), copy.getMaxSize());
    }

    @Test
    public void testCopyConstructor_emptyGridCopiesEmpty()
    {
        Grid original = new Grid(5);
        Grid copy = new Grid(original);
        assertEquals(0, copy.getSize());
    }

    @Test
    public void testCopyConstructor_copiesAgentCount()
    {
        Grid original = new Grid(5);
        original.addAgent(new Agent());
        original.addAgent(new Agent());
        original.addAgent(new Agent());

        Grid copy = new Grid(original);
        assertEquals(original.getSize(), copy.getSize());
    }

    @Test
    public void testCopyConstructor_copiesAgentStates()
    {
        Grid original = new Grid(3);
        Agent agent0 = new Agent();
        Agent agent1 = new Agent();
        Agent agent2 = new Agent();
        agent0.setCurrentState(0);
        agent1.setCurrentState(1);
        agent2.setCurrentState(0);
        original.addAgent(agent0);
        original.addAgent(agent1);
        original.addAgent(agent2);

        Grid copy = new Grid(original);
        assertEquals(0, copy.getAgent(0).getCurrentState());
        assertEquals(1, copy.getAgent(1).getCurrentState());
        assertEquals(0, copy.getAgent(2).getCurrentState());
    }

    @Test
    public void testCopyConstructor_preservesUnsetAgentState()
    {
        Grid original = new Grid(1);
        original.addAgent(new Agent());

        Grid copy = new Grid(original);
        assertEquals(-1, copy.getAgent(0).getCurrentState());
    }

    @Test
    public void testCopyConstructor_agentsAreDistinctInstances()
    {
        Grid original = new Grid(3);
        Agent agent0 = new Agent();
        Agent agent1 = new Agent();
        original.addAgent(agent0);
        original.addAgent(agent1);

        Grid copy = new Grid(original);
        assertNotSame(agent0, copy.getAgent(0));
        assertNotSame(agent1, copy.getAgent(1));
    }

    @Test
    public void testCopyConstructor_isIndependentOfOriginal()
    {
        Grid original = new Grid(3);
        Agent agent = new Agent();
        agent.setCurrentState(0);
        original.addAgent(agent);

        Grid copy = new Grid(original);

        // mutating the original's Agent must not affect the copy
        agent.setCurrentState(1);
        assertEquals(0, copy.getAgent(0).getCurrentState());

        // adding to the original must not affect the copy's size
        original.addAgent(new Agent());
        assertEquals(1, copy.getSize());
    }

    @Test
    public void testCopyConstructor_preservesNeighborLinks()
    {
        Grid original = new Grid(3);
        Agent agent0 = new Agent();
        Agent agent1 = new Agent();
        Agent agent2 = new Agent();
        original.addAgent(agent0);
        original.addAgent(agent1);
        original.addAgent(agent2);

        Grid copy = new Grid(original);

        // grid is full (3 of 3), so neighbors wrap around circularly
        assertTrue(copy.getAgent(0).hasLeftNeighbor());
        assertSame(copy.getAgent(2), copy.getAgent(0).getLeftNeighbor());
        assertSame(copy.getAgent(1), copy.getAgent(0).getRightNeighbor());

        assertSame(copy.getAgent(0), copy.getAgent(1).getLeftNeighbor());
        assertSame(copy.getAgent(2), copy.getAgent(1).getRightNeighbor());

        assertSame(copy.getAgent(1), copy.getAgent(2).getLeftNeighbor());
        assertTrue(copy.getAgent(2).hasRightNeighbor());
        assertSame(copy.getAgent(0), copy.getAgent(2).getRightNeighbor());

        // the copy's neighbors must not be the original's Agent instances
        assertNotSame(agent1, copy.getAgent(0).getRightNeighbor());
        assertNotSame(agent2, copy.getAgent(0).getLeftNeighbor());
        assertNotSame(agent0, copy.getAgent(2).getRightNeighbor());
    }

    // --- addAgent ---

    @Test
    public void testAddAgent_returnsCountAfterAdd()
    {
        Grid grid = new Grid(5);
        int result = grid.addAgent(new Agent());
        assertEquals(1, result);
    }

    @Test
    public void testAddAgent_returnValueIncrementsWithEachAdd()
    {
        Grid grid = new Grid(5);
        assertEquals(1, grid.addAgent(new Agent()));
        assertEquals(2, grid.addAgent(new Agent()));
        assertEquals(3, grid.addAgent(new Agent()));
    }

    @Test
    public void testAddAgent_agentIsStored()
    {
        Grid grid   = new Grid(5);
        Agent agent = new Agent();
        grid.addAgent(agent);
        assertSame(agent, grid.getAgents().get(0));
    }

    @Test
    public void testAddAgent_multipleAgentsStored()
    {
        Grid grid = new Grid(3);
        grid.addAgent(new Agent());
        grid.addAgent(new Agent());
        int result = grid.addAgent(new Agent());
        assertEquals(3, grid.getAgents().size());
        assertEquals(grid.getAgents().size(), result);

        ArrayList<Agent> agents = grid.getAgents();
        assertEquals(agents.get(0).getLeftNeighbor().getID(), agents.get(2).getID());
        assertEquals(agents.get(0).getRightNeighbor().getID(), agents.get(1).getID());
        assertEquals(agents.get(1).getLeftNeighbor().getID(), agents.get(0).getID());
        assertEquals(agents.get(1).getRightNeighbor().getID(), agents.get(2).getID());
        assertEquals(agents.get(2).getLeftNeighbor().getID(), agents.get(1).getID());
        assertEquals(agents.get(2).getRightNeighbor().getID(), agents.get(0).getID());
    }

    @Test
    public void testAddAgent_throwsWhenFull()
    {
        Grid grid = new Grid(2);
        grid.addAgent(new Agent());
        grid.addAgent(new Agent());
        assertThrows(IllegalArgumentException.class, () -> grid.addAgent(new Agent()));
    }

    @Test
    public void testAddAgent_setsNameOnUnnamedAgent()
    {
        Grid grid = new Grid(4);
        Agent agent = new Agent();          // default name is "unknown"
        grid.addAgent(agent);
        assertEquals("1", agent.getName());
    }

    @Test
    public void testAddAgent_nameReflectsPositionInGrid()
    {
        Grid grid = new Grid(4);
        Agent a1 = new Agent();
        Agent a2 = new Agent();
        Agent a3 = new Agent();
        grid.addAgent(a1);
        grid.addAgent(a2);
        grid.addAgent(a3);
        assertEquals("1", a1.getName());
        assertEquals("2", a2.getName());
        assertEquals("3", a3.getName());
    }

    @Test
    public void testAddAgent_doesNotOverrideCustomName()
    {
        Grid grid  = new Grid(4);
        Agent agent = new Agent();
        agent.setName("Alice");
        grid.addAgent(agent);
        assertEquals("Alice", agent.getName());
    }

    // --- getSize ---

    @Test
    public void testGetSize_initiallyZero()
    {
        Grid grid = new Grid(10);
        assertEquals(0, grid.getSize());
    }

    @Test
    public void testGetSize_incrementsWithEachAdd()
    {
        Grid grid = new Grid(5);
        grid.addAgent(new Agent());
        assertEquals(1, grid.getSize());
        grid.addAgent(new Agent());
        assertEquals(2, grid.getSize());
    }

    // --- getMaxSize ---

    @Test
    public void testGetMaxSize_returnsValueFromConstructor()
    {
        Grid grid = new Grid(10);
        assertEquals(10, grid.getMaxSize());
    }

    @Test
    public void testGetMaxSize_reflectsMaxAllowed()
    {
        Grid grid = new Grid(128);
        assertEquals(128, grid.getMaxSize());
    }

    // --- getAgents ---

    @Test
    public void testGetAgents_initiallyEmpty()
    {
        Grid grid = new Grid(7);
        assertEquals(0, grid.getAgents().size());
    }

    @Test
    public void testGetAgents_returnsAddedAgents()
    {
        Grid grid   = new Grid(5);
        Agent agent = new Agent();
        grid.addAgent(agent);
        assertTrue(grid.getAgents().contains(agent));
    }

    @Test
    public void testGetAgents_returnsArrayList()
    {
        Grid grid = new Grid(5);
        assertInstanceOf(ArrayList.class, grid.getAgents());
    }

    // --- getAgent ---

    @Test
    public void testGetAgent_returnsCorrectAgent()
    {
        Grid  grid  = new Grid(5);
        Agent agent = new Agent();
        grid.addAgent(agent);
        assertSame(agent, grid.getAgent(0));
    }

    @Test
    public void testGetAgent_returnsCorrectAgentAtIndex()
    {
        Grid  grid   = new Grid(5);
        Agent agent0 = new Agent();
        Agent agent1 = new Agent();
        Agent agent2 = new Agent();
        grid.addAgent(agent0);
        grid.addAgent(agent1);
        grid.addAgent(agent2);
        assertSame(agent1, grid.getAgent(1));
        assertSame(agent2, grid.getAgent(2));
    }

    @Test
    public void testGetAgent_negativeIndexThrows()
    {
        Grid grid = new Grid(5);
        grid.addAgent(new Agent());
        assertThrows(IllegalArgumentException.class, () -> grid.getAgent(-1));
    }

    @Test
    public void testGetAgent_indexAtMaxSizeThrows()
    {
        Grid grid = new Grid(5);
        grid.addAgent(new Agent());
        assertThrows(IllegalArgumentException.class, () -> grid.getAgent(5));
    }

    @Test
    public void testGetAgent_indexExceedsMaxSizeThrows()
    {
        Grid grid = new Grid(5);
        grid.addAgent(new Agent());
        assertThrows(IllegalArgumentException.class, () -> grid.getAgent(10));
    }

    // --- print ---

    @Test
    public void testPrintAgentStates_emptyGrid()
    {
        Grid grid = new Grid(5);
        grid.print();
        assertEquals(System.lineSeparator(), outContent.toString());
    }

    @Test
    public void testPrintAgentStates_singleAgent()
    {
        Grid  grid  = new Grid(5);
        Agent agent = new Agent();
        agent.setCurrentState(1);
        grid.addAgent(agent);
        grid.print();
        assertEquals("1 " + System.lineSeparator(), outContent.toString());
    }

    @Test
    public void testPrintAgentStates_multipleAgents()
    {
        Grid  grid   = new Grid(5);
        Agent agent0 = new Agent();
        Agent agent1 = new Agent();
        Agent agent2 = new Agent();
        agent0.setCurrentState(0);
        agent1.setCurrentState(1);
        agent2.setCurrentState(0);
        grid.addAgent(agent0);
        grid.addAgent(agent1);
        grid.addAgent(agent2);
        grid.print();
        assertEquals("0 1 0 " + System.lineSeparator(), outContent.toString());
    }

    @Test
    public void testPrintAgentStates_allZeros()
    {
        Grid grid = new Grid(4);
        for (int i = 0; i < 4; i++)
        {
            Agent agent = new Agent();
            agent.setCurrentState(0);
            grid.addAgent(agent);
        }
        grid.print();
        assertEquals("0 0 0 0 " + System.lineSeparator(), outContent.toString());
    }

    @Test
    public void testPrintAgentStates_allOnes()
    {
        Grid grid = new Grid(4);
        for (int i = 0; i < 4; i++)
        {
            Agent agent = new Agent();
            agent.setCurrentState(1);
            grid.addAgent(agent);
        }
        grid.print();
        assertEquals("1 1 1 1 " + System.lineSeparator(), outContent.toString());
    }

    @Test
    public void testPrintAgentStates()
    {
        Random random = new Random();
        ArrayList<String> states = new ArrayList<>();
        Grid grid = new Grid(8);

        for (int i=0, j=grid.getMaxSize(); i < j; i++)
        {
            Agent agent = new Agent();
            int state = random.nextInt(2);
            agent.setCurrentState(state);
            states.add(Integer.toString(state));
            grid.addAgent(agent);
        }
        grid.print();

        StringBuilder stateStrings = new StringBuilder();
        for (String  state : states)
        {
            stateStrings.append(state).append(" ");
        }

        assertEquals(stateStrings + System.lineSeparator(), outContent.toString());
        originalOut.print(outContent.toString());
    }

    @Test
    public void test_neighborhood()
    {
        Grid  grid   = new Grid(3);
        Agent agent0 = new Agent();
        Agent agent1 = new Agent();
        Agent agent2 = new Agent();

        int s = grid.addAgent(agent0);
        assertEquals(1, s);
        s = grid.addAgent(agent1);
        assertEquals(2, s);
        s = grid.addAgent(agent2);
        assertEquals(3, s);

        // grid is full (3 of 3), so neighbors wrap around circularly
        assertTrue(agent0.hasLeftNeighbor());
        assertEquals(agent0.getLeftNeighbor(), agent2);
        assertEquals(agent0.getLeftNeighbor(), grid.getAgent(2));
        assertTrue(agent0.hasRightNeighbor());
        assertEquals(agent0.getRightNeighbor(), agent1);
        assertEquals(agent0.getRightNeighbor(), grid.getAgent(1));

        assertTrue(agent1.hasRightNeighbor());
        assertTrue(agent1.hasLeftNeighbor());
        assertEquals(agent1.getRightNeighbor(), agent2);
        assertEquals(agent1.getRightNeighbor(), grid.getAgent(2));
        assertEquals(agent1.getLeftNeighbor(), agent0);
        assertEquals(agent1.getLeftNeighbor(), grid.getAgent(0));

        assertTrue(agent2.hasRightNeighbor());
        assertEquals(agent2.getRightNeighbor(), agent0);
        assertEquals(agent2.getRightNeighbor(), grid.getAgent(0));
        assertTrue(agent2.hasLeftNeighbor());
        assertEquals(agent2.getLeftNeighbor(), agent1);
        assertEquals(agent2.getLeftNeighbor(), grid.getAgent(1));
    }
}
