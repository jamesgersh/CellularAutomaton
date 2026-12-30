import javax.swing.JDialog;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.BorderLayout;
import java.awt.Color;
import java.security.InvalidParameterException;
import java.util.ArrayList;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Map;

public class GridList
{
    /*
     This class implements a list of Grids. This represents a simulation over time. Each
     Grid in the list represents a discrete instance of time in the simulation.
     */

    private ArrayList<Grid> grids;        // the list of Grids; each represents a discrete time step in the simulation

    private JTextPane          monitorPane;               // text pane for the live monitor window; null if monitor is not open
    private StyledDocument     monitorDocument;           // document backing monitorPane
    private SimpleAttributeSet monitorLineNumberStyle;
    private SimpleAttributeSet monitorGridStyle;
    private SimpleAttributeSet monitorZeroStyle;          // style for agents with state 0 (green)
    private SimpleAttributeSet monitorOneStyle;           // style for agents with state 1 (brown)
    private String             monitorTitle;              // title shown in the monitor window title bar
    private int                gridSize;                  // number of Agents in each Grid (all Grids must be same size)


    public  GridList()
    {
        this.grids = new ArrayList<>();
        this.gridSize = 0;
    }

    /*
     Add a Grid to our list. This represents another discrete time step in the simulation.
     @param grid: the Grid to add to our GridList
     @return the number of Grids now in our list
     */
    public int  addGrid(Grid grid) throws InvalidParameterException
    {
        // verify grid is the correct size - or set the correct size if this is the initial Grid.
        if(this.gridSize == 0)
        {
            this.gridSize = grid.getSize();
        }
        else
        {
            if(grid.getSize() != this.gridSize)
            {
                throw new InvalidParameterException(String.format("Error adding Grid: Grid is wrong size (%d), should be %d",
                                grid.getSize(), this.gridSize));
            }
        }

        this.grids.add(grid);
        return this.grids.size();
    }

    /*
     Execute the specified rule on the current Grid in our list. We create a new Grid that
     is a copy of the current Grid, then execute the specified rule against each Agent in
     the new Grid. This effects the evolution of our Agents through time - each Grid in
     our list represents another discrete time-step in the simulation.
     */
    public void  execute(Rule rule)
    {
        // add a copy of the current Grid to our list
        Grid currentGrid = this.getCurrentGrid();
        Grid newGrid = new Grid(currentGrid);

        // execute the specified Rule against each Agent in the new Grid
        for(int i=0, j=newGrid.getSize(); i<j; i++)
        {
            Agent newAgent = newGrid.getAgent(i);
            rule.execute(newAgent,
                         currentGrid.getAgent(i).getLeftNeighbor() ,
                         currentGrid.getAgent(i).getRightNeighbor());
        }

        // add this new Grid to our list - it represents the new 'current' Grid
        this.addGrid(newGrid);

        // refresh the live monitor window if it is open
        if (this.monitorPane != null)
        {
            updateMonitor();
        }
    }

    /*
     Print this list of Grids. This represents a discrete time simulation, with each
     Grid representing a discrete time-step. The earliest time-step is at the
     top of the list and is printed first.
     */
    public void  print()
    {
        System.out.println();

        for (Grid grid : this.grids)
        {
            grid.print();
        }
    }

    /*
     Display this list of Grids in a modal window. Each Grid occupies one line,
     with the earliest time-step at the top. Each line is prefixed with a
     line number, starting at 0, displayed in blue.
     */
    public void  display()
    {
        JTextPane textPane = new JTextPane();
        textPane.setEditable(false);
        textPane.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 14));

        SimpleAttributeSet lineNumberStyle = new SimpleAttributeSet();
        StyleConstants.setForeground(lineNumberStyle, Color.BLUE);

        SimpleAttributeSet gridStyle = new SimpleAttributeSet();

        StyledDocument document = textPane.getStyledDocument();

        // capture the output of each Grid's print() into a string, one Grid per line
        PrintStream original = System.out;

        try
        {
            for (int i = 0; i < this.grids.size(); i++)
            {
                ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                System.setOut(new PrintStream(buffer));
                this.grids.get(i).print();
                System.setOut(original);

                document.insertString(document.getLength(), i + "  ", lineNumberStyle);
                document.insertString(document.getLength(), buffer.toString(), gridStyle);
            }
        }
        catch (BadLocationException e)
        {
            throw new RuntimeException(e);
        }
        finally
        {
            System.setOut(original);
        }

        JScrollPane scrollPane = new JScrollPane(textPane);

        JDialog dialog = new JDialog();
        dialog.setTitle("GridList");
        dialog.setModal(true);
        dialog.setResizable(true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(null);
        dialog.setLayout(new BorderLayout());
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.setVisible(true);
    }


    /*
     Open a live monitor window that displays this GridList and updates automatically each
     time execute() is called. The window is non-modal so the simulation continues to run
     while it is open. Calling monitor() again replaces the previous monitor window.
     Each Grid occupies one line, with the earliest time-step at the top. Line numbers
     are displayed in blue.
     @param title: Use this string for the monitor window title
     */
    public void  monitor(String title)
    {
        this.monitorTitle = title;

        monitorPane = new JTextPane();
        monitorPane.setEditable(false);
        monitorPane.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 14));

        monitorLineNumberStyle = new SimpleAttributeSet();
        StyleConstants.setForeground(monitorLineNumberStyle, Color.BLUE);
        monitorGridStyle = new SimpleAttributeSet();

        monitorZeroStyle = new SimpleAttributeSet();
        StyleConstants.setForeground(monitorZeroStyle, new Color(0, 150, 0));

        monitorOneStyle = new SimpleAttributeSet();
        StyleConstants.setForeground(monitorOneStyle, new Color(139, 69, 19));

        monitorDocument = monitorPane.getStyledDocument();

        // populate with whatever is already in the GridList
        try
        {
            for (int i = 0; i < this.grids.size(); i++)
            {
                insertGridRow(i, this.grids.get(i));
            }
        }
        catch (BadLocationException e)
        {
            throw new RuntimeException(e);
        }

        JScrollPane scrollPane = new JScrollPane(monitorPane);

        JDialog dialog = new JDialog();
        dialog.setTitle(title);
        dialog.setModal(false);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(true);
        dialog.setSize(550, 400);
        dialog.setLocationRelativeTo(null);
        dialog.setLayout(new BorderLayout());
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.setVisible(true);

        dialog.addWindowListener(new java.awt.event.WindowAdapter()
        {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e)
            {
                monitorPane = null;
            }
        });
    }


    /*
     Overridden method that sets the monitor window title to a default value
     */
    public void  monitor()
    {
        monitor("GridList Monitor");
    }


    /*
     Append the most recently added Grid to the monitor window and scroll to show it.
     Called automatically by execute() whenever the monitor is open.
     */
    private void  updateMonitor()
    {
        int index = this.grids.size() - 1;
        try
        {
            insertGridRow(index, this.grids.get(index));
            monitorPane.setCaretPosition(monitorDocument.getLength());
        }
        catch (BadLocationException e)
        {
            throw new RuntimeException(e);
        }
    }


    /*
     Insert one row into the monitor document: a blue line-number prefix followed by each
     agent's state, coloured light grey for 0 and black for 1.
     */
    private void  insertGridRow(int rowIndex, Grid grid) throws BadLocationException
    {
        monitorDocument.insertString(monitorDocument.getLength(), String.format("%05d  ", rowIndex), monitorLineNumberStyle);
        for (Agent agent : grid.getAgents())
        {
            SimpleAttributeSet style = (agent.getCurrentState() == 0) ? monitorZeroStyle : monitorOneStyle;
            monitorDocument.insertString(monitorDocument.getLength(), agent.getCurrentState() + " ", style);
        }
        monitorDocument.insertString(monitorDocument.getLength(), "\n", monitorGridStyle);
    }


    /*
     Calculate the Order of the current GridList. Order is a measure of the portion of
     Agents that form higher-level structures. The value ranges from 0 to 100. A value of 0
     would indicate no higher-level structures formed, while a 100 would indicate that all
     the Agents form higher-level structures at each time step.

     Each grid in our GridList represents a time-step. We check each time-step for a set of
     Agents with the same value. A GridList with a large set of ordered, contiguous Agents
     has high order - those with fewer contiguous same-value Agents have less order. The set
     of coherent Agents extends across several time-steps. Graphically, a high-order
     GridList displays multiple downward-facing triangles of '1s' when time-steps are displayed
     in time sequence (initial time-step at the top).

     A GridList's Order represents the Order of the Rule used to populate the GridList. The
     Order calculated here is assigned to the Rule executed - it is the Rule's Order.
     */
    public int calculateOrder()
    {
        int order = 0;
        Map.Entry<Integer, Integer> segment;
        //int coherentSegments[][];
        record Row(int gridIndex, Map.Entry<Integer, Integer> entry) {}
        ArrayList<Row> coherentSegments = new ArrayList<>();

        for(int i = 0; i < this.grids.size(); i++)
        {
            Grid grid = this.grids.get(i);
            int leftAnchor = -1;
            int rightAnchor = -1;

            for(int j = 0, k = grid.getSize(); j < k; j++)
            {
                if(grid.getAgent(j).getCurrentState() == grid.getAgent(j).getRightNeighbor().getCurrentState())
                {
                    if (leftAnchor == -1)
                    {
                        leftAnchor = j;
                    }
                    rightAnchor = j + 1;

                    // if the Agent is at the right edge of the Grid then the left-hand
                    // anchor is the first Agent in the grid - on the left edge.
                    if (rightAnchor == grid.getSize()) {
                        rightAnchor = 0;
                    }
                }
                else
                {
                    // if the right anchor is > the left anchor then we found a segment of Agents
                    // whose states are the same - a coherent group of Agents.
                    if (leftAnchor > -1)
                    {
                        coherentSegments.add(new Row(i, Map.entry(leftAnchor, rightAnchor)));
                        leftAnchor = -1;
                        rightAnchor = -1;
                    }
                }
            }

            // if we are scanning a coherent segement and get to the right-hand edge of the Grid
            // then wrap around to the left-hand edge and continue scanning the segment
            if(leftAnchor > -1)
            {
                for(int j = 0; j < leftAnchor; j++)
                {
                    if (grid.getAgent(rightAnchor).getRightNeighbor().getCurrentState() == grid.getAgent(j).getCurrentState())
                    {
                        rightAnchor = j + 1;
                    }
                    else
                    {
                        break;
                    }
                }
                coherentSegments.add(new Row(i, Map.entry(leftAnchor, rightAnchor)));
            }
        }

        // Check for coherent segments that stretch across the edges of the GridList. This
        // occurs when we have a coherent segment on both the left-hand and right-hand edge
        // of a Grid, and both segments have Agents with the same value.
        for(int i = 0; i < coherentSegments.size(); i++)
        {
            Row row = coherentSegments.get(i);
            int gridIndex = row.gridIndex;
            int leftAnchor = row.entry().getKey();
            int rightAnchor = row.entry().getValue();

            for(int j = i + 1;  j < coherentSegments.size(); j++)
            {
                Row compareRow = coherentSegments.get(j);
                int compareGridIndex = compareRow.gridIndex;

                if( compareGridIndex == gridIndex )
                {
                    int compareLeftAnchor = compareRow.entry().getKey();
                    int compareRightAnchor = compareRow.entry().getValue();
                    if (leftAnchor == 0 & rightAnchor == compareRightAnchor)
                    {
                        // the Row we are comparing to is a subset of this row - mark it for deletion
                        coherentSegments.set(i, new Row(gridIndex, Map.entry(-1, -1)));
                    }
                }
                else
                {
                    break;
                }
            }
        }

        return order;
    }


    // public accessor methods

    public String getMonitorTitle() {return this.monitorTitle;}

    public ArrayList<Grid> getGrids()
    {
        return this.grids;
    }

    public Grid getGrid(int index) throws IllegalArgumentException
    {
        if (index < 0 || index >= this.grids.size())
        {
            throw new IllegalArgumentException(String.format("Invalid index %d", index));
        }
        return this.grids.get(index);
    }

    public Grid getCurrentGrid()
    {
        return this.grids.get(this.grids.size() - 1);
    }

}
