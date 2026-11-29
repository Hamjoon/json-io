package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNotCustomReaderClass_14_SBTest {

    @Test
    public void testAddNotCustomReaderClass() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act
        ReadOptionsBuilder returned = builder.addNotCustomReaderClass(String.class)
                                            .addNotCustomReaderClass(Integer.class);

        // Assert that the builder returns itself (fluent API)
        assertSame("addNotCustomReaderClass should return the same builder instance", builder, returned);

        // Use reflection to reach the internal options object
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object should contain a Set named notCustomReadClasses
        Field setField = options.getClass().getDeclaredField("notCustomReadClasses");
        setField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) setField.get(options);

        // Verify that both classes were added
        assertNotNull("The notCustomReadClasses set should not be null", notCustomSet);
        assertTrue("String.class should be present in notCustomReadClasses", notCustomSet.contains(String.class));
        assertTrue("Integer.class should be present in notCustomReadClasses", notCustomSet.contains(Integer.class));

        // The set may contain default entries; ensure at least the two we added are present
        assertTrue("The set should contain at least the added classes",
                notCustomSet.containsAll(Arrays.asList(String.class, Integer.class)));
        assertTrue("The set should contain at least two entries", notCustomSet.size() >= 2);
    }
}
