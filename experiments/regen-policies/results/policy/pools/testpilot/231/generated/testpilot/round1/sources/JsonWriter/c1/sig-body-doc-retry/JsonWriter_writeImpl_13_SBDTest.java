package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonWriter_writeImpl_13_SBDTest {

    /** Simple POJO used to verify that type information is emitted when requested. */
    public static class TestObj {
        public int x = 5;
    }

    /** Utility to convert a JsonWriter that writes to an OutputStream into a String. */
    private static String toString(ByteArrayOutputStream baos) {
        return new String(baos.toByteArray(), StandardCharsets.UTF_8);
    }

    @Test
    public void testWriteImpl() throws IOException {
        // 1. null is always written as the literal "null"
        ByteArrayOutputStream baosNull = new ByteArrayOutputStream();
        JsonWriter jwNull = new JsonWriter(baosNull);
        jwNull.writeImpl(null, true);
        assertEquals("null", toString(baosNull));

        // 2. Security‑sensitive classes (ProcessBuilder, Process, ClassLoader, etc.) are also written as "null"
        ByteArrayOutputStream baosSec = new ByteArrayOutputStream();
        JsonWriter jwSec = new JsonWriter(baosSec);
        jwSec.writeImpl(new ProcessBuilder(), false);
        assertEquals("null", toString(baosSec));

        // 3. Primitive arrays are rendered as JSON arrays
        ByteArrayOutputStream baosArray = new ByteArrayOutputStream();
        JsonWriter jwArray = new JsonWriter(baosArray);
        int[] numbers = {1, 2, 3};
        jwArray.writeImpl(numbers, false);
        assertEquals("[1,2,3]", toString(baosArray));

        // 4. When showType == true the writer should emit a @type field for a custom POJO
        ByteArrayOutputStream baosType = new ByteArrayOutputStream();
        JsonWriter jwType = new JsonWriter(baosType);
        TestObj pojo = new TestObj();
        jwType.writeImpl(pojo, true);
        String json = toString(baosType);

        // The output must contain the type marker and the field value
        assertThat(json, both(containsString("@type")).and(containsString("\"x\":5")));
        // The type marker should be the fully‑qualified class name of TestObj
        assertThat(json, containsString(TestObj.class.getName()));
    }
}
