package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class Resolver_toJavaObjects_4_SDTest {

    /** Simple DTO used for the test */
    public static class Person {
        public String name;
        public int age;

        // for easier debugging
        @Override
        public String toString() {
            return "Person{name='" + name + "', age=" + age + '}';
        }
    }

    @Test
    public void testToJavaObjects() throws Exception {
        // Build a JsonObject that mimics the structure produced by JsonReader when
        // the `returnAsJsonObjects()` option is used.
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("@type", "com.cedarsoftware.io.Resolver_toJavaObjects_4_SDTest$Person");
        jsonObj.put("name", "Alice");
        jsonObj.put("age", 30);

        // Resolve the JsonObject back into a concrete Java instance.
        // Resolver is abstract; its static method `toJavaObjects` does the work.
        Type targetType = Person.class;               // the expected root type
        Object result = Resolver.toJavaObjects(jsonObj, targetType);

        // Verify that the result is a Person with the expected field values.
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person p = (Person) result;
        assertEquals("Alice", p.name);
        assertEquals(30, p.age);
    }
}
