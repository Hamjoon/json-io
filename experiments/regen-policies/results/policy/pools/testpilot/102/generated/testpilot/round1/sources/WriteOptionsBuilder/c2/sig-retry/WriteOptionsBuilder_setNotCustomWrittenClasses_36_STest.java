package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_setNotCustomWrittenClasses_36_STest {

    @Test
    public void testSetNotCustomWrittenClasses() throws Exception {
        // Arrange: create a collection of classes to be marked as "not custom written"
        List<Class<?>> notCustom = Arrays.asList(String.class, Integer.class, java.math.BigDecimal.class);

        // Act: configure the builder with the collection
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.setNotCustomWrittenClasses(notCustom);

        // Assert: the builder returns itself (fluent API)
        assertSame("setNotCustomWrittenClasses should return the same builder instance", builder, returned);

        // Build the WriteOptions instance that holds the configuration
        WriteOptions options = builder.build();

        // Use reflection to read the private field that stores the collection inside WriteOptions
        Field field = WriteOptions.class.getDeclaredField("notCustomWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<Class<?>> stored = (Collection<Class<?>>) field.get(options);

        // Verify that the stored collection is exactly the one we supplied
        assertNotNull("The internal collection should not be null", stored);
        assertEquals("The internal collection should contain the same number of elements",
                     notCustom.size(), stored.size());
        assertTrue("The internal collection should contain all supplied classes",
                   stored.containsAll(notCustom));
    }
}
