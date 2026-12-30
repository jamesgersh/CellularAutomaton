import org.json.simple.JSONArray;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.awt.HeadlessException;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static java.io.IOException.*;

public class RuleTest
{
    private Rule rule;

    @BeforeEach
    public void setUp()
    {
        rule = new Rule(22);

        assertEquals("rule22", rule.name());
        int[][] situations = rule.situations();
        assertEquals(8, situations.length);
        assertEquals(0, situations[0][0]);
        assertEquals(0, situations[0][1]);
        assertEquals(0, situations[0][2]);
        assertEquals(0, situations[0][3]);
        assertEquals(0, situations[1][0]);
        assertEquals(0, situations[1][1]);
        assertEquals(1, situations[1][2]);
        assertEquals(1, situations[1][3]);
        assertEquals(0, situations[2][0]);
        assertEquals(1, situations[2][1]);
        assertEquals(0, situations[2][2]);
        assertEquals(1, situations[2][3]);
        assertEquals(0, situations[3][0]);
        assertEquals(1, situations[3][1]);
        assertEquals(1, situations[3][2]);
        assertEquals(0, situations[3][3]);
        assertEquals(1, situations[4][0]);
        assertEquals(0, situations[4][1]);
        assertEquals(0, situations[4][2]);
        assertEquals(1, situations[4][3]);
        assertEquals(1, situations[5][0]);
        assertEquals(0, situations[5][1]);
        assertEquals(1, situations[5][2]);
        assertEquals(0, situations[5][3]);
        assertEquals(1, situations[6][0]);
        assertEquals(1, situations[6][1]);
        assertEquals(0, situations[6][2]);
        assertEquals(0, situations[6][3]);
        assertEquals(1, situations[7][0]);
        assertEquals(1, situations[7][1]);
        assertEquals(1, situations[7][2]);
        assertEquals(0, situations[7][3]);
    }

    // --- Valid inputs ---

    @Test
    public void testCtor()
    {
        // test 3 randomly selected nearest-neighbor 1D rules
        
        rule = new  Rule(22);

        int[][] situations = rule.situations();
        assertEquals(8, situations.length);
        assertEquals("rule22", rule.name());

        assertEquals(0, situations[0][3]);        // action for situation 0 of this Rule
    }

    @Test
    public void testSetSituation_allZeros()
    {
        assertDoesNotThrow(() -> rule.setSituation(0, 0, 0, 0));
    }

    @Test
    public void testSetSituation_allOnes()
    {
        assertDoesNotThrow(() -> rule.setSituation(1, 1, 1, 1));
    }

    @Test
    public void testSetSituation_mixedValidValues()
    {
        assertDoesNotThrow(() -> rule.setSituation(1, 0, 1, 0));
    }

    // --- Invalid currentState ---

    @Test
    public void testSetSituation_currentStateTooLow()
    {
        assertThrows(IllegalArgumentException.class, () -> rule.setSituation(-1, 0, 0, 0));
    }

    @Test
    public void testSetSituation_currentStateTooHigh()
    {
        assertThrows(IllegalArgumentException.class, () -> rule.setSituation(2, 0, 0, 0));
    }

    // --- Invalid leftState ---

    @Test
    public void testSetSituation_leftStateTooLow()
    {
        assertThrows(IllegalArgumentException.class, () -> rule.setSituation(0, -1, 0, 0));
    }

    @Test
    public void testSetSituation_leftStateTooHigh()
    {
        assertThrows(IllegalArgumentException.class, () -> rule.setSituation(0, 2, 0, 0));
    }

    // --- Invalid rightState ---

    @Test
    public void testSetSituation_rightStateTooLow()
    {
        assertThrows(IllegalArgumentException.class, () -> rule.setSituation(0, 0, -1, 0));
    }

    @Test
    public void testSetSituation_rightStateTooHigh()
    {
        assertThrows(IllegalArgumentException.class, () -> rule.setSituation(0, 0, 2, 0));
    }

    // --- Invalid action ---

    @Test
    public void testSetSituation_actionTooLow()
    {
        assertThrows(IllegalArgumentException.class, () -> rule.setSituation(0, 0, 0, -1));
    }

    @Test
    public void testSetSituation_actionTooHigh()
    {
        assertThrows(IllegalArgumentException.class, () -> rule.setSituation(0, 0, 0, 2));
    }

    @Test
    public void testSave_invalidFilename()
    {
        assertThrows(IllegalArgumentException.class, () -> rule.save(""));
        assertThrows(IllegalArgumentException.class, () -> rule.save(null));
        assertThrows(IOException.class, () -> rule.save("/nonexistent/directory/file.txt"));
    }

    @Test
    public void testSave_validFilename() throws IOException, ParseException
    {
        java.io.File file = new java.io.File("/tmp/test_validFilename.json");
        if (file.exists())
        {
            file.delete();
        }

        rule.save("/tmp/test_validFilename.json");

        JSONParser parser = new JSONParser();
        JSONObject jsonObject = (JSONObject) parser.parse(new FileReader("/tmp/test_validFilename.json"));
        assertNotNull(jsonObject);

        assertEquals(rule.name(), jsonObject.get("Name"));

    }

    @Test
    public void test_Rule110() throws IOException
    {
        /*
         This test creates Rule 110 from 'Complex Adaptive Systems' (Miller and Page), pg 131.
         */
        rule.setSituation(0, 0, 0, 0);
        rule.setSituation(0, 0, 1, 1);
        rule.setSituation(0, 1, 0, 1);
        rule.setSituation(0,1,1,1);
        rule.setSituation(1,0,0,0);
        rule.setSituation(1,0,1,1);
        rule.setSituation(1,1,0,1);
        rule.setSituation(1,1,1,0);

        rule.save("src/test/data/test_rule110.json");
    }

    // --- display ---

    @Test
    public void testDisplay_defaultSituations_doesNotThrow()
    {
        try
        {
            rule.display();
        }
        catch (HeadlessException e)
        {
            // expected in a headless test environment — not a failure
        }
    }

    @Test
    public void testDisplay_populatedSituations_doesNotThrow()
    {
        rule.setSituation(0, 0, 0, 0);
        rule.setSituation(0, 0, 1, 1);
        rule.setSituation(0, 1, 0, 1);
        rule.setSituation(0, 1, 1, 1);
        rule.setSituation(1, 0, 0, 0);
        rule.setSituation(1, 0, 1, 1);
        rule.setSituation(1, 1, 0, 1);
        rule.setSituation(1, 1, 1, 0);

        try
        {
            rule.display();
        }
        catch (HeadlessException e)
        {
            // expected in a headless test environment — not a failure
        }
    }

    // ---- load ----

    @Test
    public void testLoad_nullFileNameThrows()
    {
        Rule rule = new Rule(4);
        assertThrows(IllegalArgumentException.class, () -> rule.load(null));
    }

    @Test
    public void testLoadRule_emptyFileNameThrows()
    {
        Rule rule = new Rule(4);
        assertThrows(IllegalArgumentException.class, () -> rule.load(""));
    }

    @Test
    public void testLoadRule_nonexistentFileThrows()
    {
        Rule rule = new Rule(4);
        assertThrows(IllegalArgumentException.class, () -> rule.load("/nonexistent/directory/rule.json"));
    }

    @Test
    public void testLoadRule_directoryInsteadOfFileThrows()
    {
        Rule rule = new Rule(4);
        assertThrows(IllegalArgumentException.class, () -> rule.load("/tmp"));
    }


    @Test
    public void testLoad_malformedJsonThrowsParseException() throws IOException
    {
        File file = new File("/tmp/test_loadRule_malformed.json");
        try (FileWriter writer = new FileWriter(file))
        {
            writer.write("{ not valid json");
        }

        Rule rule = new Rule(7);
        assertThrows(ParseException.class, () -> rule.load(file.getPath()));
    }

    @Test
    public void testLoad_validJsonObject() throws IOException, ParseException
    {
        Rule rule = new Rule(110);
        rule.setSituation(0, 0, 0, 0);
        rule.setSituation(0, 0, 1, 1);
        rule.setSituation(0, 1, 0, 1);
        rule.setSituation(0, 1, 1, 1);
        rule.setSituation(1, 0, 0, 0);
        rule.setSituation(1, 0, 1, 1);
        rule.setSituation(1, 1, 0, 1);
        rule.setSituation(1, 1, 1, 0);

        File file = new File("/tmp/test_loadRule_valid.json");
        if (file.exists())
        {
            file.delete();
        }
        rule.save(file.getPath());

        rule.load("/tmp/test_loadRule_valid.json");

        JSONParser parser = new JSONParser();
        JSONObject ruleObject = (JSONObject) parser.parse(new FileReader("/tmp/test_loadRule_valid.json"));
        JSONArray situations = (JSONArray) ruleObject.get("Situations");
        for(int i = 0; i < situations.size(); i++)
        {
            JSONArray situation = (JSONArray) situations.get(i);

        }
    }


    @Test
    public void test_create()
    {
        Rule rule = new Rule(42);
        rule.create();
        rule.display();
    }

}
