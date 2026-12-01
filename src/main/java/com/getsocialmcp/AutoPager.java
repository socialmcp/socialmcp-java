package com.getsocialmcp;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.Function;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Every item of a list, fetching pages as you go. Nothing is fetched until you iterate; each iteration starts
 * again from the first page.
 *
 * <pre>{@code
 * for (Post post : client.posts().listAll(params)) { ... }
 * client.posts().listAll(params).stream().limit(100).forEach(...);
 * }</pre>
 */
public final class AutoPager<T> implements Iterable<T> {
  /** One fetched page: its items and the cursor of the next page (null or empty on the last). */
  static final class Page<T> {
    final List<T> items;
    final String nextCursor;

    Page(List<T> items, String nextCursor) {
      this.items = items;
      this.nextCursor = nextCursor;
    }
  }

  private final Function<String, Page<T>> fetch;

  AutoPager(Function<String, Page<T>> fetch) {
    this.fetch = fetch;
  }

  @Override
  public Iterator<T> iterator() {
    return new Iterator<T>() {
      private Iterator<T> current;
      private String cursor;
      private boolean last;

      @Override
      public boolean hasNext() {
        while (current == null || !current.hasNext()) {
          if (last) return false;
          Page<T> page = fetch.apply(cursor);
          current = page.items.iterator();
          cursor = page.nextCursor;
          // A null or empty cursor means this was the last page.
          last = cursor == null || cursor.isEmpty();
        }
        return true;
      }

      @Override
      public T next() {
        if (!hasNext()) throw new NoSuchElementException();
        return current.next();
      }
    };
  }

  /** The items as a lazy, sequential stream. */
  public Stream<T> stream() {
    return StreamSupport.stream(Spliterators.spliteratorUnknownSize(iterator(), Spliterator.ORDERED | Spliterator.NONNULL), false);
  }
}
