package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.FastReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.io.IOException;
import java.io.StringReader;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JsonParser_readValue_1_SBDTest {

    @Test
    public void testReadValue() throws IOException {
        // 1. JSON object
        JsonParser parserObj = new JsonParser(new FastReader(new StringReader("{\"name\":\"John\",\"age\":30}")), null);
        Object objResult = parserObj.readValue(Object.class);
        assertThat(objResult, instanceOf(JsonObject.class));
        JsonObject jsonObj = (JsonObject) objResult;
        assertThat(jsonObj.get("name"), equalTo("John"));
        // numbers are parsed as Long by JsonParser
        assertThat(jsonObj.get("age"), equalTo(30L));

        // 2. JSON array
        JsonParser parserArr = new JsonParser(new FastReader(new StringReader("[1,2,3]")), null);
        Object arrResult = parserArr.readValue(Object.class);
        assertThat(arrResult, instanceOf(Object[].class));
        Object[] arr = (Object[]) arrResult;
        assertArrayEquals(new Object[]{1L, 2L, 3L}, arr);

        // 3. JSON string
        JsonParser parserStr = new JsonParser(new FastReader(new StringReader("\"hello world\"")), null);
        Object strResult = parserStr.readValue(String.class);
        assertThat(strResult, instanceOf(String.class));
        assertEquals("hello world", strResult);

        // 4. JSON boolean true
        JsonParser parserTrue = new JsonParser(new FastReader(new StringReader("true")), null);
        Object trueResult = parserTrue.readValue(Boolean.class);
        assertThat(trueResult, instanceOf(Boolean.class));
        assertEquals(Boolean.TRUE, trueResult);

        // 5. JSON null
        JsonParser parserNull = new JsonParser(new FastReader(new StringReader("null")), null);
        Object nullResult = parserNull.readValue(Object.class);
        assertNull(nullResult);
    }
}
