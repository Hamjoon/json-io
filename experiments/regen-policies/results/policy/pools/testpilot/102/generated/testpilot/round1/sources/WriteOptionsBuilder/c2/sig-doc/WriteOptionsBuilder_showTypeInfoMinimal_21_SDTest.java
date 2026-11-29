package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptions.TypeInfo;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_showTypeInfoMinimal_21_SDTest {

    @Test
    public void testShowTypeInfoMinimal() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable minimal type‑info handling
        WriteOptionsBuilder returned = builder.showTypeInfoMinimal();

        // Assert: the builder returns itself for fluent chaining
        assertSame("showTypeInfoMinimal should return the same builder instance", builder, returned);

        // Build the WriteOptions instance
        WriteOptions options = builder.build();

        // Verify that the type‑info setting is MINIMAL
        assertNotNull("WriteOptions should not be null", options);
        TypeInfo typeInfo = options.getTypeInfo();
        assertNotNull("TypeInfo should not be null", typeInfo);
        assertThat("TypeInfo should be set to MINIMAL after showTypeInfoMinimal()", typeInfo, is(TypeInfo.MINIMAL));
    }
}
