package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_shortMetaKeys_16_SDTest {

    /** Simple POJO that will cause Json‑IO to emit meta‑information (type/id). */
    private static class Node {
        Node next;
    }

    @Test
    public void testShortMetaKeys() {
        // Create a cyclic object graph so that Json‑IO must write meta‑information.
        Node node = new Node();
        node.next = node;   // self‑reference creates a "~id"/"~ref" pair

        // -----------------------------------------------------------------
        // 1) Default behaviour – long meta‑keys (e.g. "~type", "~id", "~ref")
        // -----------------------------------------------------------------
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        String jsonLong = JsonWriter.objectToJson(node, defaultOptions);

        // The long form must contain the full meta‑key names.
        assertTrue("Long meta‑keys should contain \"~type\"",
                jsonLong.contains("\"~type\""));
        assertTrue("Long meta‑keys should contain \"~id\"",
                jsonLong.contains("\"~id\""));
        assertTrue("Long meta‑keys should contain \"~ref\"",
                jsonLong.contains("\"~ref\""));

        // -----------------------------------------------------------------
        // 2) Enable short meta‑keys – they are abbreviated (e.g. "~t", "~i", "~r")
        // -----------------------------------------------------------------
        WriteOptions shortOptions = new WriteOptionsBuilder()
                .shortMetaKeys(true)   // enable short meta‑keys
                .build();
        String jsonShort = JsonWriter.objectToJson(node, shortOptions);

        // The short form must contain the abbreviated meta‑key names.
        assertTrue("Short meta‑keys should contain \"~t\" (type)",
                jsonShort.contains("\"~t\""));
        assertTrue("Short meta‑keys should contain \"~i\" (id)",
                jsonShort.contains("\"~i\""));
        assertTrue("Short meta‑keys should contain \"~r\" (ref)",
                jsonShort.contains("\"~r\""));

        // Ensure the long meta‑key strings are NOT present when short keys are used.
        assertFalse("Short meta‑keys output must not contain \"~type\"",
                jsonShort.contains("\"~type\""));
        assertFalse("Short meta‑keys output must not contain \"~id\"",
                jsonShort.contains("\"~id\""));
        assertFalse("Short meta‑keys output must not contain \"~ref\"",
                jsonShort.contains("\"~ref\""));
    }
}
