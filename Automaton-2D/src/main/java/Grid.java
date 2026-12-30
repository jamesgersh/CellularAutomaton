import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.util.Random;

public class Grid
{
    /*
     This class represents a 1-dimensional, fixed-size grid of Agents.
     */

    private final int MAX_SIZE = 128;       // the maximum number of Agents that this Grid can contain
    private int maxSize = 128;              // the maximum number of Agents that this Grid does contain
    private ArrayList<Agent> agents;        // the 1-d array of Agents


    /*
     Constructor. Sets the size of the array of Agents.
     @param size    the maximum number of Agents this Grid can contain
    */
    public Grid(int size) throws IllegalArgumentException
    {
        // verify argument
        if(size <= 0 || size > MAX_SIZE)
        {
            throw new IllegalArgumentException("the Grid size must be greater than 0 and less than " + MAX_SIZE);
        }

        this.maxSize = size;
        this.agents = new ArrayList<>();
    }


    /*
     Copy constructor. Creates a new Grid with the same maxSize as other, and a copy of each
     of the other's Agents. Each copied Agent is a distinct instance with the same currentState
     as the original, and this Grid's neighbor links are rebuilt among the copies, so that this
     Grid is independent of other.
     @param other   the Grid to copy
    */
    public Grid(Grid other) throws IllegalArgumentException
    {
        if (other == null)
        {
            throw new IllegalArgumentException("cannot copy a null Grid");
        }

        this.maxSize = other.maxSize;
        this.agents = new ArrayList<>();

        for (Agent original : other.agents)
        {
            Agent copy = new Agent(original);
            this.addAgent(copy);
        }
    }


    /*
     Add an Agent to the Grid. The Agent is added to the right-hand edge of the Grid.
     @param agent   the Agent to add to this Grid
     @return        the total capacity of the agents array
     @throws IllegalArgumentException if the Grid is already full
     */
    public int  addAgent(Agent agent) throws IllegalArgumentException
    {
        // Verify the argument is valid
        if(this.agents.size() == this.maxSize)
        {
            throw new IllegalArgumentException(("cannot add an Agent because Grid is full (" + this.maxSize + ") Agents"));
        }

        // If the Agent has no name then name it with its position in the Grid.
        if(agent.getName() == "unknown")
        {
            agent.setName(String.valueOf(this.getSize()+1));
        }

        // Add the Agent to the edge of the Grid. Update the Agent's left-hand
        // neighbor and set that neighbor's right-hand neighbor to the agent.
        this.agents.add(agent);
        if (this.getSize() > 1)
        {
            // the last Agent in the Grid is the left-neighbor of the first Agent,
            // and it's right-neighbor is the first Agent - that is, the Grid
            // loops around and connects.
            if (this.agents.size() == this.maxSize)
            {
                Agent leftNeighbor = agents.get(this.getSize() - 2);
                agent.setLeftNeighbor(leftNeighbor);
                agent.setRightNeighbor(this.getAgent(0));
                this.getAgent(0).setLeftNeighbor(agent);
                leftNeighbor.setRightNeighbor(agent);
            }
            else
            {
                Agent leftNeighbor = agents.get(this.getSize() - 2);
                agent.setLeftNeighbor(leftNeighbor);
                leftNeighbor.setRightNeighbor(agent);
            }

            // this Agent's left neighbor has this Agent as its right neighbor

        }
        return this.agents.size();
    }


    public void  addRandomAgents()
    {
        Random random = new Random();

        // fill the initial Grid with Agents, each with a random state
        for (int i = 0; i < this.maxSize; i++)
        {
            Agent agent = new Agent();
            int state = random.nextInt(2);
            agent.setCurrentState(state);
            agent.setName("Agent" + i);
            this.addAgent(agent);
        }

        System.out.println(this.maxSize + " Agents with random states added to Simulation.");
    }


    /*
     Print the state of each Agent in the Grid.
     */
    public void  print()
    {
        for(Agent agent : this.agents)
        {
            System.out.print(agent.getCurrentState() + " ");
        }
        System.out.println();
    }

    /*
     Display a modal dialog that shows the state of each Agent in this Grid and allows the user
     to change any state. If the Grid is empty, all maxSize fields are shown blank for the user
     to fill in. On confirmation, entered states are applied: existing agents are updated in-place
     and any newly filled positions create new agents. Each field must contain 0, 1, or be left
     blank. Blank fields stop processing — no agents are added beyond the first blank position.
     */
    public void  editGrid()
    {
        JPanel inputPanel = new JPanel(new java.awt.GridLayout(this.maxSize, 2, 5, 2));
        JTextField[] fields = new JTextField[this.maxSize];

        for (int i = 0; i < this.maxSize; i++)
        {
            inputPanel.add(new JLabel(String.valueOf(i + 1) + ":", JLabel.RIGHT));

            int currentState = (i < this.agents.size()) ? this.agents.get(i).getCurrentState() : -1;
            String text = (currentState >= 0) ? String.valueOf(currentState) : "";
            JTextField field = new JTextField(text, 3);
            field.setHorizontalAlignment(JTextField.CENTER);
            fields[i] = field;
            inputPanel.add(field);
        }

        JScrollPane scrollPane = new JScrollPane(inputPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        JButton okButton     = new JButton("OK");
        JButton cancelButton = new JButton("Cancel");
        JPanel  buttonPanel  = new JPanel();
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);

        JDialog dialog = new JDialog();
        dialog.setTitle("Set Agent States");
        dialog.setModal(true);
        dialog.setResizable(true);
        dialog.setSize(250, 450);
        dialog.setLocationRelativeTo(null);
        dialog.setLayout(new BorderLayout());
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        boolean[] confirmed = {false};

        okButton.addActionListener(e ->
        {
            for (int i = 0; i < this.maxSize; i++)
            {
                String text = fields[i].getText().trim();
                if (!text.isEmpty() && !text.equals("0") && !text.equals("1"))
                {
                    JOptionPane.showMessageDialog(dialog,
                        "Invalid state for Agent " + (i + 1) + ": \"" + text + "\". State must be 0 or 1.",
                        "Invalid State",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            confirmed[0] = true;
            dialog.dispose();
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);

        if (confirmed[0])
        {
            for (int i = 0; i < this.maxSize; i++)
            {
                String text = fields[i].getText().trim();
                if (text.isEmpty())
                {
                    break;
                }
                int state = Integer.parseInt(text);
                if (i < this.agents.size())
                {
                    this.agents.get(i).setCurrentState(state);
                }
                else if (this.agents.size() < this.maxSize)
                {
                    Agent agent = new Agent();
                    agent.setCurrentState(state);
                    this.addAgent(agent);
                }
            }
        }
    }


    // public accessor methods

    /*
     * Get the Agent at the specified position in this Grid.
     */
    public Agent  getAgent(int index) throws IllegalArgumentException
    {
        if (index < 0 || index >= this.maxSize)
        {
            throw new IllegalArgumentException("the Agent index must be between 0 and " + (this.maxSize - 1));
        }
        return this.agents.get(index);
    }


    public int  getSize()
    {
        return this.agents.size();
    }


    public ArrayList<Agent>  getAgents()
    {
        return this.agents;
    }


    public int getMaxSize()
    {
        return this.maxSize;
    }
}
