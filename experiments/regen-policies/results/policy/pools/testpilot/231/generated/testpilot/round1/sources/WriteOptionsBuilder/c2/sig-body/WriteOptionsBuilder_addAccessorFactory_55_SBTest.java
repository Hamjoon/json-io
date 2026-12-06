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

        // Act – add the first factory and capture the internal map via reflection
        WriteOptionsBuilder returned = builder.addAccessorFactory("factory1", factory1);
        assertSame("addAccessorFactory should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field and then its 'accessorFactories' map
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field mapField = options.getClass().getDeclaredField("accessorFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> map = (Map<String, AccessorFactory>) mapField.get(options);

        // Verify the map contains the first entry
        assertEquals("Map should contain exactly one entry after first addition", 1, map.size());
        assertTrue("Map should contain key 'factory1'", map.containsKey("factory1"));
        assertSame("Map should contain the exact factory instance for 'factory1'", factory1, map.get("factory1"));

        // Act – add a second factory
        builder.addAccessorFactory("factory2", factory2);

        // Verify order: the newly added factory must be first (LinkedHashMap preserves insertion order)
        assertEquals("Map should contain exactly two entries after second addition", 2, map.size());

        Iterator<String> keyIter = map.keySet().iterator();
        String firstKey = keyIter.next();
        String secondKey = keyIter.next();

        assertEquals("The most recently added factory should be first in the map", "factory2", firstKey);
        assertEquals("The previously added factory should be second in the map", "factory1", secondKey);

        assertSame("First entry should map to factory2", factory2, map.get(firstKey));
        assertSame("Second entry should map to factory1", factory1, map.get(secondKey));
    }
}
