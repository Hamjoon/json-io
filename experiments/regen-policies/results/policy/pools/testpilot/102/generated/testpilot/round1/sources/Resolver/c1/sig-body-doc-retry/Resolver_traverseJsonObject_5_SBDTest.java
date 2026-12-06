package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_traverseJsonObject_5_SBDTest {

    /** Simple POJO used for the test */
    public static class Person {
        public String name;
        public Person(String name) { this.name = name; }
    }

    @Test
    public void testTraverseJsonObject() throws Exception {
        // ------------------------------------------------------------
        // 1. Build a JsonReader.JsonObject instance via reflection.
        // ------------------------------------------------------------
        Class<?> jsonObjClass = Class.forName("com.cedarsoftware.io.JsonReader$JsonObject");
        Object jsonObj = jsonObjClass.getDeclaredConstructor().newInstance();

        // The JsonObject holds a map of properties, a target object and a flag.
        // Populate those fields directly.
        Field mapField = jsonObjClass.getDeclaredField("map");
        mapField.setAccessible(true);
        Map<String, Object> map = new HashMap<>();          // empty map – nothing to traverse
        mapField.set(jsonObj, map);

        Field targetField = jsonObjClass.getDeclaredField("target");
        targetField.setAccessible(true);
        Person expected = new Person("Alice");
        targetField.set(jsonObj, expected);

        Field finishedField = jsonObjClass.getDeclaredField("isFinished");
        finishedField.setAccessible(true);
        finishedField.setBoolean(jsonObj, false);           // not finished so Resolver will process it

        // ------------------------------------------------------------
        // 2. Invoke Resolver.traverseJsonObject(JsonObject)
        // ------------------------------------------------------------
        // Resolver is abstract, so we instantiate an anonymous subclass.
        Resolver resolver = new Resolver() { };
        @SuppressWarnings("unchecked")
        Person actual = (Person) resolver.traverseJsonObject((JsonReader.JsonObject) jsonObj);

        // ------------------------------------------------------------
        // 3. Verify that the returned object is the same instance we set
        //    as the target of the JsonObject.
        // ------------------------------------------------------------
        assertSame("Resolver should return the original target object", expected, actual);
    }
}
