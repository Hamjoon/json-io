package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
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
        // 1) Build a JsonReader instance – the constructor needs a Reader, but
        //    the actual JSON content is irrelevant because we will stub the
        //    internal resolver to return a known object.
        // --------------------------------------------------------------------
        JsonReader reader = new JsonReader(new StringReader("{}"));

        // --------------------------------------------------------------------
        // 2) Create a mock for the internal resolver.  The concrete type of the
        //    resolver field is JsonReaderResolver (package‑private).  Mockito can
        //    mock it because it is an interface/abstract class.
        // --------------------------------------------------------------------
        Object mockResolver = Mockito.mock(
                Class.forName("com.cedarsoftware.io.JsonReaderResolver")
        );

        // --------------------------------------------------------------------
        // 3) Stub the resolver so that when its toJavaObjects(...) method is
        //    invoked it returns a freshly created Person instance.
        // --------------------------------------------------------------------
        Method resolverMethod = mockResolver.getClass()
                .getMethod("toJavaObjects", JsonObject.class, Class.class);
        Mockito.when(resolverMethod.invoke(
                Mockito.eq(mockResolver),
                Mockito.any(JsonObject.class),
                Mockito.eq(Person.class)))
                .thenReturn(new Person("Mocked", 42));

        // --------------------------------------------------------------------
        // 4) Replace the private 'resolver' field inside JsonReader with the mock.
        // --------------------------------------------------------------------
        Field resolverField = JsonReader.class.getDeclaredField("resolver");
        resolverField.setAccessible(true);
        resolverField.set(reader, mockResolver);

        // --------------------------------------------------------------------
        // 5) Prepare a JsonObject that will be passed to the protected method.
        // --------------------------------------------------------------------
        JsonObject root = new JsonObject();
        // (the content of the JsonObject is irrelevant for this test)
        root.put("ignored", "value");

        // --------------------------------------------------------------------
        // 6) Obtain a reference to the protected toJavaObjects(...) method and
        //    make it accessible.
        // --------------------------------------------------------------------
        Method toJavaObjects = JsonReader.class.getDeclaredMethod(
                "toJavaObjects", JsonObject.class, Class.class);
        toJavaObjects.setAccessible(true);

        // --------------------------------------------------------------------
        // 7) Invoke the method with an explicit target class (Person.class) and
        //    verify that the returned object is the one supplied by the mock.
        // --------------------------------------------------------------------
        Object result = toJavaObjects.invoke(reader, root, Person.class);
        assertTrue("Result should be a Person", result instanceof Person);
        Person p = (Person) result;
        assertEquals("Mocked", p.name);
        assertEquals(42, p.age);

        // --------------------------------------------------------------------
        // 8) Now test the null‑root case: when the supplied Class argument is
        //    null the method should obtain the type from root.getJavaType().
        //    We set that type via reflection (the JsonObject API provides a
        //    setJavaType(Class<?>) method).
        // --------------------------------------------------------------------
        Method setJavaType = JsonObject.class.getMethod("setJavaType", Class.class);
        setJavaType.invoke(root, Person.class);

        // Stub the resolver for the second call (same mock, same behaviour).
        // No extra stubbing needed because the mock already returns a Person
        // for any Class argument that equals Person.class.

        Object result2 = toJavaObjects.invoke(reader, root, null);
        assertTrue("Result should be a Person when root class is null", result2 instanceof Person);
        Person p2 = (Person) result2;
        assertEquals("Mocked", p2.name);
        assertEquals(42, p2.age);
    }
}
