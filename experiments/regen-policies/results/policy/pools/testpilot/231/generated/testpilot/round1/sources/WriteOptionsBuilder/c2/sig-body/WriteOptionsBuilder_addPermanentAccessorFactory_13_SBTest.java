package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentAccessorFactory(String, AccessorFactory)}.
 */
public class WriteOptionsBuilder_addPermanentAccessorFactory_13_SBTest {

    @Test
    public void testAddPermanentAccessorFactory() throws Exception {
        // Obtain the private static map that stores the factories
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ACCESSOR_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) mapField.get(null);

        // Ensure a clean state for the test
        factories.clear();

        // First factory
        AccessorFactory firstFactory = Mockito.mock(AccessorFactory.class);
        WriteOptionsBuilder.addPermanentAccessorFactory("myFactory", firstFactory);

        // Verify the map now contains the entry
        assertThat(factories, Matchers.aMapWithSize(1));
        assertTrue("Map should contain key 'myFactory'", factories.containsKey("myFactory"));
        assertSame("Stored factory should be the one we added", firstFactory, factories.get("myFactory"));

        // Second factory with the same name – should replace the previous one
        AccessorFactory secondFactory = Mockito.mock(AccessorFactory.class);
        WriteOptionsBuilder.addPermanentAccessorFactory("myFactory", secondFactory);

        // Verify replacement
        assertThat(factories, Matchers.aMapWithSize(1));
        assertSame("Stored factory should be replaced by the second one", secondFactory, factories.get("myFactory"));
    }
}
