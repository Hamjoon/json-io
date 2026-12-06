package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentAccessorFactory(String, AccessorFactory)}.
 */
public class WriteOptionsBuilder_addPermanentAccessorFactory_11_SBDTest {

    @Test
    public void testAddPermanentAccessorFactory() throws Exception {
        // Obtain the private static map that holds the permanent factories.
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ACCESSOR_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> baseFactories = (Map<String, AccessorFactory>) mapField.get(null);

        // Preserve original state so we can restore it after the test.
        int originalSize = baseFactories.size();

        // Use a unique name to avoid colliding with any existing entry.
        String uniqueName = "testFactory_" + System.nanoTime();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);

        try {
            // Call the method under test.
            WriteOptionsBuilder.addPermanentAccessorFactory(uniqueName, mockFactory);

            // Verify that the factory was added.
            assertTrue("Factory map should contain the new key", baseFactories.containsKey(uniqueName));
            assertSame("Factory map should contain the exact instance that was added",
                       mockFactory, baseFactories.get(uniqueName));
            // Also verify that the size grew by exactly one.
            assertEquals("Factory map size should increase by one", originalSize + 1, baseFactories.size());
        } finally {
            // Clean up: remove the test entry to keep static state unchanged for other tests.
            baseFactories.remove(uniqueName);
        }

        // Ensure cleanup succeeded.
        assertEquals("Factory map size should be restored to original", originalSize, baseFactories.size());
        assertFalse("Factory map should no longer contain the test key after cleanup", baseFactories.containsKey(uniqueName));
    }
}
