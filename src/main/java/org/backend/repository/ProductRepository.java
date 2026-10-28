package org.backend.repository;

import org.backend.model.Product;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
	@EntityGraph(value = "Product.withBrandAndSubcategoryAndPictures", type = EntityGraph.EntityGraphType.LOAD)
	@NonNull
	Page<Product> findAll(@NonNull Pageable pageable);

	@EntityGraph(value = "Product.withBrandAndSubcategoryAndPictures", type = EntityGraph.EntityGraphType.LOAD)
	Page<Product> findAllByListedTrue(Pageable pageable);

	@EntityGraph(value = "Product.withBrandAndSubcategoryAndPictures", type = EntityGraph.EntityGraphType.LOAD)
	@NonNull
	Optional<Product> findById(@NonNull Long id);

	@EntityGraph(value = "Product.withBrandAndSubcategoryAndPictures", type = EntityGraph.EntityGraphType.LOAD)
	@Query("""
		SELECT product
		FROM Product product
		WHERE product.listed = TRUE
			AND (:search IS NULL OR LOWER(CONCAT(product.brand.name, ' ', product.name)) LIKE LOWER(CONCAT('%', :search, '%')))
			AND (:categoryId IS NULL OR product.category.id = :categoryId)
			AND (:brandId IS NULL OR product.brand.id = :brandId)
			AND (:featured IS NULL OR product.featured = :featured)
		ORDER BY CONCAT(product.brand.name, product.name)
	""")
	Page<Product> search(Long categoryId, Long brandId, String search, Boolean featured, Pageable pageable);

	@EntityGraph(value = "Product.withBrandAndSubcategoryAndPictures", type = EntityGraph.EntityGraphType.LOAD)
	@Query("""
		SELECT product
		FROM Product product
		WHERE product.brand.id = :brandId
			AND LOWER(CONCAT(product.brand.name, ' ', product.name)) LIKE LOWER(CONCAT('%', :search, '%'))
			AND product.listed = TRUE
		ORDER BY product.name
	""")
	Page<Product> searchWithBrand(Long brandId, String search, Pageable pageable);

	@EntityGraph(value = "Product.withBrandAndSubcategoryAndPictures", type = EntityGraph.EntityGraphType.LOAD)
	Page<Product> getProductsByFeaturedTrue(Pageable pageable);

	@EntityGraph(value = "Product.withBrandAndSubcategoryAndPictures", type = EntityGraph.EntityGraphType.LOAD)
	List<Product> getAllByFeaturedTrue(Limit limit);

	@Query("""
		SELECT CONCAT(brand.name, ' ', product.name) AS name
		FROM Product product
		JOIN product.brand brand
		WHERE product.id = :id
	""")
	String getFullProductName(@Param("id") long id);
}
