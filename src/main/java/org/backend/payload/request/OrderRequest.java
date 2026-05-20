package org.backend.payload.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequest {
	private List<OrderedItemRequest> orderedItems;
	private Long userId;
	private String customerEmail;
	private String customerName;
	private String customerPhoneNumber;
	private String addressPostalCode;
	private String addressCounty;
	private String addressCity;
	private String addressStreet;
	private String addressHouseNumber;
	private String additionalInfo;
}

