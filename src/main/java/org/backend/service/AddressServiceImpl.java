package org.backend.service;

import lombok.RequiredArgsConstructor;
import org.backend.exception.AddressNotFoundException;
import org.backend.model.Address;
import org.backend.model.User;
import org.backend.payload.request.UserAddressRequest;
import org.backend.repository.AddressRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

	private final AddressRepository addressRepository;
	private final UserService userService;

	@Override
	public Set<Address> saveUserAddress(UserAddressRequest addressRequest) {
		Address address = addressRepository.save(new Address(addressRequest));
		User user = userService.getUser(addressRequest.getUserId());
		Set<Address> addresses = user.getAddresses();
		addresses.add(address);
		user.setAddresses(addresses);
		userService.updateUser(user);

		return addresses;
	}

	@Override
	public Set<Address> getUserAddresses(long id) {
		User user = userService.getUser(id);
		return user.getAddresses();
	}

	@Override
	public Set<Address> deleteUserAddress(long userId, long addressId) {
		User user = userService.getUser(userId);
		Address address = addressRepository.findById(addressId).orElseThrow(() -> new AddressNotFoundException(String.format("Address (ID=%d) not found", addressId)));
		user.getAddresses().remove(address);
		userService.updateUser(user);
		return user.getAddresses();
	}

	@Override
	public Optional<Address> getAddressById(long id) {
		return addressRepository.findById(id);
	}
}
