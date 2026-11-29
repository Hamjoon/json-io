package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toJson_1_SBUTest {

    // Simple POJO used for serialization tests
    public static class Person {
        public String name;
        public long id;

        public Person(String name, long id) {
            this.name = name;
            this.id = id;
        }
    }

    @Test
    public void testToJson() {
        // Arrange – create a test object
        Person p = new Person("Alice", 1234567890123L);

        // Act – serialize with pretty‑print and long‑as‑string options
        WriteOptions prettyOptions = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .build();
        String prettyJson = JsonIo.toJson(p, prettyOptions);

        // Assert – pretty JSON should contain line breaks and the long value quoted as a string
        assertTrue("Pretty JSON should contain line breaks", prettyJson.contains("\n"));
        assertTrue("Long value should be quoted as a string", prettyJson.contains("\"id\":\"1234567890123\""));
        assertTrue("Name field should be present", prettyJson.contains("\"name\":\"Alice\""));

        // Act – serialize without pretty‑print (compact) but still with long‑as‑string
        WriteOptions compactOptions = new WriteOptionsBuilder()
                .prettyPrint(false)
                .writeLongsAsStrings(true)
                .build();
        String compactJson = JsonIo.toJson(p, compactOptions);

        // Assert – compact JSON should be a single line and still quote the long value
        assertFalse("Compact JSON should not contain line breaks", compactJson.contains("\n"));
        assertTrue("Compact JSON should contain quoted long value", compactJson.contains("\"id\":\"1234567890123\""));
        assertTrue("Compact JSON should contain name field", compactJson.contains("\"name\":\"Alice\""));
    }
}
