package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getCol_2_STest {

    @Test
    public void testGetCol() {
        int line = 12;
        int col = 34;
        JsonValue jsonValue = new JsonValue("sample", line, col);
        assertEquals("Column should match the value passed to constructor", col, jsonValue.getCol());
    }
}
