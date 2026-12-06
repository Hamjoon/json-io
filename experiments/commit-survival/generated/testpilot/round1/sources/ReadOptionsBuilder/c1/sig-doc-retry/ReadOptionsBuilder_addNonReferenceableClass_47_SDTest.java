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
 * Test that {@link ReadOptionsBuilder#addNonReferenceableClass(Class)} correctly registers the
 * supplied classes in the {@link ReadOptions} instance produced by {@link ReadOptionsBuilder#build()}.
 *
 * The original test failed because {@code ReadOptions} does not expose a public
 * {@code getNonReferenceableClasses()} method.  To keep the test independent of the
 * library's internal API we retrieve the private {@code nonReferenceableClasses} field
 * via reflection.
 */
public class ReadOptionsBuilder_addNonReferenceableClass_47_SDTest {

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify fluent return value
        ReadOptionsBuilder returned = builder.addNonReferenceableClass(String.class);
        assertSame("addNonReferenceableClass should return the same builder instance", builder, returned);

        // Add a second class using method chaining
        builder.addNonReferenceableClass(Integer.class);

        // Build the ReadOptions instance
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);

        // Obtain the internal set of non‑referenceable classes via reflection
        Set<Class<?>> nonRefClasses = getNonReferenceableClasses(options);

        // Verify that both classes are present in the non‑referenceable set
        assertThat("Non‑referenceable classes should contain String.class",
                nonRefClasses,
                Matchers.hasItem(String.class));

        assertThat("Non‑referenceable classes should contain Integer.class",
                nonRefClasses,
                Matchers.hasItem(Integer.class));

        // Verify that the set contains exactly the two classes we added
        assertEquals("Non‑referenceable class set size should be 2",
                2,
                nonRefClasses.size());
    }

    /**
     * Uses reflection to obtain the private {@code nonReferenceableClasses} field from a
     * {@link ReadOptions} instance.  This approach works across library versions where the
     * field name remains stable but no public accessor is provided.
     *
     * @param options the {@code ReadOptions} instance
     * @return the set of classes registered as non‑referenceable
     * @throws Exception if the field cannot be accessed
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getNonReferenceableClasses(ReadOptions options) throws Exception {
        Field field = options.getClass().getDeclaredField("nonReferenceableClasses");
        field.setAccessible(true);
        return (Set<Class<?>>) field.get(options);
    }
}
