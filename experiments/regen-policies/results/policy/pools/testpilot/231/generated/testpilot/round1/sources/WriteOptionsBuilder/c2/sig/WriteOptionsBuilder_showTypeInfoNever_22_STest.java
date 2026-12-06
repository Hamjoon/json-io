package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptions.TypeInfo;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_22_STest {

    @Test
    public void testShowTypeInfoNever() {
        // Verify fluent return value
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.showTypeInfoNever();
        assertSame("showTypeInfoNever should return the same builder instance", builder, returned);

        // Build the options and verify the type‑info setting
        WriteOptions options = builder.build();
        assertNotNull("WriteOptions must not be null", options);
        assertEquals("TypeInfo should be NEVER after calling showTypeInfoNever()",
                TypeInfo.NEVER, options.getTypeInfo());
    }
}
