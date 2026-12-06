package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the RecordFactory#newInstance method.
 */
public class RecordFactory_newInstance_1_SBTest {

    // Simple record used for the test – Java 16+ feature
    public static record MyRecord(int x, String y) {}

    @Test
    public void testNewInstance() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock a JsonObject that pretends to contain the record fields.
        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObj.size()).thenReturn(2);
        Mockito.when(jsonObj.get("x")).thenReturn(5);
        Mockito.when(jsonObj.get("y")).thenReturn("hello");

        // Mock a Resolver that never resolves to a target (returns false).
        Resolver resolver = Mockito.mock(Resolver.class);
        Mockito.when(resolver.valueToTarget(Mockito.any(JsonObject.class))).thenReturn(false);

        // The factory under test.
        RecordFactory factory = new RecordFactory();

        // Act ----------------------------------------------------------------
        Object result = factory.newInstance(MyRecord.class, jsonObj, resolver);

        // Assert -------------------------------------------------------------
        assertTrue("Result should be an instance of MyRecord", result instanceof MyRecord);
        MyRecord record = (MyRecord) result;
        assertEquals("Field x should be deserialized correctly", 5, record.x());
        assertEquals("Field y should be deserialized correctly", "hello", record.y());
    }
}
