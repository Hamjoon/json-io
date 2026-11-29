package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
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

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentNonRef(Class)}.
 */
public class WriteOptionsBuilder_addPermanentNonRef_5_SDTest {

    /** Simple immutable class used for the test. */
    public static class MyClass {
        public final int value;
        public MyClass(int value) { this.value = value; }
    }

    @Test
    public void testAddPermanentNonRef() {
        // Create two references to the same instance.
        MyClass shared = new MyClass(42);
        Object[] data = new Object[] { shared, shared };

        // Serialize without the permanent‑non‑ref option – we should see an @id/@ref pair.
        WriteOptions defaultOpts = new WriteOptionsBuilder().build();
        String defaultJson = JsonWriter.objectToJson(data, defaultOpts);
        assertThat("Default serialization should contain reference metadata", defaultJson,
                Matchers.containsString("@id"));
        assertThat("Default serialization should contain reference metadata", defaultJson,
                Matchers.containsString("@ref"));

        // Serialize with the permanent‑non‑ref option – the same class must never be given an @id/@ref.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addPermanentNonRef(MyClass.class);
        WriteOptions nonRefOpts = builder.build();
        String nonRefJson = JsonWriter.objectToJson(data, nonRefOpts);
        assertThat("Serialization with permanent non‑ref must NOT contain @id", nonRefJson,
                Matchers.not(Matchers.containsString("@id")));
        assertThat("Serialization with permanent non‑ref must NOT contain @ref", nonRefJson,
                Matchers.not(Matchers.containsString("@ref")));

        // Additionally verify that the JSON still contains the actual data for the objects.
        // The output should be an array with two identical object literals.
        assertThat("JSON should contain the field value", nonRefJson,
                Matchers.containsString("\"value\":42"));
    }
}
