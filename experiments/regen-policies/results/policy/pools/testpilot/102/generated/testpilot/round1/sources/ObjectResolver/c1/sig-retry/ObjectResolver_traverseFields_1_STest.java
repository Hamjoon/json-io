package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ObjectResolver#traverseFields(JsonObject)}.
 */
public class ObjectResolver_traverseFields_1_STest {

    @Test
    public void testTraverseFields() throws Exception {
        // Arrange – create an ObjectResolver with mocked collaborators
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter = Mockito.mock(Converter.class);
        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);

        // The resolver keeps a map of id → actual object.  We simulate that it already
        // knows that id 1 maps to the String "resolved".
        Field objectsField = ObjectResolver.class.getDeclaredField("objects");
        objectsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Integer, Object> objectsMap = (Map<Integer, Object>) objectsField.get(resolver);
        if (objectsMap == null) {
            objectsMap = new HashMap<>();
            objectsField.set(resolver, objectsMap);
        }
        objectsMap.put(1, "resolved");

        // Build a JsonObject that contains a reference to id 1.
        JsonObject root = new JsonObject();
        JsonObject ref = new JsonObject();
        ref.put("@ref", 1);               // json‑io uses the key "@ref" for object references
        root.put("a", ref);               // root has a field "a" that is a reference

        // Act – invoke the method under test
        resolver.traverseFields(root);

        // Assert – the reference should have been replaced with the actual object
        Object result = root.get("a");
        assertEquals("resolved", result);
    }
}
