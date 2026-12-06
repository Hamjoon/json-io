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

        // Capture the initial state of the accessorFactories map (defaults that the builder ships with)
        Map<String, AccessorFactory> initialMap = getAccessorFactories(builder);
        int initialSize = initialMap.size();

        // Act – add the first factory
        builder.addAccessorFactory("first", firstFactory);
        Map<String, AccessorFactory> mapAfterFirst = getAccessorFactories(builder);

        // Assert – map contains the original entries plus the newly added one
        assertEquals("Map should contain one more entry after first addition",
                initialSize + 1, mapAfterFirst.size());

        // The most recently added factory should appear first in iteration order
        Iterator<String> keysAfterFirst = mapAfterFirst.keySet().iterator();
        assertEquals("The most recently added factory should be first in iteration order",
                "first", keysAfterFirst.next());

        // Verify that the stored factory is the first mock
        assertSame("Stored factory should be the first mock", firstFactory, mapAfterFirst.get("first"));

        // Act – add a second factory
        builder.addAccessorFactory("second", secondFactory);
        Map<String, AccessorFactory> mapAfterSecond = getAccessorFactories(builder);

        // Assert – map now contains two additional entries compared to the original
        assertEquals("Map should contain two more entries after second addition",
                initialSize + 2, mapAfterSecond.size());

        // The most recently added factory should now be first, followed by the previous one
        Iterator<String> keysAfterSecond = mapAfterSecond.keySet().iterator();
        assertEquals("The most recently added factory should be first in iteration order",
                "second", keysAfterSecond.next());
        assertEquals("The previously added factory should be second in iteration order",
                "first", keysAfterSecond.next());

        // Verify that the values are the correct mock instances
        assertSame("Second entry should map to the second mock factory",
                secondFactory, mapAfterSecond.get("second"));
        assertSame("First entry should still map to the first mock factory",
                firstFactory, mapAfterSecond.get("first"));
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
