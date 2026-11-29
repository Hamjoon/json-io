package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Set;
import java.util.Map;

/**
 * Tests for {@link MapResolver#traverseFields(com.cedarsoftware.io.JsonObject)}.
 */
public class MapResolver_traverseFields_2_STest {

    @Test
    public void testTraverseFields() {
        // Arrange: create a mock JsonObject that returns an empty entry set.
        JsonObject mockJson = Mockito.mock(JsonObject.class);
        @SuppressWarnings("unchecked")
        Set<Map.Entry<String, Object>> emptyEntrySet = (Set<Map.Entry<String, Object>>) (Set<?>) java.util.Collections.emptySet();
        Mockito.when(mockJson.entrySet()).thenReturn(emptyEntrySet);

        // Act: invoke the method under test.
        MapResolver resolver = new MapResolver();
        resolver.traverseFields(mockJson);

        // Assert: verify that traverseFields accessed the entry set of the JsonObject.
        Mockito.verify(mockJson, Mockito.times(1)).entrySet();
    }
}
