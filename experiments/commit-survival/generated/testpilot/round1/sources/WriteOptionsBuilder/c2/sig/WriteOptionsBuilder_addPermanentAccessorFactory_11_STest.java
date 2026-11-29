package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertNotNull;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentAccessorFactory(String, AccessorFactory)}.
 */
public class WriteOptionsBuilder_addPermanentAccessorFactory_11_STest {

    @Test
    public void testAddPermanentAccessorFactory() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create two distinct mock factories
        // --------------------------------------------------------------------
        AccessorFactory firstFactory = Mockito.mock(AccessorFactory.class);
        AccessorFactory secondFactory = Mockito.mock(AccessorFactory.class);

        // --------------------------------------------------------------------
        // Act – add the first factory under a given name
        // --------------------------------------------------------------------
        WriteOptionsBuilder.addPermanentAccessorFactory("myTestFactory", firstFactory);

        // --------------------------------------------------------------------
        // Locate the internal static map that stores permanent accessor factories.
        // The exact field name is not part of the public API, so we locate it
        // reflectively by looking for a static Map whose name contains "accessor".
        // --------------------------------------------------------------------
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())
                    && java.lang.reflect.Modifier.isStatic(f.getModifiers())
                    && f.getName().toLowerCase().contains("accessor")) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the internal permanent accessor factory map", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> accessorMap = (Map<String, AccessorFactory>) mapField.get(null);

        // --------------------------------------------------------------------
        // Assert – the map contains the entry we just added.
        // --------------------------------------------------------------------
        assertThat("Map should contain the newly added factory",
                accessorMap, hasEntry("myTestFactory", firstFactory));

        // --------------------------------------------------------------------
        // Act – add a second factory with the same name (should replace the first).
        // --------------------------------------------------------------------
        WriteOptionsBuilder.addPermanentAccessorFactory("myTestFactory", secondFactory);

        // --------------------------------------------------------------------
        // Assert – the map now holds the second factory for the same key.
        // --------------------------------------------------------------------
        assertThat("Factory should be replaced by the second one",
                accessorMap.get("myTestFactory"), is(secondFactory));
    }
}
