package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Tests for {@link JsonIo#toObjects(InputStream, ReadOptions, Class)}.
 */
public class JsonIo_toObjects_4_SBDUTest {

    @Test
    public void testToObjects() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare a simple POJO and its JSON representation
        // ------------------------------------------------------------
        Employee original = new Employee("Alice", 42);
        // JsonIo.toJson requires a WriteOptions argument; use the default builder
        WriteOptions defaultWriteOpts = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(original, defaultWriteOpts);
        byte[] jsonBytes = json.getBytes(StandardCharsets.UTF_8);

        // ------------------------------------------------------------
        // 2. Verify normal deserialization with default ReadOptions
        //    (default closeStream = true)
        // ------------------------------------------------------------
        InputStream defaultStream = Mockito.spy(new ByteArrayInputStream(jsonBytes));
        ReadOptions defaultOpts = new ReadOptionsBuilder().build(); // closeStream defaults to true
        Employee fromDefault = JsonIo.toObjects(defaultStream, defaultOpts, Employee.class);
        assertEquals("Deserialized object should equal the original", original, fromDefault);
        // verify that the stream was closed
        Mockito.verify(defaultStream).close();

        // ------------------------------------------------------------
        // 3. Verify that when closeStream(false) is set the stream stays open
        // ------------------------------------------------------------
        InputStream nonClosingStream = Mockito.spy(new ByteArrayInputStream(jsonBytes));
        ReadOptions nonClosingOpts = new ReadOptionsBuilder()
                .closeStream(false)      // explicitly keep the stream open
                .build();
        Employee fromNonClosing = JsonIo.toObjects(nonClosingStream, nonClosingOpts, Employee.class);
        assertEquals("Deserialized object should equal the original even when stream is not closed",
                original, fromNonClosing);
        // verify that close() was NOT called
        Mockito.verify(nonClosingStream, Mockito.never()).close();

        // ------------------------------------------------------------
        // 4. Verify that a null ReadOptions falls back to defaults (closeStream = true)
        // ------------------------------------------------------------
        InputStream nullOptsStream = Mockito.spy(new ByteArrayInputStream(jsonBytes));
        Employee fromNullOpts = JsonIo.toObjects(nullOptsStream, null, Employee.class);
        assertEquals("Deserialized object should equal the original when ReadOptions is null",
                original, fromNullOpts);
        Mockito.verify(nullOptsStream).close();
    }

    // -----------------------------------------------------------------
    // Simple POJO used for the test
    // -----------------------------------------------------------------
    public static class Employee {
        private String name;
        private int id;

        // No‑arg constructor required for JsonIo deserialization
        public Employee() {
        }

        public Employee(String name, int id) {
            this.name = name;
            this.id = id;
        }

        // Getters / Setters (JsonIo uses reflection, but they are nice to have)
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Employee)) return false;
            Employee employee = (Employee) o;
            return id == employee.id && Objects.equals(name, employee.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, id);
        }

        @Override
        public String toString() {
            return "Employee{name='" + name + '\'' + ", id=" + id + '}';
        }
    }
}
