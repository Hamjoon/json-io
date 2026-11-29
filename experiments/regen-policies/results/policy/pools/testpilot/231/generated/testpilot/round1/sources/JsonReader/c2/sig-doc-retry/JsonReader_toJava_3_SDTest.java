package com.cedarsoftware.io;

import com.cedarsoftware.io.TypeReference;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonReader_toJava_3_SDTest {

    /** Simple POJO used for conversion tests */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required by JsonReader
        public Person() {}
    }

    @Test
    public void testToJava() {
        // JsonReader does not have a no‑arg constructor; use the constructor that accepts ReadOptions.
        JsonReader reader = new JsonReader(new ReadOptions());

        // ----- Test conversion of a simple Map to a POJO -----
        Map<String, Object> personMap = new HashMap<>();
        personMap.put("name", "Bob");
        personMap.put("age", 25);

        Object pojoResult = reader.toJava(Person.class, personMap);
        assertTrue("Result should be a Person instance", pojoResult instanceof Person);
        Person person = (Person) pojoResult;
        assertEquals("Bob", person.name);
        assertEquals(25, person.age);

        // ----- Test conversion of a List<Map> to a List<Person> using a generic Type -----
        Map<String, Object> anotherMap = new HashMap<>();
        anotherMap.put("name", "Carol");
        anotherMap.put("age", 40);
        List<Object> rawList = new ArrayList<>();
        rawList.add(anotherMap);

        // Capture the generic type List<Person>
        Type listOfPersonType = new TypeReference<List<Person>>() {}.getType();

        Object listResult = reader.toJava(listOfPersonType, rawList);
        assertTrue("Result should be a List", listResult instanceof List);
        List<?> personList = (List<?>) listResult;
        assertEquals("List should contain exactly one element", 1, personList.size());
        assertTrue("Element should be a Person", personList.get(0) instanceof Person);
        Person personFromList = (Person) personList.get(0);
        assertEquals("Carol", personFromList.name);
        assertEquals(40, personFromList.age);
    }
}
