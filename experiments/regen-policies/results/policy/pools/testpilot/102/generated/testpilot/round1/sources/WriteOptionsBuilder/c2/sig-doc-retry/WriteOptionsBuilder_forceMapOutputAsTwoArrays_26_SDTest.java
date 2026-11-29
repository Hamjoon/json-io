package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_26_SDTest {

    @Test
    public void testForceMapOutputAsTwoArrays() {
        // --- true case -------------------------------------------------------
        WriteOptionsBuilder builderTrue = WriteOptionsBuilder.newBuilder();
        // verify that the method returns the same builder (fluent API)
        WriteOptionsBuilder returnedTrue = builderTrue.forceMapOutputAsTwoArrays(true);
        assertSame("forceMapOutputAsTwoArrays should return the same builder instance",
                builderTrue, returnedTrue);

        WriteOptions optionsTrue = builderTrue.build();
        // the flag should be true
        assertTrue("forceMapOutputAsTwoArrays(true) should set the flag to true",
                optionsTrue.isForceMapOutputAsTwoArrays());

        // --- false case ------------------------------------------------------
        WriteOptionsBuilder builderFalse = WriteOptionsBuilder.newBuilder();
        WriteOptionsBuilder returnedFalse = builderFalse.forceMapOutputAsTwoArrays(false);
        assertSame("forceMapOutputAsTwoArrays should return the same builder instance",
                builderFalse, returnedFalse);

        WriteOptions optionsFalse = builderFalse.build();
        // the flag should be false (default)
        assertFalse("forceMapOutputAsTwoArrays(false) should set the flag to false",
                optionsFalse.isForceMapOutputAsTwoArrays());
    }
}
