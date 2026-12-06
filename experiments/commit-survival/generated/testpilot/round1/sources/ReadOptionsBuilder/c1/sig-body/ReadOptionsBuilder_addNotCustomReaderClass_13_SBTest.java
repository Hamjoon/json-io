package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Set;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNotCustomReaderClass_13_SBTest {

    @Test
    public void testAddNotCustomReaderClass() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> testClass = Integer.class;

        // Act
        ReadOptionsBuilder returned = builder.addNotCustomReaderClass(testClass);

        // Assert that the builder returns itself (fluent API)
        assertSame("addNotCustomReaderClass should return the same builder instance", builder, returned);

        // Use reflection to inspect the internal state of the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object should contain a Set named notCustomReadClasses
        Field setField = options.getClass().getDeclaredField("notCustomReadClasses");
        setField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) setField.get(options);

        // Verify that the class was added to the set
        assertTrue("The class should be present in notCustomReadClasses set",
                notCustomSet.contains(testClass));
    }
}
