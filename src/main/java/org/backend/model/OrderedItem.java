package org.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "ordered_items")
@NoArgsConstructor
@Getter
@Setter
public class OrderedItem {
	@EmbeddedId
	private OrderedItemId id;

	@ManyToOne(fetch = FetchType.LAZY)
	@MapsId("orderId")
	@JoinColumn(name = "order_id")
	private Order order;

	@ManyToOne(fetch = FetchType.LAZY)
	@MapsId("productId")
	@JoinColumn(name = "product_id")
	private Product product;

	@NotNull
	private short quantity;

	@NotNull
	private BigDecimal currentPrice;

	public OrderedItem(Order order, Product product, short quantity, BigDecimal currentPrice) {
		this.id = new OrderedItemId();
		this.order = order;
		this.product = product;
		this.quantity = quantity;
		this.currentPrice = currentPrice;
	}
}
