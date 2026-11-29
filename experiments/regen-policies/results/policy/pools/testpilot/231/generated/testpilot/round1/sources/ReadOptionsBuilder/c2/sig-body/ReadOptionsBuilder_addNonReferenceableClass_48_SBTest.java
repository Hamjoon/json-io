package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Set;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNonReferenceableClass_48_SBTest {

    // Simple dummy class used for the test
    private static class DummyClass {}

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act
        ReadOptionsBuilder returned = builder.addNonReferenceableClass(DummyClass.class);

        // Verify that the builder returns itself (fluent API)
        assertSame("addNonReferenceableClass should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The 'options' object should have a private Set<Class<?>> field named 'nonRefClasses'
        Field nonRefClassesField = options.getClass().getDeclaredField("nonRefClasses");
        nonRefClassesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefClasses = (Set<Class<?>>) nonRefClassesField.get(options);

        // Assert that the DummyClass has been added to the non‑referenceable class set
        assertNotNull("nonRefClasses set should not be null", nonRefClasses);
        assertTrue("DummyClass should be present in nonRefClasses set",
                nonRefClasses.contains(DummyClass.class));
    }
}
