package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_41_STest {

    @Test
    public void testAddIncludedFields() {
        // Prepare a map of class → field names
        Map<Class<?>, Collection<String>> included = new HashMap<>();
        included.put(String.class, Arrays.asList("value"));
        included.put(Integer.class, new HashSet<>(Arrays.asList("intValue")));

        // Create the builder and invoke the method under test
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addIncludedFields(included);

        // The builder should be returned for fluent chaining
        assertSame("addIncludedFields should return the same builder instance", builder, returned);

        // Verify that the internal state now contains the supplied map
        try {
            Field field = WriteOptionsBuilder.class.getDeclaredField("includedFields");
            field.setAccessible(true);
            Object stored = field.get(builder);

            assertNotNull("The internal includedFields map must not be null", stored);
            assertTrue("The internal includedFields field must be a Map", stored instanceof Map);

            @SuppressWarnings("unchecked")
            Map<Class<?>, Collection<String>> storedMap = (Map<Class<?>, Collection<String>>) stored;

            // The stored map should be equal (by content) to the map we supplied
            assertEquals("The stored includedFields map should match the supplied map", included, storedMap);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while accessing WriteOptionsBuilder.includedFields: " + e);
        }
    }
}
