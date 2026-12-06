package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.Map;

/**
 * Tests the protected Resolver.traverseMap(JsonObject) method indirectly via JsonReader.
 * The JsonReader uses Resolver internally, which calls traverseMap while deserialising
 * JSON that contains object references.
 */
public class Resolver_traverseMap_11_STest {

    @Test
    public void testTraverseMap() {
        // JSON array with two elements:
        // 1) an object with an @id so it can be referenced later
        // 2) an object that contains a @ref to the first object
        String json = "["
                + "{\"@id\":1,\"name\":\"Alice\",\"age\":30},"
                + "{\"person\":{\"@ref\":1}}"
                + "]";

        // JsonReader will create a Resolver internally and invoke traverseMap while parsing.
        Object result = JsonReader.jsonToJava(json, null);

        // The result should be a List with two entries.
        assertTrue("Result should be a List", result instanceof List);
        List<?> list = (List<?>) result;
        assertEquals("List should contain exactly two elements", 2, list.size());

        // The first element is the original object with @id.
        Object first = list.get(0);
        assertTrue("First element should be a Map", first instanceof Map);
        Map<?,?> firstMap = (Map<?,?>) first;
        assertEquals("Alice", firstMap.get("name"));
        assertEquals(30, ((Number) firstMap.get("age")).intValue());

        // The second element should contain a resolved reference to the first object.
        Object second = list.get(1);
        assertTrue("Second element should be a Map", second instanceof Map);
        Map<?,?> secondMap = (Map<?,?>) second;

        // The key "person" should map to the same map instance as the first element.
        Object person = secondMap.get("person");
        assertTrue("person should be a Map", person instanceof Map);
        assertSame("The @ref should resolve to the original object", firstMap, person);
    }
}
