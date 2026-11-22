import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addCustomReaderClass_Test {

//     private ReadOptionsBuilder builder;

    @Mock
//     private JsonClassReader mockReader1;

    @Mock
//     private JsonClassReader mockReader2;

    final class AnotherDummy {
    }

//     final class AnotherDummy {
    }

    /**
     * Simple class used as a key for custom readers.
     */
    private static final class Dummy {
    }

    private static final class CacheTestClass {
    }

    /**
     * Dummy implementation of {@link JsonReader.JsonClassReader} used for primitive‑type tests.
     */
//     private static final class PrimitiveIntReader implements JsonReader.JsonClassReader {
    }

    /**
     * Dummy implementation of {@link JsonReader.JsonClassReader} used for interface‑type tests.
     */
//     private static final class ListReader implements JsonReader.JsonClassReader {
    }

    /**
     * Another dummy class used in the “multiple distinct classes” test.
     */
    private static final class OtherDummy {
    }

//     final class AnotherDummy {
    }

    @BeforeEach
    void setupBeforeEach() {
        // The builder is freshly created for each test.
//         builder = new ReadOptionsBuilder();
    }

//     @Test
//     void addCustomReaderClass_ShouldStoreMappingAndReturnBuilder() {
//         // Act
//         ReadOptionsBuilder returned = builder.addCustomReaderClass(Dummy.class, mockReader1);
//         // Assert fluent return
//         assertSame(builder, returned, "addCustomReaderClass should return the same builder instance");
//         // Build the options and verify the mapping
//         ReadOptions options = builder.build();
//         assertTrue(options.isCustomReaderClass(Dummy.class), "The Dummy class should be recognized as having a custom reader");
//         assertSame(mockReader1, options.getCustomReader(Dummy.class), "The stored custom reader should be the one supplied to the builder");
//     }

//     @Test
//     void addCustomReaderClass_SecondCallOverridesFirst() {
//         // Arrange – add first reader
//         builder.addCustomReaderClass(Dummy.class, mockReader1);
//         // Act – add a second reader for the same class
//         builder.addCustomReaderClass(Dummy.class, mockReader2);
//         // Build and verify that the second reader wins
//         ReadOptions options = builder.build();
//         assertTrue(options.isCustomReaderClass(Dummy.class), "The Dummy class should still be marked as having a custom reader after override");
//         assertSame(mockReader2, options.getCustomReader(Dummy.class), "The second custom reader should replace the first one");
//     }

//     @Test
//     void addCustomReaderClass_MultipleDistinctClasses() {
//         // Arrange – another dummy class
//         final class AnotherDummy {
//         }
//         builder.addCustomReaderClass(Dummy.class, mockReader1).addCustomReaderClass(AnotherDummy.class, mockReader2);
//         // Build and verify both mappings
//         ReadOptions options = builder.build();
//         assertTrue(options.isCustomReaderClass(Dummy.class));
//         assertTrue(options.isCustomReaderClass(AnotherDummy.class));
//         assertSame(mockReader1, options.getCustomReader(Dummy.class));
//         assertSame(mockReader2, options.getCustomReader(AnotherDummy.class));
//     }

    @Test
    @DisplayName("Null class argument results in NullPointerException")
    void addCustomReaderClass_NullClass_ThrowsException() {
        assertThrows(NullPointerException.class, () -> builder.addCustomReaderClass(null, mockReader1), "Passing a null Class key should raise NPE");
    }

//     @Test
//     @DisplayName("Null customReader value is accepted and stored as null")
//     void addCustomReaderClass_NullReader_StoredAsNull() {
//         builder.addCustomReaderClass(Dummy.class, null);
//         ReadOptions options = builder.build();
//         assertTrue(options.isCustomReaderClass(Dummy.class), "Class should be considered custom even if the reader is null");
//         assertNull(options.getCustomReader(Dummy.class), "Retrieving the custom reader must yield null when a null value was supplied");
//     }

//     @Test
//     @DisplayName("Primitive type class can be used as a key")
//     void addCustomReaderClass_PrimitiveClassKey() {
//         // Use a concrete dummy reader for clarity
//         JsonReader.JsonClassReader primitiveReader = mock(PrimitiveIntReader.class);
//         builder.addCustomReaderClass(int.class, primitiveReader);
//         ReadOptions options = builder.build();
//         assertTrue(options.isCustomReaderClass(int.class), "int.class should be recognised as having a custom reader");
//         assertSame(primitiveReader, options.getCustomReader(int.class));
//     }

//     @Test
//     @DisplayName("Interface class can be used as a key")
//     void addCustomReaderClass_InterfaceClassKey() {
//         JsonReader.JsonClassReader listReader = mock(ListReader.class);
//         builder.addCustomReaderClass(List.class, listReader);
//         ReadOptions options = builder.build();
//         assertTrue(options.isCustomReaderClass(List.class), "Interface class should be accepted as a custom‑reader key");
//         assertSame(listReader, options.getCustomReader(List.class));
//     }

//     @Test
//     @DisplayName("Method chaining returns the identical builder instance")
//     void addCustomReaderClass_MethodChainingIdentity() {
//         ReadOptionsBuilder first = builder.addCustomReaderClass(Dummy.class, mockReader1);
//         ReadOptionsBuilder second = first.addCustomReaderClass(OtherDummy.class, mockReader2);
//         assertSame(builder, first, "First call must return the original builder");
//         assertSame(builder, second, "Subsequent chained calls must return the same builder");
//     }

//     @Test
//     @DisplayName("Reader cache is not refreshed when the map entry is overwritten")
//     void addCustomReaderClass_CacheNotUpdatedAfterOverwrite() {
//         // First reader registration
//         builder.addCustomReaderClass(CacheTestClass.class, mockReader1);
//         // Build once – this also gives us the underlying DefaultReadOptions instance
//         ReadOptions options = builder.build();
//         // First retrieval populates the internal cache
//         assertSame(mockReader1, options.getCustomReader(CacheTestClass.class), "Initial getCustomReader should return the first registered reader");
//         // Overwrite the mapping with a different reader
//         builder.addCustomReaderClass(CacheTestClass.class, mockReader2);
//         // Without rebuilding, the cache inside the same options instance should still hold the first reader
//         assertSame(mockReader1, options.getCustomReader(CacheTestClass.class), "Cache must still return the original reader even after the map entry is replaced");
//     }

    /**
     * Retrieves the underlying {@link ReadOptionsBuilder.DefaultReadOptions} instance via reflection.
     * This method is currently unused but kept for completeness and possible future extensions.
     */
//     @SuppressWarnings("unchecked")
//     private DefaultReadOptions getInternalOptions(ReadOptionsBuilder builder) throws Exception {
//         Field f = ReadOptionsBuilder.class.getDeclaredField("options");
//         f.setAccessible(true);
//         return (ReadOptionsBuilder.DefaultReadOptions) f.get(builder);
//     }
}