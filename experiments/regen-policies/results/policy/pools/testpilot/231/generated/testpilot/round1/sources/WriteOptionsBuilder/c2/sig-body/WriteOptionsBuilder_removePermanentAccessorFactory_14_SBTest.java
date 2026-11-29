package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import org.mockito.Mockito;

public class WriteOptionsBuilder_removePermanentAccessorFactory_14_SBTest {

    @Test
    public void testRemovePermanentAccessorFactory() throws Exception {
        // Obtain the private static BASE_ACCESSOR_FACTORIES map via reflection
        Field field = WriteOptionsBuilder.class.getDeclaredField("BASE_ACCESSOR_FACTORIES");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) field.get(null);

        // Ensure a clean state for the test key
        String testKey = "dummyFactoryForTest";
        factories.remove(testKey);

        // Verify the key is absent initially
        assertFalse("Pre‑condition: map should not contain the test key", factories.containsKey(testKey));

        // Insert a mock AccessorFactory under the test key
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        factories.put(testKey, mockFactory);
        assertTrue("Map should contain the test key after insertion", factories.containsKey(testKey));

        // Invoke the method under test
        WriteOptionsBuilder.removePermanentAccessorFactory(testKey);

        // Verify that the entry has been removed
        assertFalse("Map should no longer contain the test key after removal", factories.containsKey(testKey));

        // Cleanup: ensure removal of any leftover test entry (defensive)
        factories.remove(testKey);
    }
}
