package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class WriteOptionsBuilder_addNotCustomWrittenClass_35_STest {

    @Test
    public void testAddNotCustomWrittenClass() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add a class that should be treated as "not custom written"
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(Integer.class);

        // Assert: the builder returns itself (fluent API)
        assertSame("addNotCustomWrittenClass should return the same builder instance", builder, returned);

        // Build the options and verify the class is present in the not‑custom‑written set
        WriteOptions options = builder.build();
        assertNotNull("WriteOptions should not be null after build()", options);
        assertThat("The not‑custom‑written class set should contain Integer.class",
                options.getNotCustomWrittenClasses(),
                Matchers.hasItem(Integer.class));
    }
}
