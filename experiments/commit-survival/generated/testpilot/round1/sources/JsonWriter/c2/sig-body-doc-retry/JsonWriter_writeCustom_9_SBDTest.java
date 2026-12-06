package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonClassWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.Method;
import java.util.IdentityHashMap;

/**
 * Tests the protected {@code JsonWriter#writeCustom(Class<?>, Object, boolean, Writer)} method.
 */
public class JsonWriter_writeCustom_9_SBDTest {

    /** Simple POJO used for the custom‑writer test. */
    public static class MyObj {
        // no fields needed
    }

    @Test
    public void testWriteCustom() throws Exception {
        // ----- arrange ---------------------------------------------------------

        // mock the custom JsonClassWriter that will be returned by WriteOptions
        JsonClassWriter customWriter = Mockito.mock(JsonClassWriter.class);
        Mockito.when(customWriter.hasPrimitiveForm(Mockito.any(JsonWriter.class))).thenReturn(false);
        // when the writer is asked to write the object, output a simple JSON fragment
        Mockito.doAnswer(invocation -> {
            Writer out = invocation.getArgument(2);
            out.write("\"custom\":\"value\"");
            return null;
        }).when(customWriter).write(Mockito.any(), Mockito.anyBoolean(), Mockito.any(Writer.class), Mockito.any(JsonWriter.class));

        // mock WriteOptions to return the custom writer for MyObj.class
        WriteOptions writeOptions = Mockito.mock(WriteOptions.class);
        Mockito.when(writeOptions.isNeverShowingType()).thenReturn(false);
        Mockito.when(writeOptions.getCustomWriter(MyObj.class)).thenReturn(customWriter);

        // create a real JsonWriter (the constructor that accepts a Writer and WriteOptions exists)
        JsonWriter jsonWriter = new JsonWriter(new StringWriter(), writeOptions);

        // initialise the reference map (the constructor does this, but we reset it to be safe)
        java.lang.reflect.Field refField = JsonWriter.class.getDeclaredField("objsReferenced");
        refField.setAccessible(true);
        refField.set(jsonWriter, new IdentityHashMap<>());

        // obtain the protected method via reflection
        Method writeCustom = JsonWriter.class.getDeclaredMethod(
                "writeCustom", Class.class, Object.class, boolean.class, Writer.class);
        writeCustom.setAccessible(true);

        // ----- act -------------------------------------------------------------
        StringWriter output = new StringWriter();
        MyObj instance = new MyObj();
        boolean written = (Boolean) writeCustom.invoke(jsonWriter, MyObj.class, instance, true, output);

        // ----- assert -----------------------------------------------------------
        assertTrue("writeCustom should return true when a custom writer handles the object", written);

        // verify that the custom writer was invoked with the correct showType flag
        Mockito.verify(customWriter, Mockito.times(1))
                .write(Mockito.eq(instance), Mockito.eq(true), Mockito.eq(output), Mockito.eq(jsonWriter));

        // the output should contain the opening/closing braces, the type information and the custom fragment
        String json = output.toString();
        assertThat(json, Matchers.startsWith("{"));
        assertThat(json, Matchers.endsWith("}"));
        // type information is written as "$type":"full.class.Name"
        assertThat(json, Matchers.containsString("\"$type\":\"" + MyObj.class.getName() + "\""));
        assertThat(json, Matchers.containsString("\"custom\":\"value\""));
    }
}
