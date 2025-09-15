package org.backend.service;

import org.backend.model.Brand;
import org.backend.payload.request.BrandRequest;

import java.util.List;

public interface BrandService {

	Brand save(BrandRequest brandRequest);

	void delete(long id);

	List<Brand> findAll();

	Brand findById(long id);
}
