package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toJava_5_SBUTest {

    /** Simple POJO used for the test */
    public static class Person {
        public String name;
        public int age;

        // default constructor required by JsonIo
        public Person() {}
    }

    @Test
    public void testToJava() {
        // JSON representing a Person instance
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Build read options that request the raw JsonObject representation
        ReadOptions readOptions = new ReadOptionsBuilder()
                .returnJsonObject(true)   // ask JsonIo to give us a JsonObject instead of a deserialized POJO
                .build();

        // Parse the JSON string into a JsonObject using JsonIo.read with the above option
        Object parsed = JsonIo.read(json, readOptions);
        assertTrue("Parsed result should be a JsonObject", parsed instanceof JsonObject);
        JsonObject jsonObject = (JsonObject) parsed;

        // Build default read options for the conversion (no special features)
        ReadOptions conversionOptions = new ReadOptionsBuilder().build();

        // Convert the JsonObject back to a Java object using the method under test
        Person person = JsonIo.toJava(jsonObject, conversionOptions).asClass(Person.class);

        // Verify that the resulting Person instance has the expected state
        assertNotNull("Resulting Person should not be null", person);
        assertEquals("Alice", person.name);
        assertEquals(30, person.age);
    }
}
