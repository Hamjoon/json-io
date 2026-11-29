package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_56_STest {

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Arrange: create a builder and register a dummy accessor factory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory dummyFactory = Mockito.mock(AccessorFactory.class);
        builder.addAccessorFactory("dummy", dummyFactory);

        // Use reflection to obtain the internal map that holds the factories.
        // The exact field name may differ between library versions, so we locate it
        // dynamically by looking for a Map field whose name contains "factory".
        Field factoriesField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())
                    && f.getName().toLowerCase().contains("factory")) {
                factoriesField = f;
                break;
            }
        }
        assertNotNull("Could not locate the accessor factories field via reflection", factoriesField);
        factoriesField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories =
                (Map<String, AccessorFactory>) factoriesField.get(builder);

        // Verify that the dummy factory is present
        assertTrue("Factory map should contain the dummy entry after addition",
                factories.containsKey("dummy"));
        assertSame("Stored factory should be the same instance that was added",
                dummyFactory, factories.get("dummy"));

        // Act: remove the factory using the method under test
        WriteOptionsBuilder returned = builder.removeAccessorFactory("dummy");

        // Assert: the method returns the same builder (fluent API)
        assertSame("removeAccessorFactory should return the same builder instance",
                builder, returned);

        // Verify that the dummy factory has been removed from the internal map
        assertFalse("Factory map should no longer contain the dummy entry after removal",
                factories.containsKey("dummy"));
    }
}
