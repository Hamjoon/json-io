package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJson_2_SBTest {

    @Test
    public void testToJsonWritesCorrectJson() throws Exception {
        // Arrange: a deterministic map so the JSON order is predictable
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("alpha", 1);
        source.put("beta", 2);
        source.put("gamma", 3);

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Act: serialize the map using WriteOptions that suppress type metadata
        WriteOptions options = WriteOptions.builder()
                                            .showTypeInfoNever()   // do not include @type information
                                            .build();
        JsonIo.toJson(out, source, options);

        // Assert: the output stream contains the expected compact JSON representation
        String json = out.toString(StandardCharsets.UTF_8.name());
        assertEquals("{\"alpha\":1,\"beta\":2,\"gamma\":3}", json);
    }
}
