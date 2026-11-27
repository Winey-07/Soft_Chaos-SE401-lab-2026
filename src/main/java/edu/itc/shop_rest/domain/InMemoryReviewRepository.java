package edu.itc.shop_rest.domain;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryReviewRepository implements ReviewRepository {

    private final ConcurrentHashMap<Long, Review> reviews =
        new ConcurrentHashMap<>();

    private final AtomicLong ids = new AtomicLong(0);

    @Override
    public List<Review> findByProductId(long productId) {

        return reviews.values()
            .stream()
            .filter(r -> r.productId() == productId)
            .sorted((a, b) -> Long.compare(a.id(), b.id()))
            .toList();
    }

    @Override
    public Review save(Review review) {

        long id = ids.incrementAndGet();

        Review saved = new Review(
            id,
            review.productId(),
            review.stars(),
            review.author(),
            review.text()
        );

        reviews.put(id, saved);

        return saved;
    }
}