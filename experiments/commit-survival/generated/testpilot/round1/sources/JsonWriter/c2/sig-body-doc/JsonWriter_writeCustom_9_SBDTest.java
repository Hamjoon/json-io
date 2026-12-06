package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.Field;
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

        // create a JsonWriter spy that calls real methods but allows us to stub helpers
        JsonWriter jsonWriter = Mockito.mock(JsonWriter.class, Mockito.CALLS_REAL_METHODS);

        // inject the mocked WriteOptions and initialise the reference map
        Field optsField = JsonWriter.class.getDeclaredField("writeOptions");
        optsField.setAccessible(true);
        optsField.set(jsonWriter, writeOptions);

        Field refField = JsonWriter.class.getDeclaredField("objsReferenced");
        refField.setAccessible(true);
        refField.set(jsonWriter, new IdentityHashMap<>());

        // stub helper methods that are not the focus of this test
        Mockito.doReturn(false).when(jsonWriter).writeOptionalReference(Mockito.any());
        Mockito.doNothing().when(jsonWriter).writeId(Mockito.anyInt());
        Mockito.doNothing().when(jsonWriter).writeType(Mockito.anyString(), Mockito.any(Writer.class));
        Mockito.doNothing().when(jsonWriter).tabIn();
        Mockito.doNothing().when(jsonWriter).tabOut();
        Mockito.doNothing().when(jsonWriter).newLine();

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

        // verify that type information was requested (writeType should be called)
        Mockito.verify(jsonWriter, Mockito.times(1))
                .writeType(Mockito.eq(MyObj.class.getName()), Mockito.eq(output));

        // the output should contain the opening/closing braces and the custom fragment
        String json = output.toString();
        assertThat(json, Matchers.startsWith("{"));
        assertThat(json, Matchers.endsWith("}"));
        assertThat(json, Matchers.containsString("\"custom\":\"value\""));
    }
}
