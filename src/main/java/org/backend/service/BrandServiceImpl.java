package org.backend.service;

import lombok.RequiredArgsConstructor;
import org.backend.exception.BrandNotFoundException;
import org.backend.model.Brand;
import org.backend.model.Picture;
import org.backend.payload.request.BrandRequest;
import org.backend.repository.BrandRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BrandServiceImpl implements BrandService {

	private final BrandRepository brandRepository;
	private final PictureServiceImpl pictureService;

	@Override
	public Brand save(BrandRequest brandRequest) {
		Brand brand = new Brand();
		Picture picture = pictureService.getPicture(brandRequest.getPictureId());

		brand.setName(brandRequest.getName());
		brand.setPicture(picture);
		return brandRepository.save(brand);
	}

	@Override
	public void delete(long id) {
		Brand brand = brandRepository.findById(id).orElseThrow(() -> new BrandNotFoundException("Brand (ID=" + id + ") not found"));
	}

	@Override
	public List<Brand> findAll() {
		return brandRepository.findAll();
	}

	@Override
	public Brand findById(long id) {
		return brandRepository.findById(id).orElseThrow(() -> new BrandNotFoundException("Brand (ID=" + id + ") not found"));
	}
}
