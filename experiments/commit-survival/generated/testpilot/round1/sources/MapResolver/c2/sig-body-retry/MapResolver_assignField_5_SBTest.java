package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code MapResolver#assignField(JsonObject, Injector, Object)} method.
 * The method is expected to copy all entries from the supplied {@link JsonObject}
 * into the target {@link Map} instance.
 */
public class MapResolver_assignField_5_SBTest {

    @Test
    public void testAssignField() {
        // Arrange – create a JsonObject with a few entries
        JsonObject json = new JsonObject();
        json.put("one", 1);
        json.put("two", 2);
        json.put("three", 3);

        // The target map that will receive the entries
        Map<String, Integer> target = new HashMap<>();

        // A mock Injector – the assignField implementation does not need to
        // invoke any behaviour on the injector for simple values, but we provide
        // a mock to satisfy the method signature.
        Injector injector = Mockito.mock(Injector.class);

        // Mock the other collaborators required by MapResolver's constructor
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        MapResolver resolver = new MapResolver(readOptions, referenceTracker, converter);
        resolver.assignField(json, injector, target);

        // Assert – the target map now contains exactly the entries from the JsonObject
        assertEquals("Target map should contain three entries", 3, target.size());
        assertEquals(Integer.valueOf(1), target.get("one"));
        assertEquals(Integer.valueOf(2), target.get("two"));
        assertEquals(Integer.valueOf(3), target.get("three"));

        // Verify that the injector was not used for these primitive values
        Mockito.verifyNoInteractions(injector);
    }
}
