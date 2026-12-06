package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNonReferenceableClass_47_SBTest {

    // Simple dummy class used for testing
    private static class Dummy {}

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> dummyClass = Dummy.class;

        // Act
        ReadOptionsBuilder returned = builder.addNonReferenceableClass(dummyClass);

        // Assert that the builder returns itself (fluent API)
        assertSame("addNonReferenceableClass should return the same builder instance", builder, returned);

        // Use reflection to inspect the internal nonRefClasses set
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field nonRefField = options.getClass().getDeclaredField("nonRefClasses");
        nonRefField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefSet = (Set<Class<?>>) nonRefField.get(options);

        // Verify that the dummy class was added to the set
        assertTrue("The class should be present in nonRefClasses after adding",
                nonRefSet.contains(dummyClass));
    }
}
