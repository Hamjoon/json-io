package com.cedarsoftware.io;

import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Date;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_dateTimeFormat_Test {

//     @Test
//     void dateTimeFormat_returnsSameBuilder_andAppliesCustomWriter() {
//         // GIVEN
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         String customPattern = "yyyy-MM-dd";
//         // 1970‑01‑01T00:00:00Z
//         Date epoch = new Date(0L);
//         // WHEN
//         WriteOptionsBuilder returned = builder.dateTimeFormat(customPattern);
//         WriteOptions options = returned.build();
//         // JsonWriter uses the static method `toJson` to serialize with options
//         String json = JsonWriter.toJson(epoch, options);
//         // THEN
//         // the builder should be fluent (return itself)
//         assertSame(builder, returned, "dateTimeFormat should return the same builder instance");
//         // the Date should be formatted using the supplied pattern
//         assertEquals("\"1970-01-01\"", json, "Date should be written using the custom pattern supplied to dateTimeFormat");
//     }

//     @Test
//     void dateTimeFormat_canBeChainedWithOtherBuilderCalls() {
//         // GIVEN
//         WriteOptionsBuilder builder = new WriteOptionsBuilder().prettyPrint(// another builder method (exists in the class)
//         true).dateTimeFormat(// the method under test
//         "yyyy/MM/dd");
//         Date epoch = new Date(0L);
//         // WHEN
//         WriteOptions options = builder.build();
//         String json = JsonWriter.toJson(epoch, options);
//         // THEN
//         // Verify that the custom date format is honoured even when the builder is chained.
//         assertEquals("\"1970/01/01\"", json, "Chained call should preserve the custom date format");
//     }
}