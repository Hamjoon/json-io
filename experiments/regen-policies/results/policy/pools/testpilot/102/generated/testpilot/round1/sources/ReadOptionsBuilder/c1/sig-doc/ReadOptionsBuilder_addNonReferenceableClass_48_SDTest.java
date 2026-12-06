package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link ReadOptionsBuilder#addNonReferenceableClass(Class)}.
 */
public class ReadOptionsBuilder_addNonReferenceableClass_48_SDTest {

    @Test
    public void testAddNonReferenceableClass() {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify that the method returns the same builder (chaining support)
        ReadOptionsBuilder returned = builder.addNonReferenceableClass(String.class);
        assertSame("addNonReferenceableClass should return the same builder for chaining", builder, returned);

        // Add a second class to the non‑referenceable list
        builder.addNonReferenceableClass(Integer.class);

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Use reflection to obtain the internal Set that stores the non‑referenceable classes
        try {
            Field field = options.getClass().getDeclaredField("nonReferenceableClasses");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<Class<?>> nonRefSet = (Set<Class<?>>) field.get(options);

            // The set must not be null and must contain both classes we added
            assertNotNull("The nonReferenceableClasses set should be initialized", nonRefSet);
            assertThat("The set should contain the classes added via the builder",
                    nonRefSet, Matchers.hasItems(String.class, Integer.class));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to access nonReferenceableClasses via reflection: " + e);
        }
    }
}
