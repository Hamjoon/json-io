package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_setNotCustomWrittenClasses_34_STest {

    @Test
    public void testSetNotCustomWrittenClasses() {
        // Arrange – create a builder and a collection of classes to register
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        List<Class<?>> classes = Arrays.asList(String.class, Integer.class);

        // Act – invoke the method under test
        WriteOptionsBuilder returned = builder.setNotCustomWrittenClasses(classes);

        // Assert – the builder should be returned for fluent chaining
        assertSame("setNotCustomWrittenClasses should return the same builder instance", builder, returned);

        // Assert – the internal collection should contain exactly the supplied classes
        try {
            Field field = WriteOptionsBuilder.class.getDeclaredField("notCustomWrittenClasses");
            field.setAccessible(true);
            Object value = field.get(builder);

            assertNotNull("Internal notCustomWrittenClasses field must not be null", value);
            assertTrue("Internal notCustomWrittenClasses field must be a Collection", value instanceof Collection);

            @SuppressWarnings("unchecked")
            Collection<Class<?>> stored = (Collection<Class<?>>) value;
            // The builder may copy the collection, so we compare contents, not identity
            assertThat("Stored classes must match the supplied collection",
                    stored, containsInAnyOrder(String.class, Integer.class));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while accessing notCustomWrittenClasses: " + e);
        }
    }
}
