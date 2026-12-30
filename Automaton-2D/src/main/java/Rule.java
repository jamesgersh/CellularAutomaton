import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class Rule
{
    /*
     This class implements a Situation in a nearest-neighbor 1D Rule. A Rule's Situation evaluates to True  if
     the state of the Agent's left-hand neighbor equals the value in LEFT_NEIGHBOR_STATE and the right-hand
     neighbor state equals the value of RIGHT_NEIGHBOR_STATE and the current state of the Agent equals the value
     of AGENT_STATE.
    */
    private String name;   // name of this Rule - an integer, globally unique, starting at 1

    // indexes into this Rule's ruleset
    private final int LEFT_NEIGHBOR_STATE = 0;
    private final int AGENT_STATE = 1;              // state of the Agent// state of the left-hand neighbor
    private final int RIGHT_NEIGHBOR_STATE = 2;     // state of the right-hand neighbor
    private final int ACTION = 3;                   // action to take if this rule evaluates to True

    private int fired = -1; // index of the situation that fired last; -1 means execute() has not been called yet

    private int[][] situations = new int[8][4];   // 8-row, 4-column matrix of situation. Each row defines
                                                  // a particular case - 1st column is the left neighbor states, 2nd
                                                  // column is the Agent state, 3rd column is the right neighbor state
                                                  // and the 4th column is the resulting action.

    /*
     Constructor for a Rule instance. The caller passes the rule number, which becomes the name of the Rule.
     The rule number is given by taking the 'actions' column values for each 'situation', from the bottom to the top,
     as binary digits. There are 8 different actions for the 1D nearest-neighbor rule.
     */
    public  Rule(int ruleNumber)
    {
        /*
         Default constructor.
        */
        this.name = "rule" + String.valueOf(ruleNumber);

        // initialize our situation left-, right- neighbor and agent values.
        for(int i = 0; i < this.situations.length; i++)
        {
            if((i & 4) > 0) {
                this.situations[i][LEFT_NEIGHBOR_STATE] = 1;
            }
            if((i & 2) > 0)
            {
                this.situations[i][AGENT_STATE] = 1;
            }
           if((i & 1) > 0)
           {
               this.situations[i][RIGHT_NEIGHBOR_STATE] = 1;
           }
        }

        // set the 'action' for each situation
        for(int i = 0; i < this.situations.length; i++)
        {
            this.situations[i][ACTION] = (ruleNumber & (1 << i)) >>> i;
        }
    }


    public int  setSituation(int leftState,
                             int currentState,
                             int rightState,
                             int action) throws IllegalArgumentException
    {
        /*
         Add a row to this Rule's ruleset. All arguments represent a binary choice. Therefore, each
         must be either 0 or 1. We choose not to make these parameters type bool for future extension of
         this class.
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

        this.situations[row][LEFT_NEIGHBOR_STATE] = leftState;
        this.situations[row][AGENT_STATE]         = currentState;
        this.situations[row][RIGHT_NEIGHBOR_STATE] = rightState;
        this.situations[row][ACTION]              = action;

        return row;
    }


    public void  execute(Agent agent,
                         Agent leftNeighbor,
                         Agent rightNeighbor)
    {
        /*
         Execute this rule for the given Agent object. Computes the ruleSet row
         from the agent's neighbor states and current state, then applies the action.
         @param agent: execute this rule against this agent
         @param leftNeighbor: the agent's left-hand neighbor
         @param rightNeighbor: the agent's right-hand neighbor
        */
        int leftNeighborState  = leftNeighbor.getCurrentState();
        int agentState         = agent.getCurrentState();
        int rightNeighborState = rightNeighbor.getCurrentState();

        int row    = (leftNeighborState << 2) | (agentState << 1) | rightNeighborState;
        int action = this.situations[row][ACTION];

        agent.setCurrentState(action);
        this.fired = row;
        System.out.println("Rule " + this.name + " fired Situation " + row + ", setting Agent "
                           + agent.getName() + " state to: " + agent.getCurrentState());
    }


    public void save(String filename) throws IllegalArgumentException, java.io.IOException
    {
        /*
         Save this Rule (including it's Situations) to the specified file. The JSON is
         written with newlines and tab indentation so that the file is easier to read.
         */
        if (filename == null || filename.isEmpty())
        {
            throw new IllegalArgumentException("Error saving Rule " + this.name + " :filename cannot be null or empty");
        }

        int[][] situations = this.situations;
        int[] situation;

        /*
         Build this object's JSON representation by hand so that it can be written
         with newlines and tab indentation.
         */
        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("\t\"Name\": \"").append(JSONObject.escape(this.name())).append("\",\n");
        json.append("\t\"Situations\": [\n");

        for (int i = 0; i < situations.length; i++)
        {
            situation = situations[i];
            json.append("\t\t[");

            for (int j = 0; j < situation.length; j++)
            {
                json.append("\"").append(situation[j]).append("\"");
                if (j < situation.length - 1)
                {
                    json.append(", ");
                }
            }

            json.append("]");
            if (i < situations.length - 1)
            {
                json.append(",");
            }
            json.append("\n");
        }

        json.append("\t]\n");
        json.append("}");

        /*
         Write this object's JSON to the specified file.
         */
        File file=new File(filename);
        file.createNewFile();
        FileWriter fileWriter = new FileWriter(file);
        fileWriter.write(json.toString());
        fileWriter.flush();
        fileWriter.close();
    }


    /*
    Load this Rule from a saved Rule.
    @param ruleFileName name of the JSON file containing the Rule for this Simulation.
    @returns JSON object containing the loaded Rule
    */
    public void  load(String ruleFileName) throws IllegalArgumentException, IOException, ParseException
    {
        /* verify the argument */
        if (ruleFileName == null || ruleFileName.isEmpty())
        {
            throw new IllegalArgumentException("ruleFileName cannot be null or empty");
        }

        File file = new File(ruleFileName);
        if (!file.isFile())
        {
            throw new IllegalArgumentException("Invalid ruleFileName " + ruleFileName + ": file does not exist");
        }

        // read the Rule's JSON file into a JSONObject
        JSONParser parser = new JSONParser();
        JSONObject ruleObject = (JSONObject) parser.parse(new FileReader(file));

        // load our Name and Situations from the JSONObject
        this.name = ruleObject.get("Name").toString();
        JSONArray situations = (JSONArray) ruleObject.get("Situations");
        for(int i = 0; i < situations.size(); i++)
        {
            JSONArray situation = (JSONArray) situations.get(i);
            this.situations[i][3] = Integer.parseInt(situation.get(3).toString());
        }
    }


    /*
     Display this Rule's situations in a table, in a modal window. Each row of the table
     corresponds to one row of the situations matrix, with row 0 at the top and row 7 at
     the bottom. The columns are, from left to right: row number, left-hand neighbor state,
     current state, right-hand neighbor state and action.
     */
    public void  display()
    {
        String[] columnNames = {"Situation", "Left Neighbor", "Self", "Right Neighbor", "Action"};

        Object[][] data = new Object[this.situations.length][columnNames.length];
        for (int i = 0; i < this.situations.length; i++)
        {
            data[i][0] = i;
            data[i][1] = this.situations[i][LEFT_NEIGHBOR_STATE];
            data[i][2] = this.situations[i][AGENT_STATE];
            data[i][3] = this.situations[i][RIGHT_NEIGHBOR_STATE];
            data[i][4] = this.situations[i][ACTION];
        }

        JTable table = new JTable(data, columnNames);
        table.setEnabled(false);

        JScrollPane scrollPane = new JScrollPane(table);

        JDialog dialog = new JDialog();
        dialog.setTitle("Rule " + this.name);
        dialog.setModal(true);
        dialog.setResizable(true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(null);
        dialog.setLayout(new BorderLayout());
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.setVisible(true);
    }


    /*
     Display this Rule's situations in an editable table, in a modal window, so that a new
     Rule's Actions can be defined interactively. Each row of the table corresponds to one row
     of the situations matrix, with row 0 at the top and row 7 at the bottom. The columns are,
     from left to right: Situation, Left Neighbor, Self, Right Neighbor and Action. Only the
     Action column is editable; edits are applied immediately to this Rule's situations.
     */
    public void  create()
    {
        String[] columnNames = {"Situation", "LH Neighbor", "Self", "RH Neighbor", "Action"};

        DefaultTableModel model = new DefaultTableModel(columnNames, 0)
        {
            @Override
            public boolean  isCellEditable(int row, int column)
            {
                return column == 4;
            }
        };

        for (int i = 0; i < this.situations.length; i++)
        {
            model.addRow(new Object[] {i,
                                       this.situations[i][LEFT_NEIGHBOR_STATE],
                                       this.situations[i][AGENT_STATE],
                                       this.situations[i][RIGHT_NEIGHBOR_STATE],
                                       this.situations[i][ACTION]});
        }

        boolean[] resettingCell = {false};

        model.addTableModelListener(e ->
        {
            if (resettingCell[0])
            {
                return;
            }

            int row = e.getFirstRow();
            if (e.getColumn() == 4 && row >= 0)
            {
                int action = Integer.parseInt(model.getValueAt(row, 4).toString());

                if (action < 0 || action > 1)
                {
                    JOptionPane.showMessageDialog(null,
                            "Invalid action entered for Situation " + row + ": " + action
                                    + ". Action must be either 0 or 1.",
                            "Invalid Action",
                            JOptionPane.ERROR_MESSAGE);

                    // reset the cell back to the previous, still-valid action
                    resettingCell[0] = true;
                    model.setValueAt(this.situations[row][ACTION], row, 4);
                    resettingCell[0] = false;
                }
                else {
                    this.setSituation(this.situations[row][LEFT_NEIGHBOR_STATE],
                            this.situations[row][AGENT_STATE],
                            this.situations[row][RIGHT_NEIGHBOR_STATE],
                            action);
                }
            }
        });

        JTable table = new JTable(model);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer()
        {
            @Override
            public Component  getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                             boolean hasFocus, int row, int column)
            {
                Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                setBackground(column == 4 ? Color.WHITE : Color.LIGHT_GRAY);
                return cell;
            }
        };
        table.setDefaultRenderer(Object.class, cellRenderer);

        ((DefaultTableCellRenderer) table.getTableHeader().getDefaultRenderer())
                .setHorizontalAlignment(SwingConstants.CENTER);

        JScrollPane scrollPane = new JScrollPane(table);

        JDialog dialog = new JDialog();
        dialog.setTitle("Create Rule " + this.name);
        dialog.setModal(true);
        dialog.setResizable(true);
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(null);
        dialog.setLayout(new BorderLayout());
        dialog.add(scrollPane, BorderLayout.CENTER);

        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e ->
        {
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showSaveDialog(dialog);
            if (result == JFileChooser.APPROVE_OPTION)
            {
                try
                {
                    this.save(fileChooser.getSelectedFile().getPath());
                }
                catch (IOException ex)
                {
                    JOptionPane.showMessageDialog(dialog,
                            "Error saving Rule " + this.name + ": " + ex.getMessage(),
                            "Save Failed",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        dialog.add(saveButton, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }


    // public accessor methods

    public int[][]  situations()
    {
        return this.situations;
    }

    public int  fired()
    {
        return this.fired;
    }

    public String  name()
    {
        return this.name;
    }
}
