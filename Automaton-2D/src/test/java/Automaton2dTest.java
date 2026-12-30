import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class Automaton2dTest
{

    @Test
    public void test_Agent_single_Situation()
    {
        Rule rule;
        Agent agent = new Agent();
        Agent leftNeighbor = new Agent();
        Agent rightNeighbor= new Agent();

        rule = new Rule(110);


        assertEquals(-1, rule.fired());

        leftNeighbor.setCurrentState(0);
        rightNeighbor.setCurrentState(0);
        agent = new Agent("agent", 0, leftNeighbor, rightNeighbor);
        rule.execute(agent, leftNeighbor, rightNeighbor);
        //assertEquals(agent.getCurrentState(), rule.getAction());
        assertTrue(rule.fired() > -1);
    }

    @Test
    public void test_Agent_two_Situations()
    {
        Rule rule1, rule2;
        Agent agent;
        Agent leftNeighbor;
        Agent rightNeighbor;

        leftNeighbor = new Agent();
        rightNeighbor = new Agent();

        rule1 = new Rule(110);
        assertTrue(rule1.fired() < 0);

        rule2 = new Rule(104);
        //rule2.setLeftState(0);
        //rule2.setRightState(0);
        //rule2.setCurrentState(1);
        //rule2.setAction(0);
        assertTrue(rule2.fired() < 0);

        leftNeighbor.setCurrentState(0);
        rightNeighbor.setCurrentState(0);
        agent = new Agent("agent", 0, leftNeighbor, rightNeighbor);

        /* rule 2 will not fire, leaving the Agent's state at 0 */
        rule2.execute(agent, leftNeighbor, rightNeighbor);
        assertTrue(rule2.fired() < 0);

        /* rule1 will fire, changing the Agent's state from 0 to 1 */
        rule1.execute(agent, leftNeighbor, rightNeighbor);
        assertTrue(rule1.fired() > -1);
        //assertEquals(agent.getCurrentState(), rule1.getAction());

        /* now, rule2 will fire, setting the Agent's state to 1 */
        rule2.execute(agent, leftNeighbor, rightNeighbor);
        assertTrue(rule2.fired() > -1);
        //assertEquals(agent.getCurrentState(), rule2.getAction());
    }

}