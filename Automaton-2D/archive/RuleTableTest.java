import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RuleTableTest
{
    private RuleTable ruleTable;

    @BeforeEach
    public void setUp()
    {
        ruleTable = new RuleTable();
    }

    // --- addRule: valid inputs ---

    @Test
    public void testAddRule_allZeros()
    {
        int row = ruleTable.addRule(0, 0, 0, 0);
        assertEquals(0, row);
    }

    @Test
    public void testAddRule_allOnes()
    {
        int row = ruleTable.addRule(1, 1, 1, 1);
        assertEquals(7, row);
    }

    @Test
    public void testAddRule_mixedValidValues()
    {
        int row = ruleTable.addRule(1, 0, 1, 0);
        assertEquals(5, row);
    }

    @Test
    public void testAddRule_rowEncoding()
    {
        // row = (leftState << 2) | (currentState << 1) | rightState
        assertEquals(0, ruleTable.addRule(0, 0, 0, 0));
        assertEquals(1, ruleTable.addRule(0, 0, 1, 0));
        assertEquals(2, ruleTable.addRule(0, 1, 0, 0));
        assertEquals(3, ruleTable.addRule(0, 1, 1, 0));
        assertEquals(4, ruleTable.addRule(1, 0, 0, 0));
        assertEquals(5, ruleTable.addRule(1, 0, 1, 0));
        assertEquals(6, ruleTable.addRule(1, 1, 0, 0));
        assertEquals(7, ruleTable.addRule(1, 1, 1, 0));
    }

    // --- addRule: invalid leftState ---

    @Test
    public void testAddRule_leftStateTooLow()
    {
        assertThrows(IllegalArgumentException.class, () -> ruleTable.addRule(-1, 0, 0, 0));
    }

    @Test
    public void testAddRule_leftStateTooHigh()
    {
        assertThrows(IllegalArgumentException.class, () -> ruleTable.addRule(2, 0, 0, 0));
    }

    // --- addRule: invalid currentState ---

    @Test
    public void testAddRule_currentStateTooLow()
    {
        assertThrows(IllegalArgumentException.class, () -> ruleTable.addRule(0, -1, 0, 0));
    }

    @Test
    public void testAddRule_currentStateTooHigh()
    {
        assertThrows(IllegalArgumentException.class, () -> ruleTable.addRule(0, 2, 0, 0));
    }

    // --- addRule: invalid rightState ---

    @Test
    public void testAddRule_rightStateTooLow()
    {
        assertThrows(IllegalArgumentException.class, () -> ruleTable.addRule(0, 0, -1, 0));
    }

    @Test
    public void testAddRule_rightStateTooHigh()
    {
        assertThrows(IllegalArgumentException.class, () -> ruleTable.addRule(0, 0, 2, 0));
    }

    // --- addRule: invalid action ---

    @Test
    public void testAddRule_actionTooLow()
    {
        assertThrows(IllegalArgumentException.class, () -> ruleTable.addRule(0, 0, 0, -1));
    }

    @Test
    public void testAddRule_actionTooHigh()
    {
        assertThrows(IllegalArgumentException.class, () -> ruleTable.addRule(0, 0, 0, 2));
    }

    // --- getAction: valid inputs ---

    @Test
    public void testGetAction_returnsAddedAction()
    {
        ruleTable.addRule(1, 0, 1, 1);
        assertEquals(1, ruleTable.getAction(1, 0, 1));
    }

    @Test
    public void testGetAction_defaultsToZeroWhenNotSet()
    {
        assertEquals(0, ruleTable.getAction(0, 1, 0));
    }

    @Test
    public void testGetAction_distinctRowsAreIndependent()
    {
        ruleTable.addRule(0, 0, 0, 1);
        ruleTable.addRule(1, 1, 1, 0);

        assertEquals(1, ruleTable.getAction(0, 0, 0));
        assertEquals(0, ruleTable.getAction(1, 1, 1));
    }

    @Test
    public void testGetAction_overwritingRowUpdatesAction()
    {
        ruleTable.addRule(0, 1, 0, 1);
        assertEquals(1, ruleTable.getAction(0, 1, 0));

        ruleTable.addRule(0, 1, 0, 0);
        assertEquals(0, ruleTable.getAction(0, 1, 0));
    }

    // --- getAction: invalid leftState ---

    @Test
    public void testGetAction_leftStateTooLow()
    {
        assertThrows(IllegalArgumentException.class, () -> ruleTable.getAction(-1, 0, 0));
    }

    @Test
    public void testGetAction_leftStateTooHigh()
    {
        assertThrows(IllegalArgumentException.class, () -> ruleTable.getAction(2, 0, 0));
    }

    // --- getAction: invalid currentState ---

    @Test
    public void testGetAction_currentStateTooLow()
    {
        assertThrows(IllegalArgumentException.class, () -> ruleTable.getAction(0, -1, 0));
    }

    @Test
    public void testGetAction_currentStateTooHigh()
    {
        assertThrows(IllegalArgumentException.class, () -> ruleTable.getAction(0, 2, 0));
    }

    // --- getAction: invalid rightState ---

    @Test
    public void testGetAction_rightStateTooLow()
    {
        assertThrows(IllegalArgumentException.class, () -> ruleTable.getAction(0, 0, -1));
    }

    @Test
    public void testGetAction_rightStateTooHigh()
    {
        assertThrows(IllegalArgumentException.class, () -> ruleTable.getAction(0, 0, 2));
    }
}
