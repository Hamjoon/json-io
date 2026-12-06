package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_prettyPrint_22_SBUTest {

    @Test
    public void testPrettyPrint() throws Exception {
        // Test that prettyPrint(true) results in a WriteOptions with prettyPrint == true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.prettyPrint(true).build();

        Field prettyFieldTrue = optionsTrue.getClass().getDeclaredField("prettyPrint");
        prettyFieldTrue.setAccessible(true);
        boolean prettyValueTrue = (Boolean) prettyFieldTrue.get(optionsTrue);
        assertTrue("prettyPrint should be true when set to true", prettyValueTrue);

        // Test that prettyPrint(false) results in a WriteOptions with prettyPrint == false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.prettyPrint(false).build();

        Field prettyFieldFalse = optionsFalse.getClass().getDeclaredField("prettyPrint");
        prettyFieldFalse.setAccessible(true);
        boolean prettyValueFalse = (Boolean) prettyFieldFalse.get(optionsFalse);
        assertFalse("prettyPrint should be false when set to false", prettyValueFalse);
    }
}
