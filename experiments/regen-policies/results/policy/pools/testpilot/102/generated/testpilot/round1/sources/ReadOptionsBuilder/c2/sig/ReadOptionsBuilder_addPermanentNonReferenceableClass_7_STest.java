package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentNonReferenceableClass(Class)}.
 */
public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_STest {

    @Test
    public void testAddPermanentNonReferenceableClass() {
        // Create a fresh builder and verify the default set is empty
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions initialOptions = builder.build();
        Set<Class<?>> initialSet = initialOptions.getPermanentNonReferenceableClasses();
        assertTrue("Initial permanent non‑referenceable set should be empty", initialSet.isEmpty());

        // Add a class and verify it appears in the built options
        builder.addPermanentNonReferenceableClass(String.class);
        ReadOptions afterOneAdd = builder.build();
        Set<Class<?>> afterOneSet = afterOneAdd.getPermanentNonReferenceableClasses();
        assertThat("Set should contain the added class",
                afterOneSet, Matchers.containsInAnyOrder(String.class));

        // Add another class using method chaining and verify both are present
        builder.addPermanentNonReferenceableClass(Integer.class)
               .addPermanentNonReferenceableClass(Double.class);
        ReadOptions afterMultipleAdds = builder.build();
        Set<Class<?>> finalSet = afterMultipleAdds.getPermanentNonReferenceableClasses();
        assertThat("Set should contain all added classes",
                finalSet, Matchers.containsInAnyOrder(String.class, Integer.class, Double.class));
    }
}
