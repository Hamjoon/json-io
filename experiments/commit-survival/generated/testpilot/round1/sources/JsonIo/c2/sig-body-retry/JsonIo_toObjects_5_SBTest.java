package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_5_SBTest {

    /** Simple POJO used for the test */
    public static class Person {
        public String name;
        public int age;

        // default constructor required for JsonIo
        public Person() { }
    }

    @Test
    public void testToObjects() {
        // JSON representation of a Person
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // -----------------------------------------------------------------
        // Parse the JSON string into a JsonObject (the intermediate representation)
        // using ReadOptions that request JSON objects.
        // -----------------------------------------------------------------
        ReadOptions jsonReadOptions = new ReadOptionsBuilder()
                .returnAsJsonObjects(true)   // ask for JsonObjects
                .build();

        JsonObject jsonObject = (JsonObject) JsonIo.fromJson(json, jsonReadOptions);
        assertNotNull("JsonObject should not be null after parsing", jsonObject);

        // -----------------------------------------------------------------
        // 1) Call toObjects with a null ReadOptions – the method must replace it
        //    with the default options that return Java objects.
        // -----------------------------------------------------------------
        Person p1 = JsonIo.toObjects(jsonObject, null, Person.class);
        assertNotNull("Resulting Person should not be null when readOptions is null", p1);
        assertEquals("Alice", p1.name);
        assertEquals(30, p1.age);

        // -----------------------------------------------------------------
        // 2) Call toObjects with a ReadOptions that explicitly requests JSON
        //    objects. The implementation should override this and still return
        //    a Java object (Person) because it forces returnAsJavaObjects().
        // -----------------------------------------------------------------
        ReadOptions jsonReturnOptions = new ReadOptionsBuilder()
                .returnAsJsonObjects(true)   // ask for JsonObjects (will be overridden)
                .build();

        Person p2 = JsonIo.toObjects(jsonObject, jsonReturnOptions, Person.class);
        assertNotNull("Resulting Person should not be null when readOptions requests JSON objects", p2);
        assertEquals("Alice", p2.name);
        assertEquals(30, p2.age);
    }
}
