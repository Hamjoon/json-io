package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumAsJsonObject_31_STest {

    @Test
    public void testWriteEnumAsJsonObject() {
        // Test that enabling the flag works and the builder is returned for chaining
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.writeEnumAsJsonObject(true);
        assertSame("writeEnumAsJsonObject should return the same builder instance", builder, returned);

        WriteOptions optionsTrue = builder.build();
        // Use the correct accessor provided by WriteOptions
        assertTrue("writeEnumAsJsonObject flag should be true when set to true",
                optionsTrue.getWriteEnumAsJsonObject());

        // Test that disabling the flag works
        WriteOptionsBuilder builder2 = new WriteOptionsBuilder();
        builder2.writeEnumAsJsonObject(false);
        WriteOptions optionsFalse = builder2.build();
        assertFalse("writeEnumAsJsonObject flag should be false when set to false",
                optionsFalse.getWriteEnumAsJsonObject());
    }
}
