package org.backend.repository;

import org.backend.model.Brand;
import org.backend.model.Product;
import org.backend.model.SubCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
	public Page<Product> findAllByNameLike(String productName, Pageable pageable);

	public Page<Product> findAllByCategory(SubCategory category, Pageable pageable);

	public Page<Product> findAllByBrand(Brand brand, Pageable pageable);
}
