package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.FastReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringReader;
import java.util.Map;

/**
 * Tests for {@link JsonParser#readValue(Type)}.
 */
public class JsonParser_readValue_1_STest {

    // Simple POJO used for deserialization test
    public static class Person {
        public String name;
        public int age;

        // Needed for json-io to instantiate via reflection
        public Person() {}
    }

    @Test
    public void testReadValue() throws Exception {
        // ---- Test 1: deserialize into a generic Map ----
        String jsonMap = "{\"a\":1,\"b\":\"text\"}";
        JsonParser mapParser = new JsonParser(
                new FastReader(new StringReader(jsonMap)),
                new Resolver()
        );
        Object mapResult = mapParser.readValue(Map.class);
        assertTrue("Result should be a Map", mapResult instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) mapResult;
        assertEquals("Value for key 'a' should be 1", 1, ((Number) map.get("a")).intValue());
        assertEquals("Value for key 'b' should be 'text'", "text", map.get("b"));

        // ---- Test 2: deserialize into a concrete POJO ----
        String jsonPerson = "{\"name\":\"John\",\"age\":30}";
        JsonParser personParser = new JsonParser(
                new FastReader(new StringReader(jsonPerson)),
                new Resolver()
        );
        Object personResult = personParser.readValue(Person.class);
        assertTrue("Result should be a Person", personResult instanceof Person);
        Person person = (Person) personResult;
        assertEquals("Person name should be 'John'", "John", person.name);
        assertEquals("Person age should be 30", 30, person.age);
    }
}
