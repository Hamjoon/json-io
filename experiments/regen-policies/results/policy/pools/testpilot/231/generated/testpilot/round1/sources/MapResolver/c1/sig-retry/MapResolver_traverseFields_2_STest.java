package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;

public class MapResolver_traverseFields_2_STest {

    @Test
    public void testTraverseFields() throws Exception {
        // ---------- Arrange ----------
        // Create a mock JsonObject that pretends to contain two entries
        JsonObject jsonObj = mock(JsonObject.class);
        Set<String> keys = new LinkedHashSet<>(Arrays.asList("alpha", "beta"));
        // JsonObject.keySet() returns a raw Set in the current library version,
        // so we need an unchecked cast to satisfy the generic signature.
        @SuppressWarnings("unchecked")
        Set rawKeys = (Set) keys;
        when(jsonObj.keySet()).thenReturn(rawKeys);
        when(jsonObj.get("alpha")).thenReturn(42);
        when(jsonObj.get("beta")).thenReturn("answer");

        // The MapResolver constructor in the current version requires
        // ReadOptions, ReferenceTracker and Converter.  We can safely mock
        // these collaborators because the test only exercises traverseFields().
        ReadOptions readOptions = mock(ReadOptions.class);
        ReferenceTracker referenceTracker = mock(ReferenceTracker.class);
        Converter converter = mock(Converter.class);

        // Instantiate the resolver with the mocked collaborators.
        MapResolver resolver = new MapResolver(readOptions, referenceTracker, converter);

        // Prepare the backing map that the resolver should populate.
        Map<String, Object> backingMap = new LinkedHashMap<>();

        // The resolver holds its target map in a private field named "map".
        // Use reflection to inject our backing map before invoking the method.
        Field mapField = MapResolver.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(resolver, backingMap);

        // ---------- Act ----------
        resolver.traverseFields(jsonObj);

        // ---------- Assert ----------
        // Retrieve the map again (it should be the same instance we injected).
        @SuppressWarnings("unchecked")
        Map<String, Object> resultMap = (Map<String, Object>) mapField.get(resolver);

        assertEquals("Map should contain exactly two entries", 2, resultMap.size());
        assertTrue("Map should contain key 'alpha'", resultMap.containsKey("alpha"));
        assertTrue("Map should contain key 'beta'", resultMap.containsKey("beta"));
        assertEquals("Value for 'alpha' should be 42", 42, resultMap.get("alpha"));
        assertEquals("Value for 'beta' should be 'answer'", "answer", resultMap.get("beta"));
    }
}
