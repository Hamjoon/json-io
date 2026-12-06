package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_20_STest {

    @Test
    public void testShowTypeInfoNever() throws Exception {
        // Create a WriteOptionsBuilder instance and configure it to never show type info
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                                          .showTypeInfoNever();

        // The builder should not be null (fluent API returns the same instance)
        assertNotNull("Builder should not be null", builder);

        // Build the final WriteOptions object
        WriteOptions options = builder.build();

        // Verify that the resulting options object is not null
        assertNotNull("WriteOptions should not be null", options);

        // The type‑info setting should be the enum constant representing “NEVER”.
        // We avoid a direct reference to the enum type because the enum may be
        // declared in a different class (e.g., WriteOptionsBuilder) in some
        // library versions.  Instead we compare the enum name.
        Object typeInfo = options.getClass()
                                 .getMethod("getTypeInfo")
                                 .invoke(options);

        assertNotNull("TypeInfo should not be null", typeInfo);
        assertEquals("TypeInfo should be set to NEVER",
                     "NEVER",
                     typeInfo.toString());
    }
}
