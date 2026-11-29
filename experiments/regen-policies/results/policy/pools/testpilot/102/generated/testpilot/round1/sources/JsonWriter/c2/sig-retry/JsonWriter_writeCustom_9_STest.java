package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.util.Collections;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonWriter_writeCustom_9_STest {

    /**
     * Verify that {@link JsonWriter#writeCustom(Class, Object, boolean, java.io.Writer)}
     * correctly handles objects that extend {@link JsonValue}. The method should
     * invoke {@code toJson()} on the object, write the returned value as JSON and
     * return {@code true} to indicate that custom handling was performed.
     */
    @Test
    public void testWriteCustom() throws IOException {
        // ----- arrange -------------------------------------------------------
        // a simple JsonValue subclass that returns a map {"x":"y"}
        class MyJsonValue extends JsonValue {
            @Override
            public Object toJson() {
                return Collections.singletonMap("x", "y");
            }
        }

        MyJsonValue value = new MyJsonValue();

        // expose the protected writeCustom method via a subclass
        class TestWriter extends JsonWriter {
            TestWriter() {
                // JsonWriter does not have a no‑arg constructor; use a dummy OutputStream.
                super(new ByteArrayOutputStream());
            }

            boolean callWriteCustom(Class<?> clazz, Object o, boolean showType, StringWriter out) throws IOException {
                return super.writeCustom(clazz, o, showType, out);
            }
        }

        TestWriter writer = new TestWriter();
        StringWriter out = new StringWriter();

        // ----- act -----------------------------------------------------------
        boolean handled = writer.callWriteCustom(MyJsonValue.class, value, false, out);

        // ----- assert --------------------------------------------------------
        assertTrue("writeCustom should report that it handled the object", handled);
        String json = out.toString();

        // The JSON should contain the key/value pair from the map and no type metadata
        assertThat(json, allOf(
                containsString("\"x\""),
                containsString("\"y\""),
                not(containsString("@type"))
        ));

        // For a deterministic check, compare with the exact expected JSON string
        assertEquals("{\"x\":\"y\"}", json);
    }
}
