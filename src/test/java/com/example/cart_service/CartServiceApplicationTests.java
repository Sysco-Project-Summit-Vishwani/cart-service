package com.example.cart_service;

import com.example.cart_service.dto.CartDTO;
import com.example.cart_service.exception.InvalidRequestException;
import com.example.cart_service.repository.CartRepository;
import com.example.cart_service.service.CartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CartServiceImplTest {

	@Autowired
	CartService cartService;
	@Autowired
	CartRepository cartRepository;

	@BeforeEach
	void clean() { cartRepository.deleteAll(); }

	@Test
	void addingSameProductIncrementsOneRow() {
		cartService.addItem("u1", 5L, 2);
		CartDTO again = cartService.addItem("u1", 5L, 3);

		assertEquals(5, again.getQuantity());
		assertEquals(1, cartRepository.count());
	}

	@Test
	void cartsAreIsolatedPerUser() {
		cartService.addItem("u1", 5L, 1);
		cartService.addItem("u2", 5L, 4);

		assertEquals(1, cartService.getCart("u1").get(0).getQuantity());
		assertEquals(4, cartService.getCart("u2").get(0).getQuantity());
	}

	@Test
	void quantityCapIsEnforcedOnAddAndSet() {
		cartService.addItem("u1", 5L, 90);
		assertThrows(InvalidRequestException.class, () -> cartService.addItem("u1", 5L, 10));
		assertEquals(90, cartService.getCart("u1").get(0).getQuantity());
		assertThrows(InvalidRequestException.class, () -> cartService.setQuantity("u1", 5L, 100));
		assertThrows(InvalidRequestException.class, () -> cartService.addItem("u1", 6L, 0));
	}

	@Test
	void setQuantityReplacesOrCreates() {
		cartService.setQuantity("u1", 5L, 7);
		cartService.setQuantity("u1", 5L, 2);
		assertEquals(2, cartService.getCart("u1").get(0).getQuantity());
		assertEquals(1, cartRepository.count());
	}

	@Test
	void removeIsIdempotentAndClearOnlyAffectsOneUser() {
		cartService.addItem("u1", 5L, 1);
		cartService.addItem("u1", 6L, 1);
		cartService.addItem("u2", 5L, 1);

		cartService.removeItem("u1", 5L);
		cartService.removeItem("u1", 5L);                    // already gone: no error
		assertEquals(1, cartService.getCart("u1").size());

		cartService.clear("u1");
		assertTrue(cartService.getCart("u1").isEmpty());
		assertEquals(1, cartService.getCart("u2").size());
	}


	@Test
	void concurrentAddsOfSameProductNeverLoseUpdates()
			throws Exception {

		int threads = 10;

		ExecutorService pool =
				Executors.newFixedThreadPool(threads);

		CountDownLatch start = new CountDownLatch(1);
		List<Future<?>> results = new ArrayList<>();

		try {
			for (int i = 0; i < threads; i++) {
				results.add(pool.submit(() -> {
					start.await();
					return cartService.addItem("u1", 5L, 1);
				}));
			}

			start.countDown();

			for (Future<?> f : results) {
				f.get(30, TimeUnit.SECONDS);
			}

			assertEquals(1, cartRepository.count());

			assertEquals(
					threads,
					cartService.getCart("u1").get(0).getQuantity()
			);

		} finally {
			pool.shutdownNow();
		}
	}

}