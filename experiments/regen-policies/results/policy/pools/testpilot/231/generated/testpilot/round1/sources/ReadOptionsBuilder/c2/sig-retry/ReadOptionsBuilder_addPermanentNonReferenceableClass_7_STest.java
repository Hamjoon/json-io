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
 * Test that {@link ReadOptionsBuilder#addPermanentNonReferenceableClass(Class)} correctly
 * registers the class in the {@link ReadOptions} instance produced by {@code build()}.
 *
 * The test does not rely on the exact name of the internal field that stores the set;
 * instead it discovers the first {@link Set} field via reflection, which makes the test
 * robust against future refactorings of the {@code ReadOptions} implementation.
 */
public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_STest {

    @Test
    public void testAddPermanentNonReferenceableClass() throws Exception {
        // Arrange: create a builder and add a class to the permanent non‑referenceable list
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addPermanentNonReferenceableClass(String.class);

        // Act: build the ReadOptions instance
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);

        // Assert: locate the internal Set that holds permanent non‑referenceable classes
        Field setField = null;
        for (Field f : options.getClass().getDeclaredFields()) {
            if (Set.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                Object value = f.get(options);
                if (value instanceof Set) {
                    setField = f;
                    break;
                }
            }
        }

        assertNotNull("Could not locate a Set field for permanent non‑referenceable classes", setField);

        @SuppressWarnings("unchecked")
        Set<Class<?>> permanentSet = (Set<Class<?>>) setField.get(options);
        assertNotNull("The permanent non‑referenceable classes set should be initialized", permanentSet);
        assertThat("The set should contain the class added via the builder",
                   permanentSet, Matchers.hasItem(String.class));
    }
}
