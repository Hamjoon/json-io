package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addNotCustomWrittenClass_33_SDTest {

    @Test
    public void testAddNotCustomWrittenClass() {
        // Create a builder and add two classes to the “not‑custom‑written” list using method chaining
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addNotCustomWrittenClass(String.class)
                .addNotCustomWrittenClass(Integer.class);

        // Build the WriteOptions instance
        WriteOptions options = builder.build();

        // Verify that the options object is not null
        assertNotNull("WriteOptions should not be null after build()", options);

        // Retrieve the internal set that holds the not‑custom‑written classes
        Set<Class<?>> notCustomSet = options.getNotCustomWrittenClasses();

        // The set must contain both classes we added
        assertThat("Set should contain the added classes", notCustomSet, hasItems(String.class, Integer.class));

        // And the size should be exactly 2 (no duplicates, no extra entries)
        assertEquals("Set should contain exactly two entries", 2, notCustomSet.size());
    }
}
