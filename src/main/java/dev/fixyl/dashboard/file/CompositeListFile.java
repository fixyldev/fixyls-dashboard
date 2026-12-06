package dev.fixyl.dashboard.file;

import java.util.List;

public abstract class CompositeListFile<T> {

    private static final long TTL_MILLIS = 900L;

    private List<T> values;
    private long expiry = -1L;

    protected abstract List<T> readFile();

    protected final synchronized List<T> getValues() {
        long now = System.currentTimeMillis();

        if (now >= expiry) {
            values = List.copyOf(readFile());
            expiry = now + TTL_MILLIS;
        }

        return values;
    }

}
