package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_41_SDTest {

    // Simple POJO used only for the class key in the map
    private static class Sample {
        public String a;
        public int b;
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare the map that will be passed to addIncludedFields(...)
        // ------------------------------------------------------------
        Map<Class<?>, Collection<String>> includeMap = new HashMap<>();
        includeMap.put(Sample.class, Arrays.asList("a", "b"));

        // ------------------------------------------------------------
        // 2. Build the WriteOptions using the builder
        // ------------------------------------------------------------
        // The current version of WriteOptionsBuilder does not provide a static
        // builder() method, so we instantiate it directly.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addIncludedFields(includeMap);
        WriteOptions options = builder.build();

        // ------------------------------------------------------------
        // 3. Extract the private field 'includedFields' from WriteOptions
        //    (WriteOptions does not expose a public getter for this data)
        // ------------------------------------------------------------
        Field f = WriteOptions.class.getDeclaredField("includedFields");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> actualMap =
                (Map<Class<?>, Collection<String>>) f.get(options);

        // ------------------------------------------------------------
        // 4. Verify that the map stored inside WriteOptions matches the one
        //    we supplied to the builder.
        // ------------------------------------------------------------
        assertNotNull("includedFields map should not be null", actualMap);
        assertEquals("Map size should be 1", 1, actualMap.size());
        assertTrue("Map should contain Sample.class as key", actualMap.containsKey(Sample.class));

        Collection<String> actualFields = actualMap.get(Sample.class);
        assertNotNull("Field collection for Sample.class should not be null", actualFields);
        // Order is not guaranteed, so compare as Sets
        assertEquals("Field collection should contain exactly the supplied names",
                new HashSet<>(Arrays.asList("a", "b")),
                new HashSet<>(actualFields));
    }
}
