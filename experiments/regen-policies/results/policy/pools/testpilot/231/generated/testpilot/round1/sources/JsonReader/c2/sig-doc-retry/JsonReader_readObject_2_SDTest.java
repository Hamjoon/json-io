package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.List;
import java.util.Map;

public class JsonReader_readObject_2_SDTest {

    @Test
    public void testReadObject() {
        // ----- Test reading a generic List<String> -----
        List<String> listResult = JsonReader.readObject("[\"alpha\",\"beta\"]", List.class);
        assertNotNull(listResult);
        assertThat(listResult, Matchers.contains("alpha", "beta"));

        // ----- Test reading a generic Map<String,Integer> -----
        Map<String, Integer> mapResult = JsonReader.readObject("{\"one\":1,\"two\":2}", Map.class);
        assertNotNull(mapResult);
        assertEquals(Integer.valueOf(1), mapResult.get("one"));
        assertEquals(Integer.valueOf(2), mapResult.get("two"));
    }
}
