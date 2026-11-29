package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link MapResolver#traverseFields(JsonObject)}.
 *
 * The test creates a {@link JsonObject} with a few entries, injects an empty
 * {@link java.util.Map} into a fresh {@link MapResolver} instance via reflection,
 * invokes {@code traverseFields} and then verifies that the injected map has
 * been populated with the expected key/value pairs.
 */
public class MapResolver_traverseFields_2_STest {

    @Test
    public void testTraverseFields() throws Exception {
        // Arrange – create a JsonObject with known content
        JsonObject json = new JsonObject();
        json.put("first", "alpha");
        json.put("second", 42);
        json.put("third", true);

        // Create the collaborators required by MapResolver's constructor
        ReadOptions readOptions = new ReadOptions();                     // default options
        ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter = Mockito.mock(Converter.class);

        // Create a fresh MapResolver instance using the proper constructor
        MapResolver resolver = new MapResolver(readOptions, referenceTracker, converter);

        // Inject an empty map into the resolver (the field name in the source is "map")
        Map<String, Object> targetMap = new HashMap<>();
        Field mapField = MapResolver.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(resolver, targetMap);

        // Act – invoke the method under test
        resolver.traverseFields(json);

        // Assert – the injected map should now contain the same entries as the JsonObject
        assertEquals("Map should contain three entries", 3, targetMap.size());
        assertThat(targetMap, Matchers.hasEntry("first", (Object) "alpha"));
        assertThat(targetMap, Matchers.hasEntry("second", (Object) 42));
        assertThat(targetMap, Matchers.hasEntry("third", (Object) true));
    }
}
