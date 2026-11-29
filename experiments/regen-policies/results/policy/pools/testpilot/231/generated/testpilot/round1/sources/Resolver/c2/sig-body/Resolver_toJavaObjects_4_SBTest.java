package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class Resolver_toJavaObjects_4_SBTest {

    // Simple POJO used for the test
    public static class Person {
        public String name;
        public int age;
    }

    @Test
    public void testToJavaObjects() {
        // -----------------------------------------------------------------
        // 1. Verify that a null JsonObject returns null (the early‑exit case)
        // -----------------------------------------------------------------
        Resolver nullResolver = new Resolver();
        assertNull("toJavaObjects(null, ...) should return null", nullResolver.toJavaObjects(null, Person.class));

        // -----------------------------------------------------------------
        // 2. Verify normal conversion path using a mocked JsonObject.
        // -----------------------------------------------------------------
        // Mock a JsonObject that mimics the state expected by Resolver#toJavaObjects
        JsonObject mockObj = Mockito.mock(JsonObject.class);

        // The object is not a reference and not finished yet
        Mockito.when(mockObj.isReference()).thenReturn(false);
        Mockito.when(mockObj.isFinished()).thenReturn(false);

        // No explicit type set on the JsonObject – Resolver should set it to the supplied root type
        Mockito.when(mockObj.getType()).thenReturn(null);
        // setType is a void method – we just let it be called without side‑effects
        Mockito.doNothing().when(mockObj).setType(Mockito.any(Type.class));

        // No target object already created
        Mockito.when(mockObj.getTarget()).thenReturn(null);

        // Create a Resolver that overrides the protected hooks so we can control the outcome
        Resolver testResolver = new Resolver() {
            @Override
            protected Object createInstance(JsonObject rootObj) {
                // Simulate creating a fresh Person instance
                return new Person();
            }

            @Override
            protected Object traverseJsonObject(JsonObject rootObj) {
                // Simulate the traversal that would normally populate fields.
                // Here we simply return a fully populated Person.
                Person p = new Person();
                p.name = "Alice";
                p.age = 30;
                return p;
            }
        };

        // Execute the method under test
        Person result = testResolver.toJavaObjects(mockObj, Person.class);

        // Verify that the returned object is the one we fabricated in traverseJsonObject
        assertNotNull("Result should not be null", result);
        assertEquals("Name should be populated by traverseJsonObject", "Alice", result.name);
        assertEquals("Age should be populated by traverseJsonObject", 30, result.age);

        // Verify that Resolver attempted to set the type on the JsonObject
        Mockito.verify(mockObj).setType(Mockito.eq(Person.class));
    }
}
