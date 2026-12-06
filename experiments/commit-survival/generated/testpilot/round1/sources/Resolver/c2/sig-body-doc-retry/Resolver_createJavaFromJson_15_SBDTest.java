package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ResolverImpl;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Deque;

import static org.junit.Assert.*;

public class Resolver_createJavaFromJson_15_SBDTest {

    // simple POJO used for the JsonObject test case
    public static class Person {
        public String name;
        public int age;

        public Person() { }
    }

    @Test
    public void testCreateJavaFromJson() throws Exception {
        // -------------------------------------------------
        // 1. Primitive / non‑JsonObject, non‑array case
        // -------------------------------------------------
        Resolver resolverPrim = new ResolverImpl();
        String primitive = "just a string";
        Object primResult = resolverPrim.createJavaFromJson(primitive);
        assertSame("Primitive values should be returned unchanged", primitive, primResult);

        // -------------------------------------------------
        // 2. Object[] case
        // -------------------------------------------------
        Resolver resolverArray = new ResolverImpl();
        Object[] array = new Object[] {"alpha", 42};
        Object arrayResult = resolverArray.createJavaFromJson(array);
        assertSame("When root is an Object[] the same array instance must be returned", array, arrayResult);

        // Verify that a JsonObject wrapper was pushed onto the resolver's internal stack
        Field stackField = Resolver.class.getDeclaredField("stack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<JsonObject> stackArray = (Deque<JsonObject>) stackField.get(resolverArray);
        assertEquals("Stack should contain exactly one element after array handling", 1, stackArray.size());
        JsonObject wrapper = stackArray.peek();
        assertNotNull("Wrapper JsonObject must not be null", wrapper);
        assertSame("Wrapper's target must be the original array", array, wrapper.getTarget());
        assertArrayEquals("Wrapper's jsonArray must be the original array", array, wrapper.getJsonArray());

        // -------------------------------------------------
        // 3. JsonObject case
        // -------------------------------------------------
        Resolver resolverJson = new ResolverImpl();

        // Build a JsonObject that represents a Person instance
        JsonObject jsonObj = new JsonObject();
        jsonObj.setTargetClassName(Person.class.getName()); // tell the resolver which class to instantiate
        jsonObj.put("name", "Bob");
        jsonObj.put("age", 30);

        Object jsonResult = resolverJson.createJavaFromJson(jsonObj);
        assertTrue("Result should be an instance of Person", jsonResult instanceof Person);
        Person person = (Person) jsonResult;
        // At this point only the instance is created; field values are populated later by the mapper.
        // We only verify that the instance is not null and of the correct type.
        assertNotNull("Created Person instance must be not be null", person);

        // Verify that the JsonObject itself was pushed onto the stack
        @SuppressWarnings("unchecked")
        Deque<JsonObject> stackJson = (Deque<JsonObject>) stackField.get(resolverJson);
        assertEquals("Stack should contain exactly one element after JsonObject handling", 1, stackJson.size());
        JsonObject top = stackJson.peek();
        assertSame("The JsonObject pushed onto the stack must be the same instance passed in", jsonObj, top);
    }
}
