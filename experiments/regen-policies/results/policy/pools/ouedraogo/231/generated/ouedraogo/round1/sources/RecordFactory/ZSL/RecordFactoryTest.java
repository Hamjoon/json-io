package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link RecordFactory}.
 *
 * These tests verify:
 * <ul>
 *   <li>that {@code newInstance} correctly constructs a Java record from a {@link JsonObject}</li>
 *   <li>that the inner {@code RecordReader} performs the same construction logic</li>
 *   <li>that {@code isObjectFinal} returns {@code true}</li>
 * </ul>
 *
 * The tests use a simple record {@code Person} defined locally.
 */
public class RecordFactoryTest {

    /**
     * Simple Java record used for testing.  Records are available since Java 16,
     * which matches the runtime requirement of {@link RecordFactory}.
     */
    public record Person(String name, int age) {}

    /**
     * Helper that creates a {@link JsonObject} containing the fields of a {@code Person}
     * record.  The {@link JsonObject} is a plain {@link java.util.Map} implementation,
     * therefore {@code put} can be used directly.
     */
    private JsonObject createPersonJson(String name, int age) {
        JsonObject json = new JsonObject();
        json.put("name", name);
        json.put("age", age);
        return json;
    }

    /**
     * Obtains a concrete {@link Resolver} instance from a {@link JsonReader}.  The
     * {@code JsonReader(ReadOptions)} constructor creates an internal resolver that
     * is fully functional for the purposes of these tests.
     */
    private Resolver getResolver() {
        JsonReader reader = new JsonReader(new ReadOptions());
        return reader.getResolver();
    }

    @Test
    public void testNewInstanceCreatesRecord() {
        // Arrange
        RecordFactory factory = new RecordFactory();
        JsonObject json = createPersonJson("Alice", 30);
        Resolver resolver = getResolver();

        // Act
        Object result = factory.newInstance(Person.class, json, resolver);

        // Assert
        assertNotNull("Factory should return a non‑null object", result);
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person person = (Person) result;
        assertEquals("Name should be set from JSON", "Alice", person.name());
        assertEquals("Age should be set from JSON", 30, person.age());
    }

    @Test
    public void testRecordReaderReadCreatesRecord() throws Exception {
        // Arrange
        RecordFactory.RecordReader reader = new RecordFactory.RecordReader();
        JsonObject json = createPersonJson("Bob", 45);
        Resolver resolver = getResolver();

        // The RecordReader expects the JsonObject to know its target type via the
        // (package‑private) rawType field.  We set it via reflection.
        Field rawTypeField = JsonObject.class.getDeclaredField("rawType");
        rawTypeField.setAccessible(true);
        rawTypeField.set(json, Person.class);

        // Act
        Object result = reader.read(json, resolver);

        // Assert
        assertNotNull("RecordReader should return a non‑null object", result);
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person person = (Person) result;
        assertEquals("Name should be set from JSON", "Bob", person.name());
        assertEquals("Age should be set from JSON", 45, person.age());
    }

    @Test
    public void testIsObjectFinalReturnsTrue() {
        // Arrange
        RecordFactory factory = new RecordFactory();

        // Act
        boolean finalFlag = factory.isObjectFinal();

        // Assert
        assertTrue("RecordFactory.isObjectFinal() must return true", finalFlag);
    }
}
