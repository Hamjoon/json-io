package com.cedarsoftware.io;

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
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentWriter(Class, JsonWriter.JsonClassWriter)}.
 */
public class WriteOptionsBuilder_addPermanentWriter_6_SDTest {

    /** Simple POJO used for the test. */
    public static class MyClass {
        public String value = "original";
    }

    /** Sub‑class to verify that the writer is selected via {@code isAssignableFrom}. */
    public static class SubMyClass extends MyClass { }

    @Test
    public void testAddPermanentWriter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a custom writer that produces a deterministic JSON fragment.
        // -----------------------------------------------------------------
        JsonWriter.JsonClassWriter customWriter = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(JsonWriter jsonWriter, Object obj, Appendable output) throws IOException {
                // we deliberately ignore the object's state – we just emit a known token
                output.append("{\"customWriter\":true}");
            }
        };

        // -----------------------------------------------------------------
        // 2. Register the writer permanently for MyClass.
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentWriter(MyClass.class, customWriter);

        // -----------------------------------------------------------------
        // 3. Serialize an instance of MyClass and verify that the custom writer
        //    was used (i.e. the output contains the marker we emitted).
        // -----------------------------------------------------------------
        MyClass instance = new MyClass();
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.withoutDefaults();
        String json = JsonWriter.objectToJson(instance, builder.build());

        assertThat("Custom writer should be used for MyClass",
                json, Matchers.containsString("\"customWriter\":true"));
        // The default field 'value' must not appear because the custom writer
        // completely overrides the normal serialization.
        assertThat("Default field should be omitted when custom writer is active",
                json, Matchers.not(Matchers.containsString("original")));

        // -----------------------------------------------------------------
        // 4. Verify that a subclass also triggers the same writer (isAssignableFrom).
        // -----------------------------------------------------------------
        SubMyClass subInstance = new SubMyClass();
        WriteOptionsBuilder subBuilder = new WriteOptionsBuilder();
        subBuilder.withoutDefaults();
        String subJson = JsonWriter.objectToJson(subInstance, subBuilder.build());

        assertThat("Custom writer should be used for subclasses of MyClass",
                subJson, Matchers.containsString("\"customWriter\":true"));
        assertThat("Default field should be omitted for subclass as also",
                subJson, Matchers.not(Matchers.containsString("original")));

        // -----------------------------------------------------------------
        // 5. Clean up: remove the permanent writer so that other tests are not
        //    polluted.  The internal map is private static; we reach it via reflection.
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("permanentWriters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> map =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) mapField.get(null);
        map.remove(MyClass.class);
    }
}
