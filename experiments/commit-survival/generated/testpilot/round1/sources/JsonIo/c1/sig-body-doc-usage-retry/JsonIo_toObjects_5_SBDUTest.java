package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonIo_toObjects_5_SBDUTest {

    /** Simple POJO used for the test */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Person() { }
    }

    @Test
    public void testToObjects() {
        // -------------------------------------------------
        // 1. Build a JsonObject that mimics the structure
        //    produced by JsonIo when it parses a Person.
        // -------------------------------------------------
        JsonObject json = new JsonObject();
        // The type field tells JsonIo which class to instantiate.
        json.put(JsonObject.TYPE, Person.class.getName());
        json.put("name", "Alice");
        json.put("age", 30);

        // -------------------------------------------------
        // 2. Call the overload that receives a JsonObject,
        //    passing a null ReadOptions (defaults are used).
        // -------------------------------------------------
        Person fromNullOptions = JsonIo.toObjects(json, null, Person.class);
        assertNotNull("Result should not be null when using default options", fromNullOptions);
        assertThat(fromNullOptions.name, is("Alice"));
        assertThat(fromNullOptions.age, is(30));

        // -------------------------------------------------
        // 3. Call the same overload with a ReadOptions that
        //    initially requests JSON objects (i.e. not Java
        //    objects).  The method under test must convert the
        //    options so that Java objects are still returned.
        // -------------------------------------------------
        ReadOptions readOptions = new ReadOptionsBuilder()
                .returnAsJsonObjects(true)   // start with the “JSON‑objects‑only” mode
                .build();

        Person fromAdjustedOptions = JsonIo.toObjects(json, readOptions, Person.class);
        assertNotNull("Result should not be null after option adjustment", fromAdjustedOptions);
        assertThat(fromAdjustedOptions.name, is("Alice"));
        assertThat(fromAdjustedOptions.age, is(30));

        // -------------------------------------------------
        // 4. Verify that the returned instances are of the
        //    expected type (not a generic Map or JsonObject).
        // -------------------------------------------------
        assertTrue("Returned instance must be a Person", fromNullOptions instanceof Person);
        assertTrue("Returned instance must be a Person", fromAdjustedOptions instanceof Person);
    }
}
