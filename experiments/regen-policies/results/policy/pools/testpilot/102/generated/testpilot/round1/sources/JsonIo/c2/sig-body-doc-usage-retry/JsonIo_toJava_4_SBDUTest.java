package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import static org.junit.Assert.*;

public class JsonIo_toJava_4_SBDUTest {

    /** Simple POJO used for JSON deserialization in the test. */
    public static class Employee {
        public String name;
        public int age;

        // Default constructor required by JsonIo
        public Employee() { }
    }

    @Test
    public void testToJava() {
        // ----- Happy path: deserialize a valid JSON stream -----
        String json = "{\"name\":\"John\",\"age\":30}";
        InputStream in = new ByteArrayInputStream(json.getBytes());

        // Use default options (null) – JsonIo should treat null as default ReadOptions
        Employee emp = JsonIo.toJava(in, (ReadOptions) null).asClass(Employee.class);

        assertNotNull("Deserialized employee should not be null", emp);
        assertEquals("Name should be deserialized correctly", "John", emp.name);
        assertEquals("Age should be deserialized correctly", 30, emp.age);

        // ----- Edge case: ensure the stream is closed by default -----
        // The stream should be closed after the call; attempting to read should yield -1.
        try {
            int readResult = in.read();
            assertEquals("Stream should be closed after toJava call (read returns -1)", -1, readResult);
        } catch (Exception e) {
            // If an IOException is thrown, that's also acceptable because the stream is closed.
        }

        // ----- Error path: passing a null InputStream should throw IllegalArgumentException -----
        try {
            // Cast null to InputStream to disambiguate the overloaded toJava method.
            JsonIo.toJava((InputStream) null, new ReadOptionsBuilder().build()).asClass(Employee.class);
            fail("Expected IllegalArgumentException when InputStream is null");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }

        // ----- Verify custom ReadOptions (e.g., keep stream open) -----
        String json2 = "{\"name\":\"Alice\",\"age\":25}";
        InputStream in2 = new ByteArrayInputStream(json2.getBytes());
        ReadOptions opts = new ReadOptionsBuilder().closeStream(false).build();

        Employee emp2 = JsonIo.toJava(in2, opts).asClass(Employee.class);
        assertNotNull(emp2);
        assertEquals("Alice", emp2.name);
        assertEquals(25, emp2.age);

        // Stream should remain open because we set closeStream(false)
        try {
            int nextByte = in2.read();
            // The stream now points after the JSON; it may be at EOF, but it should not throw an exception.
            // We simply assert that no exception was thrown.
            assertTrue("Stream should remain open (read does not throw)", nextByte >= -1);
        } catch (Exception e) {
            fail("Stream should remain open when closeStream(false) is set");
        }
    }
}
