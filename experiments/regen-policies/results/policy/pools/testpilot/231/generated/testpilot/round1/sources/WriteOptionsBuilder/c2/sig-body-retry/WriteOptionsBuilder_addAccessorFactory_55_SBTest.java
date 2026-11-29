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
        // Arrange – create a fresh builder and two mock factories
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory factory1 = Mockito.mock(AccessorFactory.class);
        AccessorFactory factory2 = Mockito.mock(AccessorFactory.class);

        // Use reflection to reach the private 'options' field and then its 'accessorFactories' map
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field mapField = options.getClass().getDeclaredField("accessorFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> map = (Map<String, AccessorFactory>) mapField.get(options);

        // Record the initial size – the builder may already contain default factories
        int initialSize = map.size();

        // Act – add the first factory and capture the returned builder
        WriteOptionsBuilder returned = builder.addAccessorFactory("factory1", factory1);
        assertSame("addAccessorFactory should return the same builder instance", builder, returned);

        // Verify the map now contains exactly one more entry than before
        assertEquals("Map should contain exactly one additional entry after first addition",
                initialSize + 1, map.size());

        // Verify that the newly added entry is the first entry in the LinkedHashMap
        Iterator<String> keyIter = map.keySet().iterator();
        String firstKey = keyIter.next();
        assertEquals("The most recently added factory should be first in the map", "factory1", firstKey);
        assertSame("Map should contain the exact factory instance for 'factory1'", factory1, map.get(firstKey));

        // Act – add a second factory
        builder.addAccessorFactory("factory2", factory2);

        // Verify the map now contains exactly two additional entries compared to the original size
        assertEquals("Map should contain exactly two additional entries after second addition",
                initialSize + 2, map.size());

        // Verify order: the newly added factory must be first, the previous one second
        keyIter = map.keySet().iterator();
        firstKey = keyIter.next();   // should be "factory2"
        String secondKey = keyIter.next(); // should be "factory1"

        assertEquals("The most recently added factory should be first in the map", "factory2", firstKey);
        assertEquals("The previously added factory should be second in the map", "factory1", secondKey);

        assertSame("First entry should map to factory2", factory2, map.get(firstKey));
        assertSame("Second entry should map to factory1", factory1, map.get(secondKey));
    }
}
