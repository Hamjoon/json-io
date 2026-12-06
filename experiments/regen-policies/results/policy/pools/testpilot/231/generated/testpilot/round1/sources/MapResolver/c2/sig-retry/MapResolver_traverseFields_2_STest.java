package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link MapResolver#traverseFields(com.cedarsoftware.io.JsonObject)}.
 */
public class MapResolver_traverseFields_2_STest {

    @Test
    public void testTraverseFields() {
        // Arrange: create a mock JsonObject that returns an empty entry set.
        JsonObject mockJson = Mockito.mock(JsonObject.class);
        @SuppressWarnings("unchecked")
        Set<Map.Entry<Object, Object>> emptyEntrySet =
                (Set<Map.Entry<Object, Object>>) (Set<?>) java.util.Collections.emptySet();
        Mockito.when(mockJson.entrySet()).thenReturn(emptyEntrySet);

        // Mock the dependencies required by the MapResolver constructor.
        ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker mockReferenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test.
        MapResolver resolver = new MapResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        resolver.traverseFields(mockJson);

        // Assert: verify that traverseFields accessed the entry set of the JsonObject.
        Mockito.verify(mockJson, Mockito.times(1)).entrySet();
    }
}
