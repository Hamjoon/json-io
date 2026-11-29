package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class RecordFactory_newInstance_1_STest {

    // Simple record used for the test
    public static record TestRecord(String name, int age) {}

    @Test
    public void testNewInstance() {
        // Arrange
        RecordFactory factory = new RecordFactory();

        JsonObject json = new JsonObject();
        json.put("name", "Bob");
        json.put("age", 25);

        Resolver resolver = Mockito.mock(Resolver.class);

        // Act
        Object result = factory.newInstance(TestRecord.class, json, resolver);

        // Assert
        assertTrue("Result should be an instance of TestRecord", result instanceof TestRecord);
        TestRecord record = (TestRecord) result;
        assertEquals("Bob", record.name());
        assertEquals(25, record.age());
    }
}
