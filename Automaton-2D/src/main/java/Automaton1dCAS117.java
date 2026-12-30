public class Automaton1dCAS117
{
    /*
     This application creates a simulation of a 1-dimensional, nearest-neighbor
      cellular automaton.
     */
    public static void main(String[] args)
    {
        if (args.length != 2)
        {
            System.err.println("Usage: java Automaton1dCAS117 <number of steps> <monitor flag");
            System.exit(1);
        }

        String simulationName = "CAS117";
        int ruleNumber = 22;
        int numberOfAgents = 20;
        int numberOfSteps = Integer.parseInt(args[0]);
        boolean monitorFlag = Boolean.parseBoolean(args[1]);

        // set up the initial Grid with Agent values from pg 117 of Complex Adaptive Systems (Blake & Miller)
        Grid grid = new Grid(numberOfAgents);
        Agent agent = new Agent(1);
        grid.addAgent(agent);
        agent = new Agent(1);
        grid.addAgent(agent);
        agent = new Agent(1);
        grid.addAgent(agent);
        agent = new Agent(0);
        grid.addAgent(agent);
        agent = new Agent(0);
        grid.addAgent(agent);
        agent = new Agent(1);
        grid.addAgent(agent);
        agent = new Agent(0);
        grid.addAgent(agent);
        agent = new Agent(0);
        grid.addAgent(agent);
        agent = new Agent(0);
        grid.addAgent(agent);
        agent = new Agent(0);
        grid.addAgent(agent);
        agent = new Agent(0);
        grid.addAgent(agent);
        agent = new Agent(1);
        grid.addAgent(agent);
        agent = new Agent(1);
        grid.addAgent(agent);
        agent = new Agent(1);
        grid.addAgent(agent);
        agent = new Agent(0);
        grid.addAgent(agent);
        agent = new Agent(1);
        grid.addAgent(agent);
        agent = new Agent(1);
        grid.addAgent(agent);
        agent = new Agent(1);
        grid.addAgent(agent);
        agent = new Agent(0);
        grid.addAgent(agent);
        agent = new Agent(0);
        grid.addAgent(agent);

        // display the Grid to the User
        grid.editGrid();

        System.out.println("Running 1D Cellular Simulation for CAS (Miller & Blake pg 117) " + simulationName + ", rule " + ruleNumber
                + ", number of Agents " + numberOfAgents + ", " + numberOfSteps + " steps, monitor flag " + monitorFlag);

        Rule rule = new Rule(ruleNumber);
        Simulation simulation = new Simulation(simulationName, rule, numberOfAgents, true);
        simulation.addAgents(grid);
        simulation.execute(numberOfSteps);
    }
}
