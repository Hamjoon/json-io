package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Iterator;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addAccessorFactory_55_SBTest {

    @Test
    public void testAddAccessorFactory() throws Exception {
        // Arrange – create a builder and two mock factories
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory firstFactory = Mockito.mock(AccessorFactory.class);
        AccessorFactory secondFactory = Mockito.mock(AccessorFactory.class);

        // Act – add the first factory
        builder.addAccessorFactory("first", firstFactory);
        Map<String, AccessorFactory> mapAfterFirst = getAccessorFactories(builder);

        // Assert – map contains exactly the first entry
        assertEquals("Map should contain one entry after first addition", 1, mapAfterFirst.size());
        assertSame("Stored factory should be the first mock", firstFactory, mapAfterFirst.get("first"));

        // Act – add a second factory
        builder.addAccessorFactory("second", secondFactory);
        Map<String, AccessorFactory> mapAfterSecond = getAccessorFactories(builder);

        // Assert – map now contains two entries and the newest is first (LinkedHashMap order)
        assertEquals("Map should contain two entries after second addition", 2, mapAfterSecond.size());
        Iterator<String> keys = mapAfterSecond.keySet().iterator();
        assertEquals("The most recently added factory should be first in iteration order", "second", keys.next());
        assertEquals("The previously added factory should be second in iteration order", "first", keys.next());

        // Verify that the values are the correct mock instances
        assertSame("Second entry should map to the second mock factory", secondFactory, mapAfterSecond.get("second"));
        assertSame("First entry should still map to the first mock factory", firstFactory, mapAfterSecond.get("first"));
    }

    /**
     * Uses reflection to obtain the internal {@code accessorFactories} map from the builder's
     * {@code options} field. This mirrors the internal state that {@code addAccessorFactory}
     * manipulates.
     */
    @SuppressWarnings("unchecked")
    private Map<String, AccessorFactory> getAccessorFactories(WriteOptionsBuilder builder) throws Exception {
        // Access the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'accessorFactories' field inside the options object
        Field factoriesField = options.getClass().getDeclaredField("accessorFactories");
        factoriesField.setAccessible(true);
        return (Map<String, AccessorFactory>) factoriesField.get(options);
    }
}
