package org.backend.service;

import org.backend.model.Address;
import org.backend.payload.request.UserAddressRequest;

import java.util.Optional;
import java.util.Set;

public interface AddressService {
	Set<Address> saveUserAddress(UserAddressRequest addressRequest, long userId);

	Set<Address> getUserAddresses(long id);

	Set<Address> deleteUserAddress(long userId, long addressId);

	Optional<Address> getAddressById(long id);
}
