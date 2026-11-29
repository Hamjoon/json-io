package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_19_STest {

    @Test
    public void testShowTypeInfoNever() {
        // Create a fresh builder and configure it to never show type information
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions options = builder.showTypeInfoNever().build();

        // Verify that the resulting WriteOptions reports the correct TypeInfo setting
        assertNotNull("WriteOptions should not be null", options);
        assertEquals("TypeInfo should be set to NEVER",
                WriteOptions.TypeInfo.NEVER,
                options.getTypeInfo());

        // Re‑apply the same setting and ensure the value remains unchanged
        WriteOptions options2 = builder.showTypeInfoNever().build();
        assertEquals("Re‑applying showTypeInfoNever should keep TypeInfo as NEVER",
                WriteOptions.TypeInfo.NEVER,
                options2.getTypeInfo());
    }
}
