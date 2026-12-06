package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_24_SBDUTest {

    @Test
    public void testPrettyPrint() throws Exception {
        // Test that prettyPrint(true) results in a WriteOptions with prettyPrint == true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder().prettyPrint(true);
        WriteOptions optionsTrue = builderTrue.build();

        Field prettyPrintField = WriteOptions.class.getDeclaredField("prettyPrint");
        prettyPrintField.setAccessible(true);
        assertTrue("prettyPrint should be true when set to true", (Boolean) prettyPrintField.get(optionsTrue));

        // Test that prettyPrint(false) results in a WriteOptions with prettyPrint == false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder().prettyPrint(false);
        WriteOptions optionsFalse = builderFalse.build();

        assertFalse("prettyPrint should be false when set to false", (Boolean) prettyPrintField.get(optionsFalse));
    }
}
