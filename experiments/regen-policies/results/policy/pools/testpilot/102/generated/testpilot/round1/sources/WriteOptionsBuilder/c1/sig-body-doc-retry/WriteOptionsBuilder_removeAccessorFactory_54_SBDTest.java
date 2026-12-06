package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_54_SBDTest {

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Arrange: create a builder and register a dummy accessor factory with a known name
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        AccessorFactory dummyFactory = new AccessorFactory() {
            // The AccessorFactory interface now requires implementation of buildAccessor.
            @Override
            public Accessor buildAccessor(Field field,
                                          Map<Class<?>, Map<String, String>> classToFieldMap,
                                          String fieldName) {
                // Dummy implementation – not used in this test
                return null;
            }
        };

        // The WriteOptionsBuilder API provides a way to add factories; if not, we use reflection
        // to insert the factory directly into the internal map for the purpose of this test.
        // Access the private 'options' field inside WriteOptionsBuilder.
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'accessorFactories' map inside the options object.
        Field factoriesField = options.getClass().getDeclaredField("accessorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) factoriesField.get(options);

        // Put the dummy factory into the map.
        factories.put("dummyFactory", dummyFactory);

        // Verify that the factory is present before removal.
        assertTrue("Factory should be present before removal", factories.containsKey("dummyFactory"));

        // Act: invoke the method under test.
        builder.removeAccessorFactory("dummyFactory");

        // Assert: the factory should no longer be present.
        assertFalse("Factory should be removed after removeAccessorFactory call", factories.containsKey("dummyFactory"));
    }
}
