package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_22_SDTest {

    @Test
    public void testPrettyPrint() {
        // Verify that prettyPrint(true) enables pretty‑printing
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptionsBuilder returnedTrue = builderTrue.prettyPrint(true);
        assertSame("prettyPrint should return the same builder instance", builderTrue, returnedTrue);
        WriteOptions optionsTrue = builderTrue.build();
        assertTrue("prettyPrint(true) should set the option to true", optionsTrue.isPrettyPrint());

        // Verify that prettyPrint(false) disables pretty‑printing
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptionsBuilder returnedFalse = builderFalse.prettyPrint(false);
        assertSame("prettyPrint should return the same builder instance", builderFalse, returnedFalse);
        WriteOptions optionsFalse = builderFalse.build();
        assertFalse("prettyPrint(false) should set the option to false", optionsFalse.isPrettyPrint());
    }
}
