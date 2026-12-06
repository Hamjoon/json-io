package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Test class for {@link JsonIo#toJava(InputStream, ReadOptions)}.
 * <p>
 * The original test failed because:
 * <ul>
 *   <li>{@code ReadOptions} is abstract and cannot be instantiated directly.</li>
 *   <li>Calling {@code JsonIo.toJava(null, options)} is ambiguous – the compiler cannot decide
 *       whether the {@code InputStream} or {@code JsonObject} overload should be used.</li>
 * </ul>
 * This version fixes both problems:
 * <ul>
 *   <li>Uses {@link ReadOptions#defaults()} to obtain a concrete instance.</li>
 *   <li>Casts the {@code null} argument to {@code InputStream} to disambiguate the overload.</li>
 * </ul>
 */
public class JsonIo_toJava_4_SBDTest {

    /** Simple POJO used for JSON deserialization in the test. */
    public static class Person {
        public String name;
        public int age;

        // JsonIo requires a no‑arg constructor.
        public Person() {
        }
    }

    @Test
    public void testToJava() throws Exception {
        // ----- Happy path: deserialize a valid JSON document -----
        String json = "{\"name\":\"Alice\",\"age\":30}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Use the default read options (ReadOptions is abstract, obtain an instance via defaults()).
        ReadOptions options = ReadOptions.defaults();

        Person person = JsonIo.toJava(in, options).asClass(Person.class);
        assertNotNull("Deserialized object should not be null", person);
        assertEquals("Name field should be deserialized correctly", "Alice", person.name);
        assertEquals("Age field should be deserialized correctly", 30, person.age);

        // ----- Error case: passing a null InputStream should throw IllegalArgumentException -----
        try {
            // Cast null to InputStream to select the correct overload.
            JsonIo.toJava((InputStream) null, options);
            fail("Expected IllegalArgumentException when InputStream is null");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }
    }
}
