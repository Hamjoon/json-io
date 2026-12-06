package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JavaObjectBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SBTest {

    /** Simple POJO used for the test */
    public static class Person {
        public String name;
        public int age;

        // default constructor required by JsonIo
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToJava() {
        // Build a JsonObject that represents a Person instance.
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("@type", Person.class.getName()); // tell JsonIo the target type
        jsonObject.put("name", "Alice");
        jsonObject.put("age", 30);

        // Use default read options – they are sufficient for this simple case.
        ReadOptions readOptions = new ReadOptionsBuilder().build();

        // Convert the JsonObject into a JavaObjectBuilder.
        JavaObjectBuilder builder = JsonIo.toJava(jsonObject, readOptions);
        assertNotNull("JavaObjectBuilder should not be null", builder);

        // Build the actual Java object and verify its contents.
        Object result = builder.build();
        assertTrue("Result should be an instance of Person", result instanceof Person);

        Person person = (Person) result;
        assertEquals("Alice", person.name);
        assertEquals(30, person.age);
    }
}
