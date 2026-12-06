import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addInjectorFactory_Test {

    class SamplePref {

        public String pref_name;
    }

    class SamplePre {

        public String pre_name;
    }

    class SampleBefore {

        public String before_name;
    }

    class SampleAfter {

        public String after_name;
    }

    /* --------------------------------------------------------------------- */
//     class SamplePref {

        public String pref_name;
    }

//     class SamplePre {

        public String pre_name;
    }

//     class SampleBefore {

        public String before_name;
    }

//     class SampleAfter {

        public String after_name;
    }

    /**
     * Simple POJO used for injector map look‑ups.
     */
    private static class Sample {

        public String value;

        public String name;
    }

    /**
     * A trivial {@link InjectorFactory} that always returns the supplied mock injector.
     */
//     private static class TestInjectorFactory implements InjectorFactory {

        private final Injector injector;

        TestInjectorFactory(Injector injector) {
            this.injector = injector;
        }

//         @Override
//         public Injector createInjector(Field field, Set<String> baseSetters, String key) {
//             return injector;
//         }
    }

    /**
     * Factory that returns {@code null} for every request.
     */
//     private static class NullReturningInjectorFactory implements InjectorFactory {

//         @Override
//         public Injector createInjector(Field field, Set<String> baseSetters, String key) {
//             return null;
//         }
    }

    /**
     * Factory that throws a runtime exception when asked to create an injector.
     */
//     private static class ThrowingInjectorFactory implements InjectorFactory {

//         @Override
//         public Injector createInjector(Field field, Set<String> baseSetters, String key) {
//             throw new RuntimeException("Factory failure");
//         }
    }

    /**
     * Factory that creates an injector only for fields whose JSON key starts with a given prefix.
     */
//     private static class PrefixInjectorFactory implements InjectorFactory {

        private final String prefix;

        // same mock for simplicity
        private final Injector injector;

        PrefixInjectorFactory(String prefix, Injector injector) {
            this.prefix = prefix;
            this.injector = injector;
        }

//         @Override
//         public Injector createInjector(Field field, Set<String> baseSetters, String key) {
//             if (key != null && key.startsWith(prefix)) {
//                 return injector;
//             }
//             return null;
//         }
    }

//     class SamplePref {

        public String pref_name;
    }

//     class SamplePre {

        public String pre_name;
    }

//     class SampleBefore {

        public String before_name;
    }

//     class SampleAfter {

        public String after_name;
    }

    /**
     * Helper to invoke the public {@code getDeepInjectorMap} method on the concrete
     * {@link ReadOptionsBuilder.DefaultReadOptions} instance returned by {@code build()}.
     */
//     private static Map<String, Injector> getInjectorMap(ReadOptions readOptions, Class<?> target) throws Exception {
//         Method m = readOptions.getClass().getMethod("getDeepInjectorMap", Class.class);
//         @SuppressWarnings("unchecked")
//         Map<String, Injector> map = (Map<String, Injector>) m.invoke(readOptions, target);
//         return map;
//     }

    /**
     * Verifies that {@code addInjectorFactory} returns the same builder instance (fluent API)
     * and that the supplied {@link InjectorFactory} is actually consulted when the built
     * {@link ReadOptions} creates injectors for a class.
     */
//     @Test
//     void testAddInjectorFactoryIsUsed(@Mock InjectorFactory mockFactory, @Mock Injector mockInjector) throws Exception {
//         // Arrange – program the mock factory to return a mock injector for any field.
//         when(mockFactory.createInjector(any(), anySet(), anyString())).thenReturn(mockInjector);
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         // Act – add the mock factory and keep the fluent return value.
//         ReadOptionsBuilder returnedBuilder = builder.addInjectorFactory(mockFactory);
//         // Assert – the builder returns itself.
//         assertSame(builder, returnedBuilder, "addInjectorFactory should return the same builder instance");
//         // Build the immutable ReadOptions instance.
//         ReadOptions readOptions = builder.build();
//         // Retrieve the injector map for the Sample class.
//         Map<String, Injector> injectorMap = getInjectorMap(readOptions, Sample.class);
//         // The map should contain an entry for the field "value" that points to the mock injector.
//         assertNotNull(injectorMap, "Injector map must not be null");
//         assertTrue(injectorMap.containsKey("value"), "Injector map should contain an entry for the field 'value'");
//         assertSame(mockInjector, injectorMap.get("value"), "The injector associated with the field should be the one returned by the mock factory");
//     }

    /**
     * Helper to obtain the internal {@code injectorFactories} list via reflection.
     */
//     @SuppressWarnings("unchecked")
//     private static List<InjectorFactory> getFactoryList(ReadOptionsBuilder builder) throws Exception {
//         Field f = ReadOptionsBuilder.class.getDeclaredField("options");
//         f.setAccessible(true);
//         Object defaultOpts = f.get(builder);
//         Field list = defaultOpts.getClass().getDeclaredField("injectorFactories");
//         list.setAccessible(true);
//         return (List<InjectorFactory>) list.get(defaultOpts);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testAddInjectorFactoryBasicFunctionality(@Mock Injector mockInjector) throws Exception {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         InjectorFactory factory = new TestInjectorFactory(mockInjector);
//         // fluent API
//         ReadOptionsBuilder returned = builder.addInjectorFactory(factory);
//         assertSame(builder, returned, "addInjectorFactory should return the builder itself");
//         // internal list contains exactly the supplied factory
//         List<InjectorFactory> list = getFactoryList(builder);
//         assertEquals(1, list.size(), "Factory list should contain one element");
//         assertSame(factory, list.get(0), "The stored factory must be the one that was added");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testAddInjectorFactoryWithNullArgument() throws Exception {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         // add a null reference
//         ReadOptionsBuilder returned = builder.addInjectorFactory(null);
//         assertSame(builder, returned, "Fluent return must still work with a null argument");
//         // verify internal list now contains a null entry
//         List<InjectorFactory> list = getFactoryList(builder);
//         assertEquals(1, list.size(), "Factory list should contain the null entry");
//         assertNull(list.get(0), "The stored element must be null");
//         // building options should not explode; default injector should be used
//         ReadOptions opts = builder.build();
//         Map<String, Injector> map = getInjectorMap(opts, Sample.class);
//         assertNotNull(map.get("value"), "Default injector should be created for field 'value'");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testAddInjectorFactoryInfluencesInjectorCreation(@Mock Injector mockInjector) throws Exception {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         // Prefix factory that looks for keys starting with "custom_"
//         PrefixInjectorFactory prefixFactory = new PrefixInjectorFactory("custom_", mockInjector);
//         builder.addInjectorFactory(prefixFactory);
//         // Build options and request injector map for Sample (field "name")
//         ReadOptions opts = builder.build();
//         Map<String, Injector> map = getInjectorMap(opts, Sample.class);
//         // The map must contain an entry for the field "name"
//         assertTrue(map.containsKey("name"), "Map must contain entry for field 'name'");
//         // Because the key ("name") does NOT start with "custom_", the factory returns null,
//         // so the default injector is used. The test only verifies that the factory was called.
//         InjectorFactory spyFactory = spy(new TestInjectorFactory(mockInjector));
//         builder = new ReadOptionsBuilder();
//         builder.addInjectorFactory(spyFactory);
//         opts = builder.build();
//         map = getInjectorMap(opts, Sample.class);
//         verify(spyFactory, times(1)).createInjector(any(), anySet(), eq("name"));
//         assertSame(mockInjector, map.get("name"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testAddInjectorFactoryChainingVerification() throws Exception {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         InjectorFactory f1 = mock(InjectorFactory.class);
//         InjectorFactory f2 = mock(InjectorFactory.class);
//         builder.addInjectorFactory(f1).addInjectorFactory(f2);
//         List<InjectorFactory> list = getFactoryList(builder);
//         assertEquals(2, list.size(), "Two factories should be stored");
//         assertSame(f1, list.get(0), "First factory must be first in the list");
//         assertSame(f2, list.get(1), "Second factory must be second in the list");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testAddInjectorFactoryDuplicateFactories() throws Exception {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         InjectorFactory dup = mock(InjectorFactory.class);
//         builder.addInjectorFactory(dup).addInjectorFactory(dup);
//         List<InjectorFactory> list = getFactoryList(builder);
//         assertEquals(2, list.size(), "List size should be 2");
//         assertSame(dup, list.get(0), "First entry should be the duplicate instance");
//         assertSame(dup, list.get(1), "Second entry should also be the same instance");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testAddInjectorFactoryPrecedenceFirstNullSecondCreates(@Mock Injector mockInjector) throws Exception {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         NullReturningInjectorFactory first = new NullReturningInjectorFactory();
//         PrefixInjectorFactory second = new PrefixInjectorFactory("pref_", mockInjector);
//         // The second factory will create an injector only for keys starting with "pref_".
//         // To trigger it we use a field whose name matches the prefix.
//         class SamplePref {
// 
//             public String pref_name;
//         }
//         builder.addInjectorFactory(first).addInjectorFactory(second);
//         ReadOptions opts = builder.build();
//         Map<String, Injector> map = getInjectorMap(opts, SamplePref.class);
//         // The field name is "pref_name", which starts with the prefix, so second factory returns mockInjector.
//         assertTrue(map.containsKey("pref_name"), "Map must contain the prefixed field");
//         assertSame(mockInjector, map.get("pref_name"), "Injector must be the one produced by the second factory");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testAddInjectorFactoryFactoryThrows(@Mock Injector mockInjector) throws Exception {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         ThrowingInjectorFactory throwing = new ThrowingInjectorFactory();
//         // a normal factory that will succeed
//         TestInjectorFactory normal = new TestInjectorFactory(mockInjector);
//         builder.addInjectorFactory(throwing).addInjectorFactory(normal);
//         ReadOptions opts = builder.build();
//         // No exception should have propagated; the map should contain the injector from the normal factory.
//         Map<String, Injector> map = getInjectorMap(opts, Sample.class);
//         assertSame(mockInjector, map.get("value"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testAddInjectorFactoryNullThenValid(@Mock Injector mockInjector) throws Exception {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         builder.addInjectorFactory(null);
//         PrefixInjectorFactory valid = new PrefixInjectorFactory("pre_", mockInjector);
//         builder.addInjectorFactory(valid);
//         ReadOptions opts = builder.build();
//         // Use a class whose field name starts with the prefix to ensure the valid factory is hit.
//         class SamplePre {
// 
//             public String pre_name;
//         }
//         Map<String, Injector> map = getInjectorMap(opts, SamplePre.class);
//         assertTrue(map.containsKey("pre_name"));
//         assertSame(mockInjector, map.get("pre_name"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testAddInjectorFactoryAfterBuildDoesNotAffectPreviouslyBuiltReadOptions(@Mock Injector mockInjectorBefore, @Mock Injector mockInjectorAfter) throws Exception {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         PrefixInjectorFactory before = new PrefixInjectorFactory("before_", mockInjectorBefore);
//         builder.addInjectorFactory(before);
//         ReadOptions builtOpts = builder.build();
//         // Add another factory after the build call.
//         PrefixInjectorFactory after = new PrefixInjectorFactory("after_", mockInjectorAfter);
//         builder.addInjectorFactory(after);
//         // The already built options should only know about the "before_" factory.
//         class SampleBefore {
// 
//             public String before_name;
//         }
//         class SampleAfter {
// 
//             public String after_name;
//         }
//         Map<String, Injector> mapBefore = getInjectorMap(builtOpts, SampleBefore.class);
//         assertTrue(mapBefore.containsKey("before_name"));
//         assertSame(mockInjectorBefore, mapBefore.get("before_name"));
//         // The same built options should NOT contain an injector for the "after_" prefixed field.
//         Map<String, Injector> mapAfter = getInjectorMap(builtOpts, SampleAfter.class);
//         // Since the key does not start with "before_", default injector is used (non‑null but not mockInjectorAfter)
//         assertNotSame(mockInjectorAfter, mapAfter.get("after_name"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testInternalListAllowsNulls() throws Exception {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         builder.addInjectorFactory(null);
//         List<InjectorFactory> list = getFactoryList(builder);
//         assertEquals(1, list.size());
//         assertNull(list.get(0), "List should contain the null entry that was added");
//     }
}