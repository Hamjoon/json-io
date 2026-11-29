package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonWriter;
import com.cedarsoftware.util.io.WriteOptions;
import com.cedarsoftware.util.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests that {@link WriteOptionsBuilder#addPermanentWriter(Class, JsonWriter.JsonClassWriter)}
 * registers a writer that is subsequently used by {@link JsonWriter#objectToJson(Object)}.
 */
public class WriteOptionsBuilder_addPermanentWriter_7_SDTest {

    /** Simple POJO used for the test. */
    public static class TestClass {
        public int x;
        public TestClass(int x) { this.x = x; }
    }

    @Test
    public void testAddPermanentWriter() {
        // Arrange – create an instance to be serialized
        TestClass instance = new TestClass(42);

        // Act – add a permanent writer that emits a known JSON fragment
        WriteOptionsBuilder.addPermanentWriter(TestClass.class,
                new JsonWriter.JsonClassWriter() {
                    @Override
                    public void write(Object obj, JsonWriter writer, WriteOptions options) {
                        TestClass tc = (TestClass) obj;
                        // Write a custom JSON representation (no type metadata)
                        writer.write("{\"custom\":true,\"value\":" + tc.x + "}");
                    }
                });

        // Serialize the instance using the default JsonWriter
        String json = JsonWriter.objectToJson(instance);

        // Assert – the custom writer was used (the JSON contains the custom fields)
        assertThat(json, Matchers.containsString("\"custom\":true"));
        assertThat(json, Matchers.containsString("\"value\":42"));
        // The output should not contain the default field name "x" (ensuring the custom writer replaced it)
        assertThat(json, Matchers.not(Matchers.containsString("\"x\":")));
    }
}
