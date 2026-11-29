package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_24_SBUTest {

    @Test
    public void testPrettyPrint() throws Exception {
        // Test with prettyPrint = true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder().prettyPrint(true);
        Object optionsTrue = builderTrue.build();

        Field prettyPrintFieldTrue = optionsTrue.getClass().getDeclaredField("prettyPrint");
        prettyPrintFieldTrue.setAccessible(true);
        assertTrue("prettyPrint should be true when set to true", (Boolean) prettyPrintFieldTrue.get(optionsTrue));

        // Test with prettyPrint = false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder().prettyPrint(false);
        Object optionsFalse = builderFalse.build();

        Field prettyPrintFieldFalse = optionsFalse.getClass().getDeclaredField("prettyPrint");
        prettyPrintFieldFalse.setAccessible(true);
        assertFalse("prettyPrint should be false when set to false", (Boolean) prettyPrintFieldFalse.get(optionsFalse));
    }
}
