package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonReader.ReadOptions;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests the {@link Resolver#toJavaObjects(JsonObject, java.lang.reflect.Type)} method.
 */
public class Resolver_toJavaObjects_4_SDTest {

    /** Simple DTO used for the test. */
    public static class SimpleBean {
        public String name;
        public int age;

        // default constructor required by the resolver
        public SimpleBean() {}
    }

    @Test
    public void testToJavaObjects() {
        // JSON that includes the @type hint for SimpleBean
        String json = "{\"@type\":\"" + SimpleBean.class.getName() + "\",\"name\":\"Alice\",\"age\":30}";

        // Parse the JSON as a JsonObject (Map‑of‑Maps) rather than a concrete Java object
        ReadOptions options = new ReadOptions().returnAsJsonObjects();
        JsonReader reader = new JsonReader(json, options);
        Object parsed = reader.readObject();

        assertTrue("Parsed root should be a JsonObject", parsed instanceof JsonObject);
        JsonObject jsonObj = (JsonObject) parsed;

        // Resolve the JsonObject back to a SimpleBean instance
        Resolver resolver = new Resolver(reader);
        SimpleBean bean = resolver.toJavaObjects(jsonObj, SimpleBean.class);
        assertNotNull("Resolved bean must not be null", bean);
        assertEquals("Alice", bean.name);
        assertEquals(30, bean.age);

        // When the target type is null the resolver should fall back to a generic Map representation
        Resolver resolverForMap = new Resolver(reader);
        Object mapResult = resolverForMap.toJavaObjects(jsonObj, null);
        assertTrue("Result should be a Map when target type is null", mapResult instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) mapResult;
        assertEquals("Alice", map.get("name"));
        // JsonReader parses numbers as Long by default
        assertEquals(30L, map.get("age"));
    }
}
