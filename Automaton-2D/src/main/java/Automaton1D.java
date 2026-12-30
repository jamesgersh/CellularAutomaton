public class Automaton1D
{
    /*
     This application creates a simulation of a 1-dimensional, nearest-neighbor
      cellular automaton.
     */
    public static void main(String[] args)
    {
        if (args.length != 5)
        {
            System.err.println("Usage: java Automaton1D <name> <rule> <number of Agents> <number of steps> <monitor flag");
            System.exit(1);
        }

        String simulationName = args[0];
        int ruleNumber = Integer.parseInt(args[1]);
        int numberOfAgents = Integer.parseInt(args[2]);
        int numberOfSteps = Integer.parseInt(args[3]);
        boolean monitorFlag = Boolean.parseBoolean(args[4]);

        System.out.println("Running 1D Cellular Simulation " + simulationName + ", rule " + ruleNumber
                + ", number of Agents " + numberOfAgents + ", " + numberOfSteps + " steps, monitor flag " + monitorFlag);

        // Add Agents with random initial states to the Simulation. Allow the user to change the states.
        Grid grid = new Grid(numberOfAgents);
        grid.addRandomAgents();
        grid.editGrid();

        Rule rule = new Rule(ruleNumber);
        Simulation simulation = new Simulation(simulationName, rule, numberOfAgents, monitorFlag);
        simulation.addAgents(grid);
        simulation.execute(numberOfSteps);
    }
}
