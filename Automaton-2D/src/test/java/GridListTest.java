import org.json.simple.parser.ParseException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.awt.HeadlessException;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class GridListTest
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
    public void testConstructor_gridListIsEmpty()
    {
        GridList gridList = new GridList();
        assertEquals(0, gridList.getGrids().size());
    }

    @Test
    public void testConstructor_getGridsReturnsArrayList()
    {
        GridList gridList = new GridList();
        assertInstanceOf(ArrayList.class, gridList.getGrids());
    }

    // --- addGrid ---

    @Test
    public void testAddGrid_returnsOneAfterFirstAdd()
    {
        GridList gridList = new GridList();
        assertEquals(1, gridList.addGrid(new Grid(4)));
    }

    @Test
    public void testAddGrid_returnValueIncrementsWithEachAdd()
    {
        GridList gridList = new GridList();
        assertEquals(1, gridList.addGrid(new Grid(4)));
        assertEquals(2, gridList.addGrid(new Grid(4)));
        assertEquals(3, gridList.addGrid(new Grid(4)));
    }

    @Test
    public void testAddGrid_gridIsStored()
    {
        GridList gridList = new GridList();
        Grid grid = new Grid(4);
        gridList.addGrid(grid);
        assertSame(grid, gridList.getGrids().get(0));
    }

    @Test
    public void testAddGrid_multipleGridsStored()
    {
        GridList gridList = new GridList();
        gridList.addGrid(new Grid(4));
        gridList.addGrid(new Grid(4));
        gridList.addGrid(new Grid(4));
        assertEquals(3, gridList.getGrids().size());
    }

    // --- getGrid ---

    @Test
    public void testGetGrid_returnsCorrectGrid()
    {
        GridList gridList = new GridList();
        Grid grid = new Grid(4);
        gridList.addGrid(grid);
        assertSame(grid, gridList.getGrid(0));
    }

    @Test
    public void testGetGrid_returnsCorrectGridAtIndex()
    {
        GridList gridList = new GridList();
        Grid grid0 = new Grid(4);
        Grid grid1 = new Grid(4);
        Grid grid2 = new Grid(4);
        gridList.addGrid(grid0);
        gridList.addGrid(grid1);
        gridList.addGrid(grid2);
        assertSame(grid1, gridList.getGrid(1));
        assertSame(grid2, gridList.getGrid(2));
    }

    @Test
    public void testGetGrid_negativeIndexThrows()
    {
        GridList gridList = new GridList();
        gridList.addGrid(new Grid(4));
        assertThrows(IllegalArgumentException.class, () -> gridList.getGrid(-1));
    }

    @Test
    public void testGetGrid_indexEqualsSize_throws()
    {
        GridList gridList = new GridList();
        gridList.addGrid(new Grid(4));
        assertThrows(IllegalArgumentException.class, () -> gridList.getGrid(1));
    }

    @Test
    public void testGetGrid_emptyListThrows()
    {
        GridList gridList = new GridList();
        assertThrows(IllegalArgumentException.class, () -> gridList.getGrid(0));
    }

    // --- getGrids ---

    @Test
    public void testGetGrids_initiallyEmpty()
    {
        GridList gridList = new GridList();
        assertTrue(gridList.getGrids().isEmpty());
    }

    @Test
    public void testGetGrids_containsAddedGrid()
    {
        GridList gridList = new GridList();
        Grid grid = new Grid(4);
        gridList.addGrid(grid);
        assertTrue(gridList.getGrids().contains(grid));
    }

    // --- print ---

    @Test
    public void testPrint_emptyListProducesNoOutput()
    {
        GridList gridList = new GridList();
        gridList.print();
        assertEquals("", outContent.toString().trim());
    }

    @Test
    public void testPrint_outputContainsAgentStates()
    {
        GridList gridList = new GridList();
        Grid grid = new Grid(3);
        Agent agent0 = new Agent();
        Agent agent1 = new Agent();
        Agent agent2 = new Agent();
        agent0.setCurrentState(1);
        agent1.setCurrentState(0);
        agent2.setCurrentState(1);
        grid.addAgent(agent0);
        grid.addAgent(agent1);
        grid.addAgent(agent2);
        gridList.addGrid(grid);
        gridList.print();
        assertTrue(outContent.toString().contains("1 0 1"));
    }

    @Test
    public void testPrint_multipleGridsAllPrinted()
    {
        GridList gridList = new GridList();

        Grid grid0 = new Grid(2);
        Agent a0 = new Agent();
        Agent a1 = new Agent();
        a0.setCurrentState(0);
        a1.setCurrentState(1);
        grid0.addAgent(a0);
        grid0.addAgent(a1);

        Grid grid1 = new Grid(2);
        Agent a2 = new Agent();
        Agent a3 = new Agent();
        a2.setCurrentState(1);
        a3.setCurrentState(0);
        grid1.addAgent(a2);
        grid1.addAgent(a3);

        gridList.addGrid(grid0);
        gridList.addGrid(grid1);
        gridList.print();

        String output = outContent.toString();
        assertTrue(output.contains("0 1"));
        assertTrue(output.contains("1 0"));
    }

    @Test
    public void testPrintGridList()
    {
        GridList gridList = new GridList();
        Random random = new Random();
        ArrayList<StringBuilder> agentStates = new ArrayList<>();

        // Create 8 Grids

        for (int i=0; i < 8; i++)
        {
            Grid grid = new Grid(8);
            ArrayList<String> states = new ArrayList<>();

            // for this Grid create 8 Agents with random states
            for (int j = 0; j < 8; j++)
            {
                Agent agent = new Agent();
                int state = random.nextInt(2);
                agent.setCurrentState(state);
                states.add(Integer.toString(state));
                grid.addAgent(agent);
            }

            // concatenate the ground-truth states for each Agent in this Grid
            StringBuilder stateStrings = new StringBuilder();
            for (String  state : states)
            {
                stateStrings.append(state).append(" ");
            }
            agentStates.add(stateStrings);

            gridList.addGrid(grid);
        }

        gridList.print();

        // verify each printed Grid in the GridList
        String[] outputStates = outContent.toString().split(System.lineSeparator());
        for (int i=0; i < 8; i++)
        {
            assertEquals(outputStates[i+1], agentStates.get(i).toString());
        }


        //assertEquals(stateStrings + System.lineSeparator(), outContent.toString());
        originalOut.print(outContent.toString());
    }

    // --- monitor ---

    @Test
    public void testMonitor_customTitleIsStored()
    {
        GridList gridList = new GridList();
        try
        {
            gridList.monitor("My Simulation");
        }
        catch (java.awt.HeadlessException e)
        {
            // expected in a headless test environment
        }
        assertEquals("My Simulation", gridList.getMonitorTitle());
    }

    @Test
    public void testMonitor_defaultTitleIsGridListMonitor()
    {
        GridList gridList = new GridList();
        try
        {
            gridList.monitor();
        }
        catch (java.awt.HeadlessException e)
        {
            // expected in a headless test environment
        }
        assertEquals("GridList Monitor", gridList.getMonitorTitle());
    }

    @Test
    public void testMonitor_titleIsNullBeforeMonitorCalled()
    {
        GridList gridList = new GridList();
        assertNull(gridList.getMonitorTitle());
    }

    // --- display ---

    @Test
    public void testDisplay_doesNotThrowUnexpectedException()
    {
        GridList gridList = new GridList();
        Grid grid = new Grid(4);
        for (int i = 0; i < 4; i++)
        {
            Agent agent = new Agent();
            agent.setCurrentState(i % 2);
            grid.addAgent(agent);
        }
        gridList.addGrid(grid);

        try
        {
            gridList.display();
        }
        catch (HeadlessException e)
        {
            // expected in a headless test environment — not a failure
        }
    }

    @Test
    public void testDisplay_emptyGridList_doesNotThrow()
    {
        GridList gridList = new GridList();
        try
        {
            gridList.display();
        }
        catch (HeadlessException e)
        {
            // expected in a headless test environment — not a failure
        }
    }

    @Test
    public void testDisplayGridList()
    {
        GridList gridList = new GridList();
        Random random = new Random();
        ArrayList<StringBuilder> agentStates = new ArrayList<>();

        // Create Grids

        for (int i=0; i < 32; i++)
        {
            Grid grid = new Grid(32);
            ArrayList<String> states = new ArrayList<>();

            // for this Grid create 8 Agents with random states
            for (int j = 0; j < 32; j++)
            {
                Agent agent = new Agent();
                int state = random.nextInt(2);
                agent.setCurrentState(state);
                states.add(Integer.toString(state));
                grid.addAgent(agent);
            }

            gridList.addGrid(grid);
        }

        gridList.display();
    }


    @Test
    public void testCalculateOrder()
    {

        // test empty GridList
        GridList gridList = new GridList();
        int result = gridList.calculateOrder();
        assertEquals(result, 0);

        // test GridList with no coherent Agent segments
        gridList = new GridList();
        Grid grid = new Grid(8);
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(1));
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(1));
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(1));
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(1));

        for(int i = 0; i < 8; i++)
        {
            gridList.addGrid(grid);
        }

        gridList.print();
        result = gridList.calculateOrder();
        assertEquals(result, 0);

        // test GridList with high order
        gridList = new GridList();
        grid = new Grid(9);
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(1));
        grid.addAgent(new Agent(1));
        grid.addAgent(new Agent(1));
        grid.addAgent(new Agent(1));
        grid.addAgent(new Agent(1));
        grid.addAgent(new Agent(1));
        grid.addAgent(new Agent(1));
        grid.addAgent(new Agent(0));
        gridList.addGrid(grid);

        grid = new Grid(9);
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(1));
        grid.addAgent(new Agent(1));
        grid.addAgent(new Agent(1));
        grid.addAgent(new Agent(1));
        grid.addAgent(new Agent(1));
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(0));
        gridList.addGrid(grid);

        grid = new Grid(9);
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(1));
        grid.addAgent(new Agent(1));
        grid.addAgent(new Agent(1));
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(0));
        gridList.addGrid(grid);

        grid = new Grid(9);
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(1));
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(0));
        gridList.addGrid(grid);

        grid = new Grid(9);
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(0));
        grid.addAgent(new Agent(0));
        gridList.addGrid(grid);

        gridList.print();
        result = gridList.calculateOrder();
        assertEquals(result, 0);
    }

    @Test
    public void testExecuteGridList() throws IOException, ParseException {
        GridList gridList = new GridList();
        Random random = new Random();

        Rule rule = new Rule(22);
        rule.load("src/test/data/rule22.json");
        Grid initialGrid = new Grid(20);

        // add Agents from Table 8.2, Complex Adaptive Systems by Miller and Page pg 117.
        int[] states = {1, 1, 1, 0, 0, 1, 0, 0, 0, 0, 0, 1, 1, 1, 0, 1, 1, 1, 0, 0};
        for (int state: states)
        {
            Agent agent = new Agent(state);
            initialGrid.addAgent(agent);
        }

        gridList.addGrid(initialGrid);
        gridList.monitor();

        // iterate through several time-steps, executing our Rule against each Agent
        for(int i=0, j=3; i<j; i++)
        {
            gridList.execute(rule);
        }

        // verify the GridList has the expected Agent values at each time step
        ArrayList<Grid> result = gridList.getGrids();
        assertEquals(1, result.get(0).getAgent(0).getCurrentState());
        assertEquals(1, result.get(0).getAgent(1).getCurrentState());
        assertEquals(1, result.get(0).getAgent(2).getCurrentState());
        assertEquals(0, result.get(0).getAgent(3).getCurrentState());
        assertEquals(0, result.get(0).getAgent(4).getCurrentState());
        assertEquals(1, result.get(0).getAgent(5).getCurrentState());
    }
}
