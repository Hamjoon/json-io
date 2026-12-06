package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Tests for {@link JsonReader#readObject(java.lang.reflect.Type)}.
 */
public class JsonReader_readObject_2_SDTest {

    /** Simple POJO used for deserialization tests. */
    public static class Person {
        public String name;
        public int age;
    }

    @Test
    public void testReadObject() {
        // ----- Test deserialization of a concrete POJO -----------------
        String jsonPerson = "{\"name\":\"Bob\",\"age\":25}";

        // Build ReadOptions that contain the JSON source
        ReadOptions personOptions = ReadOptions.builder()
                                                .withJson(jsonPerson)
                                                .build();

        JsonReader personReader = new JsonReader(personOptions);
        Person person = personReader.readObject(Person.class);
        assertNotNull("Deserialized person should not be null", person);
        assertEquals("Bob", person.name);
        assertEquals(25, person.age);

        // ----- Test deserialization of a JSON array into a List ---------
        String jsonArray = "[\"x\",\"y\",\"z\"]";

        ReadOptions listOptions = ReadOptions.builder()
                                             .withJson(jsonArray)
                                             .build();

        JsonReader listReader = new JsonReader(listOptions);
        @SuppressWarnings("unchecked")
        List<String> list = listReader.readObject(List.class);
        assertNotNull("Deserialized list should not be null", list);
        assertThat("List contents should match JSON array", list, Matchers.contains("x", "y", "z"));
    }
}
