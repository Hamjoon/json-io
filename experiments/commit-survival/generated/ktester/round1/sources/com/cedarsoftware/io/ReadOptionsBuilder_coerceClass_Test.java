import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_coerceClass_Test {

    class RecordingClassLoader extends ClassLoader {

        String lastRequestedName = null;

        RecordingClassLoader(ClassLoader parent) {
            super(parent);
        }

        @Override
        public Class<?> loadClass(String name) throws ClassNotFoundException {
            lastRequestedName = name;
            return super.loadClass(name);
        }
    }

    /**
     * Helper class loader that records the last class name it was asked to load.
     */
//     class RecordingClassLoader extends ClassLoader {

        String lastRequestedName = null;

        RecordingClassLoader(ClassLoader parent) {
            super(parent);
        }

        @Override
        public Class<?> loadClass(String name) throws ClassNotFoundException {
            lastRequestedName = name;
            return super.loadClass(name);
        }
    }

//     class RecordingClassLoader extends ClassLoader {

        String lastRequestedName = null;

        RecordingClassLoader(ClassLoader parent) {
            super(parent);
        }

        @Override
        public Class<?> loadClass(String name) throws ClassNotFoundException {
            lastRequestedName = name;
            return super.loadClass(name);
        }
    }

    /**
     * Helper to obtain the private {@code options} field from a builder instance.
     */
//     private static Object getInternalOptions(ReadOptionsBuilder builder) throws Exception {
//         Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
//         optionsField.setAccessible(true);
//         return optionsField.get(builder);
//     }

    /**
     * Helper to invoke {@code DefaultReadOptions#getCoercedClass(Class)} via reflection.
     */
    private static Class<?> getCoercedClass(Object defaultReadOptions, Class<?> source) throws Exception {
        Method m = defaultReadOptions.getClass().getMethod("getCoercedClass", Class.class);
        @SuppressWarnings("unchecked")
        Class<?> result = (Class<?>) m.invoke(defaultReadOptions, source);
        return result;
    }

    /**
     * Invoke {@code DefaultReadOptions#isClassCoerced(String)} via reflection.
     */
    private static boolean isClassCoerced(Object defaultReadOptions, String className) throws Exception {
        Method m = defaultReadOptions.getClass().getMethod("isClassCoerced", String.class);
        return (boolean) m.invoke(defaultReadOptions, className);
    }

    /**
     * Helper to read the internal {@code coercedTypes} map (used for size checks).
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Class<?>> getCoercedTypesMap(Object defaultReadOptions) throws Exception {
        Field mapField = defaultReadOptions.getClass().getDeclaredField("coercedTypes");
        mapField.setAccessible(true);
        return (Map<Class<?>, Class<?>>) mapField.get(defaultReadOptions);
    }

//     @Test
//     void coerceClass_withValidClassName_addsMapping() throws Exception {
//         // Arrange
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         // Act
//         builder.coerceClass("java.lang.String", Integer.class);
//         // Assert
//         Object internalOptions = getInternalOptions(builder);
//         Class<?> coerced = getCoercedClass(internalOptions, String.class);
//         assertEquals(Integer.class, coerced, "The source class should be coerced to the destination class supplied.");
//     }

//     @Test
//     void coerceClass_withInvalidClassName_doesNotAddMapping() throws Exception {
//         // Arrange
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         Object internalOptions = getInternalOptions(builder);
//         Map<Class<?>, Class<?>> before = getCoercedTypesMap(internalOptions);
//         int sizeBefore = before.size();
//         // Act – use a class name that does not exist
//         builder.coerceClass("non.existent.FooBarBaz", Double.class);
//         // Assert
//         Map<Class<?>, Class<?>> after = getCoercedTypesMap(internalOptions);
//         assertEquals(sizeBefore, after.size(), "When the class name cannot be resolved, the coercedTypes map must remain unchanged.");
//     }

//     @Test
//     void coerceClass_withNullDestination_storesNullMapping() throws Exception {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         builder.coerceClass("java.lang.String", null);
//         Object internalOptions = getInternalOptions(builder);
//         // the source class must be recognised as coerced
//         assertTrue(isClassCoerced(internalOptions, "java.lang.String"), "Source class should be marked as coerced even when destination is null.");
//         // the destination class retrieved should be null
//         assertNull(getCoercedClass(internalOptions, String.class), "Destination class should be null when null was supplied.");
//     }

//     @Test
//     void coerceClass_multipleCalls_overridePreviousMapping() throws Exception {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         // first mapping
//         builder.coerceClass("java.lang.String", Integer.class);
//         // second mapping – same source, different destination
//         builder.coerceClass("java.lang.String", Double.class);
//         Object internalOptions = getInternalOptions(builder);
//         Class<?> result = getCoercedClass(internalOptions, String.class);
//         assertEquals(Double.class, result, "Second call should replace the previous destination class for the same source.");
//     }

//     @Test
//     void coerceClass_nullSourceClassName_throwsNullPointerException() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         assertThrows(NullPointerException.class, () -> builder.coerceClass(null, Integer.class), "A null source class name should result in NullPointerException.");
//     }

//     @Test
//     void coerceClass_emptySourceClassName_throwsClassNotFoundException() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         assertThrows(ClassNotFoundException.class, () -> builder.coerceClass("", Integer.class), "An empty class name should cause ClassNotFoundException.");
//     }

//     @Test
//     void coerceClass_malformedSourceClassName_throwsClassNotFoundException() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         assertThrows(ClassNotFoundException.class, () -> builder.coerceClass("java..lang.String", Integer.class), "A syntactically malformed class name should cause ClassNotFoundException.");
//     }

//     @Test
//     void coerceClass_classLoaderThrowsSecurityException_propagates() {
//         // Custom loader that throws SecurityException for any request
//         ClassLoader hostileLoader = new ClassLoader() {
// 
//             @Override
//             public Class<?> loadClass(String name) throws ClassNotFoundException {
//                 throw new SecurityException("Access denied for " + name);
//             }
//         };
//         ReadOptionsBuilder builder = new ReadOptionsBuilder().classLoader(hostileLoader);
//         assertThrows(SecurityException.class, () -> builder.coerceClass("com.example.SecureClass", Long.class), "SecurityException from the supplied ClassLoader must propagate.");
//     }

//     @Test
//     void coerceClass_customClassLoaderIsUsed_toResolveClass() throws Exception {
//         // Loader that records the name it was asked to load and then delegates to parent
//         class RecordingClassLoader extends ClassLoader {
// 
//             String lastRequestedName = null;
// 
//             RecordingClassLoader(ClassLoader parent) {
//                 super(parent);
//             }
// 
//             @Override
//             public Class<?> loadClass(String name) throws ClassNotFoundException {
//                 lastRequestedName = name;
//                 return super.loadClass(name);
//             }
//         }
//         RecordingClassLoader recordingLoader = new RecordingClassLoader(ReadOptionsBuilder.class.getClassLoader());
//         ReadOptionsBuilder builder = new ReadOptionsBuilder().classLoader(recordingLoader);
//         // Use a class that definitely exists – the loader should still be consulted
//         builder.coerceClass("java.lang.String", Integer.class);
//         assertEquals("java.lang.String", recordingLoader.lastRequestedName, "The custom ClassLoader should be invoked with the source class name.");
//         // Verify that the mapping was added correctly
//         Object internalOptions = getInternalOptions(builder);
//         assertTrue(isClassCoerced(internalOptions, "java.lang.String"));
//         assertEquals(Integer.class, getCoercedClass(internalOptions, String.class));
//     }
}