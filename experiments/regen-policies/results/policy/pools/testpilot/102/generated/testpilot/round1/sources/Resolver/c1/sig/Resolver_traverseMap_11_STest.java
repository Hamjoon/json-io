package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Map;

/**
 * Tests for the protected {@code Resolver#traverseMap(JsonObject)} method.
 * The test exercises the reference‑resolution logic that {@code traverseMap}
 * implements by deserialising a JSON document containing an {@code @id}
 * and a {@code $ref} entry.
 */
public class Resolver_traverseMap_11_STest {

    @Test
    public void testTraverseMap() {
        // JSON with an object that has an @id and another object that references it via $ref
        String json = "{\"a\":{\"@id\":\"1\",\"value\":42},\"b\":{\"$ref\":\"1\"}}";

        // JsonReader will internally create a Resolver and invoke traverseMap while reading
        JsonReader reader = new JsonReader(json);
        Object root = reader.readObject();

        // The root must be a Map (the JSON object)
        assertTrue(root instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) root;

        // Both keys should map to the same Java object instance after reference resolution
        Object a = map.get("a");
        Object b = map.get("b");
        assertNotNull("Object for key 'a' should not be null", a);
        assertNotNull("Object for key 'b' should not be null", b);
        assertSame("Reference $ref should resolve to the same instance as @id", a, b);

        // The resolved object should contain the original field 'value' with the correct data
        assertTrue("Resolved object should be a Map", a instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> aMap = (Map<String, Object>) a;
        assertEquals("The 'value' field should be 42", 42L, aMap.get("value"));
    }
}
