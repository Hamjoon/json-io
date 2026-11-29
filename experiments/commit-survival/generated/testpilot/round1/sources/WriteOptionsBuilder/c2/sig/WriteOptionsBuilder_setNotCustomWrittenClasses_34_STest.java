package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#setNotCustomWrittenClasses(java.util.Collection)}.
 */
public class WriteOptionsBuilder_setNotCustomWrittenClasses_34_STest {

    @Test
    public void testSetNotCustomWrittenClasses() {
        // Arrange – create a builder and a collection of classes to register
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        List<Class<?>> classes = Arrays.asList(String.class, Integer.class);

        // Act – invoke the method under test
        WriteOptionsBuilder returned = builder.setNotCustomWrittenClasses(classes);

        // Assert – the method should be fluent (return the same builder)
        assertSame("setNotCustomWrittenClasses should return the same builder instance", builder, returned);

        // Assert – the internal collection should contain exactly the supplied classes
        try {
            Field field = WriteOptionsBuilder.class.getDeclaredField("notCustomWrittenClasses");
            field.setAccessible(true);
            Object value = field.get(builder);
            assertNotNull("Internal notCustomWrittenClasses field should not be null", value);
            assertTrue("Internal notCustomWrittenClasses field should be a Collection",
                    value instanceof Collection);
            @SuppressWarnings("unchecked")
            Collection<Class<?>> stored = (Collection<Class<?>>) value;
            // Use Hamcrest matcher for order‑independent comparison
            assertThat("Stored classes should match the supplied collection",
                    stored, Matchers.containsInAnyOrder(String.class, Integer.class));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access internal state of WriteOptionsBuilder: " + e);
        }
    }
}
