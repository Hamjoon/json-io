package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_STest {

    // Simple POJO used for the deep‑copy test
    public static class Sample {
        public int id;
        public String name;
        public List<String> tags;

        public Sample(int id, String name, List<String> tags) {
            this.id = id;
            this.name = name;
            this.tags = tags;
        }
    }

    @Test
    public void testDeepCopy() {
        // Arrange – create a source object with mutable state
        List<String> originalTags = new ArrayList<>();
        originalTags.add("alpha");
        originalTags.add("beta");
        Sample source = new Sample(42, "original", originalTags);

        // Act – perform a deep copy using default read/write options
        ReadOptions readOptions = new ReadOptionsBuilder().build();
        WriteOptions writeOptions = new WriteOptionsBuilder().build();
        Sample copy = JsonIo.deepCopy(source, readOptions, writeOptions);

        // Assert – the copy is a different instance with equal field values
        assertNotNull("Copy should not be null", copy);
        assertNotSame("Copy should be a different object", source, copy);
        assertEquals("ID should be copied", source.id, copy.id);
        assertEquals("Name should be copied", source.name, copy.name);
        assertNotSame("Tags list should be a different instance", source.tags, copy.tags);
        assertEquals("Tags content should be equal", source.tags, copy.tags);

        // Mutate the copy and verify the original is unchanged (deep copy guarantee)
        copy.tags.add("gamma");
        assertEquals("Original tags size should remain unchanged", 2, source.tags.size());
        assertEquals("Copy tags size should reflect mutation", 3, copy.tags.size());
        assertFalse("Original tags should not contain the new element",
                source.tags.contains("gamma"));
    }
}
