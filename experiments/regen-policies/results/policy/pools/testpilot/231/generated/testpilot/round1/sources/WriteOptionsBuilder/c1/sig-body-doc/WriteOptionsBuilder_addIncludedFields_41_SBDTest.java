package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Collection;

import static org.junit.Assert.assertSame;

/**
 * Tests the {@code addIncludedFields(Map<Class<?>, Collection<String>>)} method of {@link WriteOptionsBuilder}.
 * The method should delegate to {@code addIncludedFields(Class<?>, Collection<String>)} for each map entry
 * and return the same builder instance for chaining.
 */
public class WriteOptionsBuilder_addIncludedFields_41_SBDTest {

    @Test
    public void testAddIncludedFields() {
        // Create a real builder and spy on it so we can verify internal delegation.
        WriteOptionsBuilder builder = Mockito.spy(new WriteOptionsBuilder());

        // Prepare a map with two distinct classes and their field collections.
        Map<Class<?>, Collection<String>> included = new HashMap<>();
        included.put(String.class, Arrays.asList("firstName", "lastName"));
        included.put(Integer.class, Collections.singleton("value"));

        // Invoke the method under test.
        WriteOptionsBuilder returned = builder.addIncludedFields(included);

        // The method must return the same builder instance (fluent API).
        assertSame("Method should return the same builder instance", builder, returned);

        // Verify that the builder delegated to the per‑class overload for each entry.
        Mockito.verify(builder).addIncludedFields(String.class, included.get(String.class));
        Mockito.verify(builder).addIncludedFields(Integer.class, included.get(Integer.class));
    }
}
