package net.bzethmayr.lopitol.types.meta;

import com.sun.source.doctree.InlineTagTree;
import net.bzethmayr.lopitol.types.meta.TypeToken.TypeReference;
import net.zethmayr.fungu.test.Irrelevant;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.ParameterizedType;
import java.util.*;

import static net.bzethmayr.lopitol.types.meta.TypeToken.reifiableFromToken;
import static net.zethmayr.fungu.core.SuppressionConstants.LOCAL_CONVENTION;
import static net.zethmayr.fungu.test.MatcherFactory.has;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SuppressWarnings(LOCAL_CONVENTION)
class TypeTokenTest {

    @Test
    void typeReference_givenUnboundedWildcardType_capturesObject() {
        final TypeToken<?> underTest = new TypeReference<>() {
        };

        assertThat(underTest.getType(), is(Object.class));
    }

    @Test
    void typeReference_givenNoType_throws() {

        assertThat(assertThrows(IllegalArgumentException.class, () -> new TypeReference() {
        }).getMessage(), containsString("supply type parameters"));
    }

    @Test
    void typeReference_fromEmptyImpl_capturesSimpleGenerics() {
        final TypeToken<List<String>> underTest = new TypeReference<>() {
        };

        assertThat((ParameterizedType) underTest.getType(), allOf(
                has(ParameterizedType::getRawType, List.class),
                has(ParameterizedType::getActualTypeArguments, arrayWithSize(1)),
                has(t -> (Class<String>) t.getActualTypeArguments()[0], is(String.class))
        ));
    }

    @Test
    void typeReferences_fromSameParameters_capturesEqualTypes() {
        final TypeToken<List<String>> first = new TypeReference<>() {
        };
        final TypeToken<List<String>> second = new TypeReference<>() {
        };

        assertThat(first, is(not(second)));
        assertThat(first.getType(), is(second.getType()));
    }


    @Test
    void typeReference_fromEmptyImpl_capturesNestedGenerics() {
        final TypeToken<Map<String, List<String>>> underTest = new TypeReference<>() {
        };

        assertThat((ParameterizedType) underTest.getType(), allOf(
                has(ParameterizedType::getRawType, Map.class),
                has(ParameterizedType::getActualTypeArguments, arrayWithSize(2)),
                has(t -> (Class<String>) t.getActualTypeArguments()[0], is(String.class)),
                has(t -> (ParameterizedType) t.getActualTypeArguments()[1], allOf(
                        has(ParameterizedType::getRawType, List.class),
                        has(ParameterizedType::getActualTypeArguments, arrayWithSize(1)),
                        has(t -> (Class<String>) t.getActualTypeArguments()[0], String.class)
                ))
        ));
    }

    @Test
    void reifiableFromToken_whenTokenFromParameterized_returnsReifiable() {
        final TypeToken<HashMap<String, ArrayList<String>>> underTest = new TypeReference<>() {
        };

        final Constructor<HashMap<String, ArrayList<String>>> ctor = assertDoesNotThrow(() ->
                reifiableFromToken(underTest).getConstructor());

        final Map<String, ArrayList<String>> reified = assertDoesNotThrow(() -> ctor.newInstance());
        assertNotNull(reified);
    }

    @Test
    void reifiableFromToken_whenTokenFromReifiable_returnsReifiable() {
        final TypeToken<Object> underTest = new TypeReference<>() {
        };

        final Constructor<Object> ctor = assertDoesNotThrow(() ->
                reifiableFromToken(underTest).getConstructor());

        final Object result = assertDoesNotThrow(() -> ctor.newInstance());
        assertNotNull(result);
    }

    @Test
    void asSupertype_whenTokenFromSubclassToken_equalsSuperToken() {
        final TypeToken<Collection<Irrelevant>> superToken = new TypeReference<>() {};
        final TypeToken<List<Irrelevant>> underTest = new TypeReference<>() {};

        final TypeToken<? super List<Irrelevant>> result = underTest.asSupertype(Collection.class);

        assertThat(result.getType(), equalTo(superToken.getType()));
    }

    @Test
    void isAssignableFrom_whenRelatedInterfaces_reportsNoncommutativeAssignability() {
        final TypeToken<Collection<Irrelevant>> topToken = new TypeReference<>() {};
        final TypeToken<LinkedList<Irrelevant>> bottomToken = new TypeReference<>() {};

        assertTrue(topToken.isAssignableFrom(bottomToken));
        assertFalse(bottomToken.isAssignableFrom(topToken));
    }

    //TODO asSupertype not a supertype (reachable?)
    //TODO asSupertype ascent hits Object (reachable?)

}
