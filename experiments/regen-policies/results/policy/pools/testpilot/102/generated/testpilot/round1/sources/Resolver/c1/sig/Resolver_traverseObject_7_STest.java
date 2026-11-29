package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests for the protected {@code Resolver#traverseObject(JsonObject)} method.
 */
public class Resolver_traverseObject_7_STest {

    @Test
    public void testTraverseObject() throws Exception {
        // Arrange – create a JsonObject that contains an @id field.
        JsonObject json = new JsonObject();
        json.put("@id", "myId");
        json.put("name", "testObject");

        // Mock the collaborators required by Resolver's constructor.
        JsonReader mockReader = Mockito.mock(JsonReader.class);
        JsonReader.MissingFieldHandler mockHandler = Mockito.mock(JsonReader.MissingFieldHandler.class);
        Injector mockInjector = Mockito.mock(Injector.class);

        // Create the Resolver instance.
        Resolver resolver = new Resolver(mockReader, mockHandler, mockInjector);

        // Act – invoke the protected traverseObject method via reflection.
        Method traverse = Resolver.class.getDeclaredMethod("traverseObject", JsonObject.class);
        traverse.setAccessible(true);
        traverse.invoke(resolver, json);

        // Assert – the internal id‑map should contain the entry we added.
        Field idMapField = Resolver.class.getDeclaredField("idMap");
        idMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, JsonObject> idMap = (Map<String, JsonObject>) idMapField.get(resolver);

        assertNotNull("idMap should have been created", idMap);
        assertTrue("idMap should contain the supplied @id", idMap.containsKey("myId"));
        assertSame("The stored JsonObject should be the same instance we passed", json, idMap.get("myId"));
    }
}
