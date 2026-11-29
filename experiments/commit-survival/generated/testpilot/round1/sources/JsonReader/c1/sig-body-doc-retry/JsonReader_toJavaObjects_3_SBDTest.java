package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.StringReader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class JsonReader_toJavaObjects_3_SBDTest {

    /** Simple POJO used for the deserialization test. */
    public static class Person {
        public String name;
        public int age;

        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToJavaObjects() throws Exception {
        // --------------------------------------------------------------------
        // 1) Build a JsonReader instance – the constructor now expects a
        //    ReadOptions object (the JSON content itself is irrelevant because
        //    we will stub the internal resolver to return a known object).
        // --------------------------------------------------------------------
        JsonReader reader = new JsonReader(new ReadOptions());

        // --------------------------------------------------------------------
        // 2) Create a mock for the internal resolver. The concrete type of the
        //    resolver field is package‑private (JsonReaderResolver).  Because we
        //    cannot refer to the type directly, we load it reflectively and
        //    create a mock that answers the toJavaObjects(...) method with a
        //    Person instance.
        // --------------------------------------------------------------------
        Class<?> resolverClass = Class.forName("com.cedarsoftware.io.JsonReaderResolver");
        Object mockResolver = Mockito.mock(resolverClass, invocation -> {
            if ("toJavaObjects".equals(invocation.getMethod().getName())) {
                // The resolver method signature is: toJavaObjects(JsonObject, Class)
                // Return a fresh Person for any such call.
                return new Person("Mocked", 42);
            }
            // Default behaviour for any other method.
            return Mockito.RETURNS_DEFAULTS.answer(invocation);
        });

        // --------------------------------------------------------------------
        // 3) Replace the private 'resolver' field inside JsonReader with the mock.
        // --------------------------------------------------------------------
        Field resolverField = JsonReader.class.getDeclaredField("resolver");
        resolverField.setAccessible(true);
        resolverField.set(reader, mockResolver);

        // --------------------------------------------------------------------
        // 4) Prepare a JsonObject that will be passed to the protected method.
        // --------------------------------------------------------------------
        JsonObject root = new JsonObject();
        root.put("ignored", "value");   // content does not matter for this test

        // --------------------------------------------------------------------
        // 5) Obtain a reference to the protected toJavaObjects(...) method and
        //    make it accessible.
        // --------------------------------------------------------------------
        Method toJavaObjects = JsonReader.class.getDeclaredMethod(
                "toJavaObjects", JsonObject.class, Class.class);
        toJavaObjects.setAccessible(true);

        // --------------------------------------------------------------------
        // 6) Invoke the method with an explicit target class (Person.class) and
        //    verify that the returned object is the one supplied by the mock.
        // --------------------------------------------------------------------
        Object result = toJavaObjects.invoke(reader, root, Person.class);
        assertTrue("Result should be a Person", result instanceof Person);
        Person p = (Person) result;
        assertEquals("Mocked", p.name);
        assertEquals(42, p.age);

        // --------------------------------------------------------------------
        // 7) Now test the null‑root case: when the supplied Class argument is
        //    null the method should obtain the type from root.getJavaType().
        //    We set that type via reflection (the JsonObject API provides a
        //    setJavaType(Class<?>) method).
        // --------------------------------------------------------------------
        Method setJavaType = JsonObject.class.getMethod("setJavaType", Class.class);
        setJavaType.invoke(root, Person.class);

        Object result2 = toJavaObjects.invoke(reader, root, null);
        assertTrue("Result should be a Person when root class is null", result2 instanceof Person);
        Person p2 = (Person) result2;
        assertEquals("Mocked", p2.name);
        assertEquals(42, p2.age);
    }
}
