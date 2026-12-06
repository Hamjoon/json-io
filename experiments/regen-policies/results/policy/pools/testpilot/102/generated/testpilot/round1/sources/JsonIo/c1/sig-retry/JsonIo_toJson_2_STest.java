package com.cedarsoftware.io;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class JsonIo_toJson_2_STest {

    @Test
    public void testToJson() throws Exception {
        // Arrange – a simple list that we know the JSON representation for
        List<Integer> source = Arrays.asList(1, 2, 3);

        // Act – write JSON using the default options
        String json = JsonIo.toJson(source);

        // The default JsonIo output for a plain List is a JSON array without type metadata
        assertEquals("[1,2,3]", json);

        // Verify that the JSON can be read back to an equal object
        @SuppressWarnings("unchecked")
        List<Integer> roundTrip = (List<Integer>) JsonIo.toObject(json);
        assertEquals(source, roundTrip);
    }
}
