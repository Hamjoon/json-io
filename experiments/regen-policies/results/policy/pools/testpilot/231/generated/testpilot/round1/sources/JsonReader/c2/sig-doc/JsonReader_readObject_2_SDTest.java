package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.util.io.TypeReference;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

public class JsonReader_readObject_2_SDTest {

    @Test
    public void testReadObject() {
        // ----- Test reading a generic List<String> -----
        JsonReader listReader = new JsonReader("[\"alpha\",\"beta\"]");
        Type listType = new TypeReference<List<String>>() {}.getType();
        List<String> listResult = listReader.readObject(listType);
        assertNotNull(listResult);
        assertThat(listResult, Matchers.contains("alpha", "beta"));

        // ----- Test reading a generic Map<String,Integer> -----
        JsonReader mapReader = new JsonReader("{\"one\":1,\"two\":2}");
        Type mapType = new TypeReference<Map<String, Integer>>() {}.getType();
        Map<String, Integer> mapResult = mapReader.readObject(mapType);
        assertNotNull(mapResult);
        assertEquals(Integer.valueOf(1), mapResult.get("one"));
        assertEquals(Integer.valueOf(2), mapResult.get("two"));
    }
}
