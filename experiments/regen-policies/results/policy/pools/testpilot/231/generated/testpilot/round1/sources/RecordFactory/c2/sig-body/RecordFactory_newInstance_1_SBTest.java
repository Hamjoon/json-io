package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class RecordFactory_newInstance_1_SBTest {

    // Simple record used for the test (requires Java 16+)
    public static record Person(String name, int age) { }

    @Test
    public void testNewInstance() {
        // Arrange ------------------------------------------------------------
        // Build a JsonObject that mimics the JSON representation of a Person record
        JsonObject json = new JsonObject();
        json.put("name", "Alice");
        json.put("age", 30);

        // Mock a Resolver that never resolves a value to a target (returns false)
        Resolver resolver = Mockito.mock(Resolver.class);
        Mockito.when(resolver.valueToTarget(Mockito.any(JsonObject.class))).thenReturn(false);

        RecordFactory factory = new RecordFactory();

        // Act ----------------------------------------------------------------
        Object result = factory.newInstance(Person.class, json, resolver);

        // Assert -------------------------------------------------------------
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be an instance of Person", result instanceof Person);

        Person person = (Person) result;
        assertEquals("Name field should be deserialized correctly", "Alice", person.name());
        assertEquals("Age field should be deserialized correctly", 30, person.age());
    }
}
