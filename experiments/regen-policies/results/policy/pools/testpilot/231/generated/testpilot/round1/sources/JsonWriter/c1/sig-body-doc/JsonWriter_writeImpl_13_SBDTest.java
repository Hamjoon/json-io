package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.StringWriter;
import java.io.IOException;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonWriter_writeImpl_13_SBDTest {

    /** Simple POJO used to verify that type information is emitted when requested. */
    public static class TestObj {
        public int x = 5;
    }

    @Test
    public void testWriteImpl() throws IOException {
        // 1. null is always written as the literal "null"
        StringWriter swNull = new StringWriter();
        JsonWriter jwNull = new JsonWriter(swNull);
        jwNull.writeImpl(null, true);
        assertEquals("null", swNull.toString());

        // 2. Security‑sensitive classes (ProcessBuilder, Process, ClassLoader, etc.) are also written as "null"
        StringWriter swSec = new StringWriter();
        JsonWriter jwSec = new JsonWriter(swSec);
        jwSec.writeImpl(new ProcessBuilder(), false);
        assertEquals("null", swSec.toString());

        // 3. Primitive arrays are rendered as JSON arrays
        StringWriter swArray = new StringWriter();
        JsonWriter jwArray = new JsonWriter(swArray);
        int[] numbers = {1, 2, 3};
        jwArray.writeImpl(numbers, false);
        assertEquals("[1,2,3]", swArray.toString());

        // 4. When showType == true the writer should emit a @type field for a custom POJO
        StringWriter swType = new StringWriter();
        JsonWriter jwType = new JsonWriter(swType);
        TestObj pojo = new TestObj();
        jwType.writeImpl(pojo, true);
        String json = swType.toString();

        // The output must contain the type marker and the field value
        assertThat(json, both(containsString("@type")).and(containsString("\"x\":5")));
        // The type marker should be the fully‑qualified class name of TestObj
        assertThat(json, containsString(TestObj.class.getName()));
    }
}
