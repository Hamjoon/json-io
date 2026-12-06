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
        // Arrange – create a mock JsonObject with two entries
        JsonObject jsonObj = mock(JsonObject.class);
        Set<String> keys = new LinkedHashSet<>(Arrays.asList("alpha", "beta"));
        when(jsonObj.keySet()).thenReturn(keys);
        when(jsonObj.get("alpha")).thenReturn(42);
        when(jsonObj.get("beta")).thenReturn("answer");

        // MapResolver expects a concrete map instance and the map class.
        Map<String, Object> backingMap = new LinkedHashMap<>();
        MapResolver resolver = new MapResolver(backingMap, LinkedHashMap.class);

        // Act – invoke the method under test
        resolver.traverseFields(jsonObj);

        // Assert – the internal map should now contain the two entries from the JsonObject
        // (We use reflection to obtain the private field that holds the map, in case the
        //  resolver does not expose it directly.)
        Field mapField = MapResolver.class.getDeclaredField("map");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> resultMap = (Map<String, Object>) mapField.get(resolver);

        assertEquals("Map should contain exactly two entries", 2, resultMap.size());
        assertTrue("Map should contain key 'alpha'", resultMap.containsKey("alpha"));
        assertTrue("Map should contain key 'beta'", resultMap.containsKey("beta"));
        assertEquals("Value for 'alpha' should be 42", 42, resultMap.get("alpha"));
        assertEquals("Value for 'beta' should be 'answer'", "answer", resultMap.get("beta"));
    }
}
