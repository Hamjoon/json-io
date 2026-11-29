package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonStandardGetter_47_SDTest {

    // Simple dummy class with a non‑standard getter method.
    public static class Dummy {
        public int getFoo() { return 42; }
    }

    @Test
    public void testAddNonStandardGetter() {
        // Arrange – create a fresh builder.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – register a non‑standard getter for Dummy.foo.
        builder.addNonStandardGetter(Dummy.class, "foo", "getFoo");

        // Build the WriteOptions to expose the internal configuration.
        WriteOptions options = builder.build();

        // Assert – the non‑standard getter map contains the expected entry.
        Map<Class<?>, Map<String, String>> nonStandardGetters = options.getNonStandardGetters();
        assertNotNull("Non‑standard getter map should not be null", nonStandardGetters);
        assertTrue("Map should contain entry for Dummy class", nonStandardGetters.containsKey(Dummy.class));

        Map<String, String> fieldMap = nonStandardGetters.get(Dummy.class);
        assertNotNull("Field map for Dummy should not be null", fieldMap);
        assertEquals("Getter method name should be recorded correctly", "getFoo", fieldMap.get("foo"));
    }
}
