package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.LinkedHashMap;
import org.mockito.Mockito;

/**
 * Tests for {@link MapResolver#traverseFields(JsonObject)}.
 */
public class MapResolver_traverseFields_2_STest {

    @Test
    public void testTraverseFields() {
        // Arrange: a target map that the resolver will populate
        Map<String, Object> target = new HashMap<>();

        // The MapResolver under test – it receives the target map via its constructor
        MapResolver resolver = new MapResolver(target);

        // Mock a JsonObject so we can control the fields it reports
        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("alpha", "A");
        fields.put("beta", 123);
        fields.put("gamma", true);
        Mockito.when(jsonObj.getFields()).thenReturn(fields);

        // Act: invoke the method under test
        resolver.traverseFields(jsonObj);

        // Assert: the target map now contains exactly the entries supplied by the JsonObject
        assertEquals("Map should contain the same number of entries as the JsonObject fields",
                     fields.size(), target.size());

        for (Map.Entry<String, Object> entry : fields.entrySet()) {
            assertTrue("Map should contain key: " + entry.getKey(), target.containsKey(entry.getKey()));
            assertEquals("Value for key '" + entry.getKey() + "' should match",
                         entry.getValue(), target.get(entry.getKey()));
        }
    }
}
