package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RecordFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class RecordFactory_newInstance_1_STest {

    // Simple record used for the test
    public static record TestRecord(String name, int age) {}

    @Test
    public void testNewInstance() {
        // Arrange – create the JSON representation of the record
        JsonObject json = new JsonObject();
        json.put("name", "Alice");
        json.put("age", 30);

        // Resolver is not used by RecordFactory for simple values, mock it anyway
        Resolver resolver = Mockito.mock(Resolver.class);

        // Act – invoke the factory
        RecordFactory factory = new RecordFactory();
        Object result = factory.newInstance(TestRecord.class, json, resolver);

        // Assert – the result should be a TestRecord with the expected field values
        assertTrue("Result should be an instance of TestRecord", result instanceof TestRecord);
        TestRecord record = (TestRecord) result;
        assertThat(record.name(), is("Alice"));
        assertThat(record.age(), is(30));
    }
}
