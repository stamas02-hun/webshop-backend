package org.backend.repository;

import org.backend.model.Brand;
import org.backend.model.Product;
import org.backend.model.SubCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
	@Query("""
		SELECT product
		FROM Product product
		WHERE LOWER(CONCAT(product.brand.name, ' ', product.name)) LIKE LOWER(CONCAT('%', :search, '%'))
		ORDER BY CONCAT(product.brand.name, product.name)
	""")
	public Page<Product> searchByBrandAndOrName(String search, Pageable pageable);

	public Page<Product> findAllByCategory(SubCategory category, Pageable pageable);

	@Query("""
		SELECT product
		FROM Product product
		WHERE product.category.id = :categoryId AND LOWER(CONCAT(product.brand.name, ' ', product.name)) LIKE LOWER(CONCAT('%', :search, '%'))
		ORDER BY CONCAT(product.brand.name, product.name)
	""")
	public Page<Product> searchWithCategory(long categoryId, String search, Pageable pageable);

	public Page<Product> findAllByBrand_Id(Long brandId, Pageable pageable);

	@Query("""
		SELECT product
		FROM Product product
		WHERE product.brand.id = :brandId AND LOWER(CONCAT(product.brand.name, ' ', product.name)) LIKE LOWER(CONCAT('%', :search, '%'))
		ORDER BY product.name
	""")
	public Page<Product> searchWithBrand(Long brandId, String search, Pageable pageable);
}
