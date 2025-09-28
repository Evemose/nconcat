package nconcat;

import java.util.Spliterator;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class NConcatSpliterator<T> implements Spliterator<T> {

    private final Spliterator<T>[] spliterators;
    private final int endIdx;
    private int curIdx;

    public NConcatSpliterator(Stream<T>[] streams) {
        this(getSpliterators(streams), 0, streams.length);
    }

    private NConcatSpliterator(
        Spliterator<T>[] spliterators,
        int startIdx,
        int endIdx
    ) {
        this.spliterators = spliterators;
        this.endIdx = endIdx;
        this.curIdx = startIdx;
    }

    @SuppressWarnings("unchecked")
    private static <T> Spliterator<T>[] getSpliterators(Stream<T>[] streams) {
        var spliterators = new Spliterator[streams.length];
        for (var i = 0; i < streams.length; i++) {
            spliterators[i] = streams[i].spliterator();
        }
        return spliterators;
    }

    @Override
    public boolean tryAdvance(Consumer<? super T> action) {
        while (curIdx < endIdx) {
            if (spliterators[curIdx].tryAdvance(action)) {
                return true;
            }
            curIdx++;
        }
        return false;
    }

    @Override
    public Spliterator<T> trySplit() {
        if (curIdx >= endIdx - 1) {
            return null;
        }
        var mid = (curIdx + endIdx) / 2;
        var prefix = new NConcatSpliterator<>(spliterators, curIdx, mid);
        curIdx = mid;
        return prefix;
    }

    @Override
    public long estimateSize() {
        if (curIdx > endIdx) {
            return 0;
        }
        long s = 0;
        for (var i = curIdx; i < endIdx; i++) {
            var est = spliterators[i].estimateSize();
            if (est == Long.MAX_VALUE) {
                return Long.MAX_VALUE;
            }
            s += est;
        }
        return s;
    }

    @Override
    public int characteristics() {
        int characteristics = Spliterator.ORDERED | Spliterator.SIZED | Spliterator.NONNULL;
        for (var i = curIdx; i < endIdx && characteristics != 0; i++) {
            characteristics &= spliterators[i].characteristics();
        }
        return characteristics;
    }

    @Override
    public void forEachRemaining(Consumer<? super T> action) {
        while (curIdx < endIdx) {
            spliterators[curIdx++].forEachRemaining(action);
        }
    }
}
