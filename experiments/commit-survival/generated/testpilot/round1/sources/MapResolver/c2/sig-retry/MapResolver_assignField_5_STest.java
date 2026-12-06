package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Unit test for {@link MapResolver#assignField(JsonObject, Injector, Object)}.
 */
public class MapResolver_assignField_5_STest {

    @Test
    public void testAssignField() {
        // Arrange – create a JsonObject that represents a map entry
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("key", "testKey");
        jsonObj.put("value", "testValue");

        // The map that will receive the entry
        Map<String, String> targetMap = new HashMap<>();

        // Injector is not used for plain values, but the method requires it
        Injector injector = Mockito.mock(Injector.class);

        // Mock the dependencies required by the MapResolver constructor
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        MapResolver resolver = new MapResolver(readOptions, referenceTracker, converter);
        resolver.assignField(jsonObj, injector, targetMap);

        // Assert – the map now contains the expected entry
        assertEquals("The map should contain the value associated with the key",
                     "testValue", targetMap.get("testKey"));
        assertEquals("The map should contain exactly one entry",
                     1, targetMap.size());
    }
}
