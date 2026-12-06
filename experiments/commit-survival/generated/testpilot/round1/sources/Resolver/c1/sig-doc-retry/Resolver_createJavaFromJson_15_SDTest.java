package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ResolverImpl;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_createJavaFromJson_15_SDTest {

    // Simple POJO used for the test
    public static class Person {
        public String name;
        public int age;
    }

    @Test
    public void testCreateJavaFromJson() throws Exception {
        // Resolver is abstract; use its concrete implementation.
        Resolver resolver = new ResolverImpl();

        // -------------------------------------------------
        // 1. JsonObject → Java POJO conversion
        // -------------------------------------------------
        JsonObject jsonPerson = new JsonObject();
        jsonPerson.put("$type", Person.class.getName()); // tell Resolver the target type
        jsonPerson.put("name", "Alice");
        jsonPerson.put("age", 42);

        Object javaObj = resolver.createJavaFromJson(jsonPerson);
        assertTrue("Result should be a Person instance", javaObj instanceof Person);
        Person person = (Person) javaObj;
        assertEquals("Alice", person.name);
        assertEquals(42, person.age);

        // -------------------------------------------------
        // 2. Primitive (or non‑JsonObject) pass‑through
        // -------------------------------------------------
        Integer primitive = 7;
        Object primitiveResult = resolver.createJavaFromJson(primitive);
        assertSame("Primitive values should be returned unchanged", primitive, primitiveResult);

        // -------------------------------------------------
        // 3. Object[] → JsonObject wrapper conversion
        // -------------------------------------------------
        Object[] array = new Object[] { "first", "second" };
        Object arrayResult = resolver.createJavaFromJson(array);
        assertTrue("Array root should be wrapped in a JsonObject", arrayResult instanceof JsonObject);
        JsonObject wrapper = (JsonObject) arrayResult;
        // The wrapper should contain the original array under the special key "$array"
        // (JSON‑IO uses "$array" to store the raw array when wrapping)
        assertTrue("Wrapper should contain the original array under $array",
                wrapper.containsKey("$array") && wrapper.get("$array") == array);
    }
}
