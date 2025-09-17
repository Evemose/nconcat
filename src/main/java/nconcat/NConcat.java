package nconcat;

import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class NConcat {

    @SafeVarargs
    public static <T> Stream<T> concat(Stream<T>... streams) {
        return StreamSupport.stream(new NConcatSpliterator<>(streams), false);
    }

}
