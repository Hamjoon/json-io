package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for the protected {@code traverseArray(JsonObject)} method of {@link MapResolver}.
 */
public class MapResolver_traverseArray_3_STest {

    @Test
    public void testTraverseArray() throws Exception {
        // Arrange – create a JsonObject that looks like a JSON array (numeric string keys)
        JsonObject json = new JsonObject();
        json.put("0", "first");
        json.put("1", "second");
        json.put("2", 3);

        // Act – invoke the protected method via reflection
        // MapResolver requires three constructor arguments: ReadOptions, ReferenceTracker and Converter.
        // We can safely use the default constructors for these helper classes.
        ReadOptions readOptions = new ReadOptions();
        ReferenceTracker referenceTracker = new ReferenceTracker();
        Converter converter = new Converter();

        MapResolver resolver = new MapResolver(readOptions, referenceTracker, converter);

        Method traverseArray = MapResolver.class.getDeclaredMethod("traverseArray", JsonObject.class);
        traverseArray.setAccessible(true);
        traverseArray.invoke(resolver, json);

        // Assert – the internal map should contain the array elements keyed by their index
        Field mapField = MapResolver.class.getDeclaredField("map");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> internalMap = (Map<Object, Object>) mapField.get(resolver);

        assertNotNull("Internal map should not be null after traversal", internalMap);
        assertEquals("Map should contain three entries", 3, internalMap.size());

        // The keys are numeric – they may be stored as Long, Integer or String.
        // Verify that the values are present regardless of the exact key type.
        assertThat("Map values should match the JSON array contents",
                internalMap.values(),
                Matchers.containsInAnyOrder("first", "second", 3));
    }
}
