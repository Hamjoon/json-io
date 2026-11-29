package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#prettyPrint(boolean)}.
 */
public class WriteOptionsBuilder_prettyPrint_22_SBDTest {

    @Test
    public void testPrettyPrint() throws Exception {
        // ----- true case ----------------------------------------------------
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        // method should return the same builder (chaining)
        WriteOptionsBuilder returnedTrue = builderTrue.prettyPrint(true);
        assertSame("prettyPrint should return the same builder instance", builderTrue, returnedTrue);

        // use reflection to inspect the private 'options' field
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsTrue = optionsField.get(builderTrue);

        // the 'prettyPrint' flag inside the options object
        Field prettyField = optionsTrue.getClass().getDeclaredField("prettyPrint");
        prettyField.setAccessible(true);
        Boolean prettyValueTrue = (Boolean) prettyField.get(optionsTrue);
        assertTrue("prettyPrint flag should be true after calling prettyPrint(true)", prettyValueTrue);

        // ----- false case ---------------------------------------------------
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptionsBuilder returnedFalse = builderFalse.prettyPrint(false);
        assertSame("prettyPrint should return the same builder instance", builderFalse, returnedFalse);

        Object optionsFalse = optionsField.get(builderFalse);
        Boolean prettyValueFalse = (Boolean) prettyField.get(optionsFalse);
        assertFalse("prettyPrint flag should be false after calling prettyPrint(false)", prettyValueFalse);

        // ----- chaining case ------------------------------------------------
        WriteOptionsBuilder builderChain = new WriteOptionsBuilder();
        builderChain.prettyPrint(true).prettyPrint(false); // final value should be false
        Object optionsChain = optionsField.get(builderChain);
        Boolean prettyValueChain = (Boolean) prettyField.get(optionsChain);
        assertFalse("Chained prettyPrint calls should leave the flag as the last value (false)", prettyValueChain);
    }
}
