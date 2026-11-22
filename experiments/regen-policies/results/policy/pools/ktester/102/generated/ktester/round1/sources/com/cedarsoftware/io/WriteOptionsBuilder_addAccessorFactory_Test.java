import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addAccessorFactory_Test {

    class Dummy {

        public int value;
    }

    /**
     * Simple POJO used in some tests.
     */
//     class Dummy {

        public int value;
    }

    /**
     * Simple {@link AccessorFactory} implementation used only to have a distinct
     * object that can be stored in the map and later compared with {@code assertSame}.
     */
    private static final class DummyAccessorFactory implements AccessorFactory {

        private final String id;

        DummyAccessorFactory(String id) {
            this.id = id;
        }

        @Override
        public Accessor buildAccessor(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName) {
            // For these tests we never need a real Accessor – returning null is fine.
            return null;
        }

        @Override
        public String toString() {
            return ("DummyAccessorFactory{" + id) + '}';
        }
    }

//     class Dummy {

        public int value;
    }

    /**
     * Verifies that an {@link AccessorFactory} added via {@code addAccessorFactory}
     * is consulted when the builder creates the list of {@link Accessor}s for a class.
     */
//     @Test
//     void addAccessorFactory_isUsedWhenBuildingAccessors() throws Exception {
//         // Arrange – builder and a mocked factory/accessor
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         AccessorFactory mockFactory = mock(AccessorFactory.class);
//         Accessor mockAccessor = mock(Accessor.class);
//         // Simple test class with a single public field
//         class Dummy {
// 
//             public int value;
//         }
//         Field field = Dummy.class.getDeclaredField("value");
//         // The factory should return our mock accessor for the field
//         when(mockFactory.buildAccessor(eq(field), anyMap(), anyString())).thenReturn(mockAccessor);
//         // Act – add the factory and build the options
//         builder.addAccessorFactory("dummyFactory", mockFactory);
//         WriteOptionsBuilder.DefaultWriteOptions options = (WriteOptionsBuilder.DefaultWriteOptions) builder.build();
//         // Trigger accessor creation for the Dummy class
//         List<Accessor> accessors = options.getAccessorsForClass(Dummy.class);
//         // Assert – the factory was invoked and its accessor appears in the result
//         verify(mockFactory, atLeastOnce()).buildAccessor(any(Field.class), anyMap(), anyString());
//         assertTrue(accessors.contains(mockAccessor), "The accessor list should contain the accessor produced by the added factory");
//     }

    /**
     * Helper that extracts the private {@code accessorFactories} map from the built
     * {@link WriteOptionsBuilder.DefaultWriteOptions} instance via reflection.
     */
//     @SuppressWarnings("unchecked")
//     private static Map<String, AccessorFactory> getAccessorFactoriesMap(WriteOptionsBuilder.DefaultWriteOptions options) throws Exception {
//         Field mapField = WriteOptionsBuilder.DefaultWriteOptions.class.getDeclaredField("accessorFactories");
//         mapField.setAccessible(true);
//         return (Map<String, AccessorFactory>) mapField.get(options);
//     }

//     @Test
//     void addAccessorFactory_happyPath_storesEntryAndReturnsSameBuilder() throws Exception {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         DummyAccessorFactory factory = new DummyAccessorFactory("first");
//         // Act
//         WriteOptionsBuilder returned = builder.addAccessorFactory("myFactory", factory);
//         WriteOptionsBuilder.DefaultWriteOptions options = (WriteOptionsBuilder.DefaultWriteOptions) builder.build();
//         // Assert fluent API
//         assertSame(builder, returned, "addAccessorFactory should return the same builder instance");
//         // Verify internal map entry
//         Map<String, AccessorFactory> map = getAccessorFactoriesMap(options);
//         assertTrue(map.containsKey("myFactory"), "Map should contain the provided key");
//         assertSame(factory, map.get("myFactory"), "Map should store the exact factory instance");
//     }

//     @Test
//     void addAccessorFactory_nullFactoryName_allowed() throws Exception {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         DummyAccessorFactory factory = new DummyAccessorFactory("nullKey");
//         builder.addAccessorFactory(null, factory);
//         WriteOptionsBuilder.DefaultWriteOptions options = (WriteOptionsBuilder.DefaultWriteOptions) builder.build();
//         Map<String, AccessorFactory> map = getAccessorFactoriesMap(options);
//         assertTrue(map.containsKey(null), "Map should accept a null key");
//         assertSame(factory, map.get(null), "Null key should map to the provided factory");
//     }

//     @Test
//     void addAccessorFactory_nullFactoryValue_allowed() throws Exception {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         builder.addAccessorFactory("nullFactory", null);
//         WriteOptionsBuilder.DefaultWriteOptions options = (WriteOptionsBuilder.DefaultWriteOptions) builder.build();
//         Map<String, AccessorFactory> map = getAccessorFactoriesMap(options);
//         assertTrue(map.containsKey("nullFactory"), "Map should contain the provided key");
//         assertNull(map.get("nullFactory"), "Key should map to a null value");
//     }

//     @Test
//     void addAccessorFactory_duplicateKey_overwritesPrevious() throws Exception {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         DummyAccessorFactory first = new DummyAccessorFactory("firstInstance");
//         DummyAccessorFactory second = new DummyAccessorFactory("secondInstance");
//         // First insertion
//         builder.addAccessorFactory("duplicate", first);
//         // Second insertion with same key
//         builder.addAccessorFactory("duplicate", second);
//         WriteOptionsBuilder.DefaultWriteOptions options = (WriteOptionsBuilder.DefaultWriteOptions) builder.build();
//         Map<String, AccessorFactory> map = getAccessorFactoriesMap(options);
//         assertEquals(1, map.size(), "Map should contain only one entry for the duplicate key");
//         assertSame(second, map.get("duplicate"), "The second factory should overwrite the first one");
//     }

//     @Test
//     void addAccessorFactory_multipleCalls_chainAndAccumulate() throws Exception {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         DummyAccessorFactory first = new DummyAccessorFactory("first");
//         DummyAccessorFactory second = new DummyAccessorFactory("second");
//         // Chain the calls – each should return the same builder instance.
//         WriteOptionsBuilder afterFirst = builder.addAccessorFactory("chain1", first);
//         WriteOptionsBuilder afterSecond = afterFirst.addAccessorFactory("chain2", second);
//         assertSame(builder, afterFirst, "First call should return the original builder");
//         assertSame(builder, afterSecond, "Second call should also return the original builder");
//         WriteOptionsBuilder.DefaultWriteOptions options = (WriteOptionsBuilder.DefaultWriteOptions) builder.build();
//         Map<String, AccessorFactory> map = getAccessorFactoriesMap(options);
//         assertEquals(2, map.size(), "Both factories should be present");
//         assertSame(first, map.get("chain1"));
//         assertSame(second, map.get("chain2"));
//     }

//     @Test
//     void addAccessorFactory_emptyStringKey_allowed() throws Exception {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         DummyAccessorFactory factory = new DummyAccessorFactory("emptyKey");
//         builder.addAccessorFactory("", factory);
//         WriteOptionsBuilder.DefaultWriteOptions options = (WriteOptionsBuilder.DefaultWriteOptions) builder.build();
//         Map<String, AccessorFactory> map = getAccessorFactoriesMap(options);
//         assertTrue(map.containsKey(""), "Empty string should be a valid key");
//         assertSame(factory, map.get(""));
//     }

//     @Test
//     void addAccessorFactory_whitespaceKey_allowed() throws Exception {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         DummyAccessorFactory factory = new DummyAccessorFactory("whitespaceKey");
//         String whitespace = "   ";
//         builder.addAccessorFactory(whitespace, factory);
//         WriteOptionsBuilder.DefaultWriteOptions options = (WriteOptionsBuilder.DefaultWriteOptions) builder.build();
//         Map<String, AccessorFactory> map = getAccessorFactoriesMap(options);
//         assertTrue(map.containsKey(whitespace), "Whitespace string should be stored as a key");
//         assertSame(factory, map.get(whitespace));
//     }

//     @Test
//     void addAccessorFactory_specialCharactersKey_allowed() throws Exception {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         DummyAccessorFactory factory = new DummyAccessorFactory("specialChars");
//         String special = "!@#$%^&*()_+|~=`{}[]:\\;'\",.<>?";
//         builder.addAccessorFactory(special, factory);
//         WriteOptionsBuilder.DefaultWriteOptions options = (WriteOptionsBuilder.DefaultWriteOptions) builder.build();
//         Map<String, AccessorFactory> map = getAccessorFactoriesMap(options);
//         assertTrue(map.containsKey(special), "Special‑character key should be stored unchanged");
//         assertSame(factory, map.get(special));
//     }

//     @Test
//     void addAccessorFactory_veryLongKey_handledCorrectly() throws Exception {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         DummyAccessorFactory factory = new DummyAccessorFactory("longKey");
//         // Create a ~10 000‑character string.
//         String longKey = "x".repeat(10_000);
//         builder.addAccessorFactory(longKey, factory);
//         WriteOptionsBuilder.DefaultWriteOptions options = (WriteOptionsBuilder.DefaultWriteOptions) builder.build();
//         Map<String, AccessorFactory> map = getAccessorFactoriesMap(options);
//         assertTrue(map.containsKey(longKey), "Very long key should be accepted");
//         assertSame(factory, map.get(longKey));
//     }

//     @Test
//     void addAccessorFactory_nullKeyAndNullValue_allowed() throws Exception {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         builder.addAccessorFactory(null, null);
//         WriteOptionsBuilder.DefaultWriteOptions options = (WriteOptionsBuilder.DefaultWriteOptions) builder.build();
//         Map<String, AccessorFactory> map = getAccessorFactoriesMap(options);
//         assertTrue(map.containsKey(null), "Map should contain a null key");
//         assertNull(map.get(null), "Null key should map to a null value");
//     }
}