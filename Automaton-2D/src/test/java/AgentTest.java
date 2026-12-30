import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AgentTest
{
    // --- Default constructor ---

    @Test
    public void testDefaultConstructor_idIsNotNull()
    {
        Agent agent = new Agent();
        assertNotNull(agent.getID());
    }

    @Test
    public void testDefaultConstructor_currentStateIsMinusOne()
    {
        Agent agent = new Agent();
        assertEquals(-1, agent.getCurrentState());
    }

    @Test
    public void testDefaultConstructor_leftNeighborIsNull()
    {
        Agent agent = new Agent();
        assertNull(agent.getLeftNeighbor());
    }

    @Test
    public void testDefaultConstructor_rightNeighborIsNull()
    {
        Agent agent = new Agent();
        assertNull(agent.getRightNeighbor());
    }

    @Test
    public void testDefaultConstructor_eachAgentGetsUniqueID()
    {
        Agent a1 = new Agent();
        Agent a2 = new Agent();
        assertNotEquals(a1.getID(), a2.getID());
    }

    // --- Overloaded constructor ---

    @Test
    public void testOverloadedConstructor_setsCurrentState()
    {
        Agent left  = new Agent();
        Agent right = new Agent();
        Agent agent = new Agent("agent", 1, left, right);
        assertEquals(1, agent.getCurrentState());
    }

    @Test
    public void testOverloadedConstructor_setsLeftNeighbor()
    {
        Agent left  = new Agent();
        Agent right = new Agent();
        Agent agent = new Agent("agent", 0, left, right);
        assertSame(left, agent.getLeftNeighbor());
    }

    @Test
    public void testOverloadedConstructor_setsRightNeighbor()
    {
        Agent left  = new Agent();
        Agent right = new Agent();
        Agent agent = new Agent("agent", 0, left, right);
        assertSame(right, agent.getRightNeighbor());
    }

    @Test
    public void testOverloadedConstructor_stateTooLow()
    {
        Agent left  = new Agent();
        Agent right = new Agent();
        assertThrows(IllegalArgumentException.class, () -> new Agent("agent", -1, left, right));
    }

    @Test
    public void testOverloadedConstructor_stateTooHigh()
    {
        Agent left  = new Agent();
        Agent right = new Agent();
        assertThrows(IllegalArgumentException.class, () -> new Agent("agent", 2, left, right));
    }

    @Test
    public void testOverloadedConstructor_nullNeighborsAllowed()
    {
        assertDoesNotThrow(() -> new Agent("agent", 0, null, null));
    }

    // --- Copy constructor ---

    @Test
    public void testCopyConstructor_copiesName()
    {
        Agent original = new Agent();
        original.setName("Alice");
        Agent copy = new Agent(original);
        assertEquals("Alice", copy.getName());
    }

    @Test
    public void testCopyConstructor_copiesCurrentState()
    {
        Agent original = new Agent();
        original.setCurrentState(1);
        Agent copy = new Agent(original);
        assertEquals(1, copy.getCurrentState());
    }

    @Test
    public void testCopyConstructor_getsNewID()
    {
        Agent original = new Agent();
        Agent copy = new Agent(original);
        assertNotEquals(original.getID(), copy.getID());
    }

    // --- getName / setName ---

    @Test
    public void testGetName_defaultConstructorReturnsUnknown()
    {
        Agent agent = new Agent();
        assertEquals("unknown", agent.getName());
    }

    @Test
    public void testGetName_returnsNameSetBySetName()
    {
        Agent agent = new Agent();
        agent.setName("Alice");
        assertEquals("Alice", agent.getName());
    }

    @Test
    public void testGetName_returnsLatestNameAfterMultipleSets()
    {
        Agent agent = new Agent();
        agent.setName("Alice");
        agent.setName("Bob");
        assertEquals("Bob", agent.getName());
    }

    // --- setCurrentState ---

    @Test
    public void testSetCurrentState_setsZero()
    {
        Agent agent = new Agent();
        agent.setCurrentState(0);
        assertEquals(0, agent.getCurrentState());
    }

    @Test
    public void testSetCurrentState_setsOne()
    {
        Agent agent = new Agent();
        agent.setCurrentState(1);
        assertEquals(1, agent.getCurrentState());
    }

    @Test
    public void testSetCurrentState_tooLow()
    {
        Agent agent = new Agent();
        assertThrows(IllegalArgumentException.class, () -> agent.setCurrentState(-1));
    }

    @Test
    public void testSetCurrentState_tooHigh()
    {
        Agent agent = new Agent();
        assertThrows(IllegalArgumentException.class, () -> agent.setCurrentState(2));
    }

    @Test
    public void testSetCurrentState_invalidDoesNotOverwritePreviousValue()
    {
        Agent agent = new Agent();
        agent.setCurrentState(1);
        assertThrows(IllegalArgumentException.class, () -> agent.setCurrentState(5));
        assertEquals(1, agent.getCurrentState());
    }

    // --- setLeftNeighbor ---

    @Test
    public void testSetLeftNeighbor_setsNeighbor()
    {
        Agent agent    = new Agent();
        Agent neighbor = new Agent();
        agent.setLeftNeighbor(neighbor);
        assertSame(neighbor, agent.getLeftNeighbor());
    }

    @Test
    public void testSetLeftNeighbor_overwritesPreviousNeighbor()
    {
        Agent left  = new Agent();
        Agent right = new Agent();
        Agent agent = new Agent("agent", 0, left, right);
        Agent newLeft = new Agent();
        agent.setLeftNeighbor(newLeft);
        assertSame(newLeft, agent.getLeftNeighbor());
    }

    @Test
    public void testSetLeftNeighbor_nullAllowed()
    {
        Agent left  = new Agent();
        Agent right = new Agent();
        Agent agent = new Agent("agent", 0, left, right);
        assertDoesNotThrow(() -> agent.setLeftNeighbor(null));
        assertNull(agent.getLeftNeighbor());
    }

    // --- setRightNeighbor ---

    @Test
    public void testSetRightNeighbor_setsNeighbor()
    {
        Agent agent    = new Agent();
        Agent neighbor = new Agent();
        agent.setRightNeighbor(neighbor);
        assertSame(neighbor, agent.getRightNeighbor());
    }

    @Test
    public void testSetRightNeighbor_overwritesPreviousNeighbor()
    {
        Agent left  = new Agent();
        Agent right = new Agent();
        Agent agent = new Agent("agent", 0, left, right);
        Agent newRight = new Agent();
        agent.setRightNeighbor(newRight);
        assertSame(newRight, agent.getRightNeighbor());
    }

    @Test
    public void testSetRightNeighbor_nullAllowed()
    {
        Agent left  = new Agent();
        Agent right = new Agent();
        Agent agent = new Agent("agent", 0, left, right);
        assertDoesNotThrow(() -> agent.setRightNeighbor(null));
        assertNull(agent.getRightNeighbor());
    }

    // --- hasLeftNeighbor ---

    @Test
    public void testHasLeftNeighbor_falseByDefault()
    {
        Agent agent = new Agent();
        assertFalse(agent.hasLeftNeighbor());
    }

    @Test
    public void testHasLeftNeighbor_trueAfterSet()
    {
        Agent agent    = new Agent();
        Agent neighbor = new Agent();
        agent.setLeftNeighbor(neighbor);
        assertTrue(agent.hasLeftNeighbor());
    }

    @Test
    public void testHasLeftNeighbor_falseAfterSetToNull()
    {
        Agent left  = new Agent();
        Agent right = new Agent();
        Agent agent = new Agent("agent", 0, left, right);
        agent.setLeftNeighbor(null);
        assertFalse(agent.hasLeftNeighbor());
    }

    // --- hasRightNeighbor ---

    @Test
    public void testHasRightNeighbor_falseByDefault()
    {
        Agent agent = new Agent();
        assertFalse(agent.hasRightNeighbor());
    }

    @Test
    public void testHasRightNeighbor_trueAfterSet()
    {
        Agent agent    = new Agent();
        Agent neighbor = new Agent();
        agent.setRightNeighbor(neighbor);
        assertTrue(agent.hasRightNeighbor());
    }

    @Test
    public void testHasRightNeighbor_falseAfterSetToNull()
    {
        Agent left  = new Agent();
        Agent right = new Agent();
        Agent agent = new Agent("agent", 0, left, right);
        agent.setRightNeighbor(null);
        assertFalse(agent.hasRightNeighbor());
    }
}
