package org.backend.repository;

import org.backend.model.Product;
import org.backend.model.SubCategory;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
	@EntityGraph(value = "Product.withBrandAndSubcategoryAndPictures", type = EntityGraph.EntityGraphType.LOAD)
	@NonNull
	Page<Product> findAll(@NonNull Pageable pageable);

	@EntityGraph(value = "Product.withBrandAndSubcategoryAndPictures")
	Page<Product> findAllByListedTrue(Pageable pageable);

	@EntityGraph(value = "Product.withBrandAndSubcategoryAndPictures", type = EntityGraph.EntityGraphType.LOAD)
	@NonNull
	Optional<Product> findById(@NonNull Long id);

	@EntityGraph(value = "Product.withBrandAndSubcategoryAndPictures", type = EntityGraph.EntityGraphType.LOAD)
	@Query("""
		SELECT product
		FROM Product product
		WHERE LOWER(CONCAT(product.brand.name, ' ', product.name)) LIKE LOWER(CONCAT('%', :search, '%'))
			AND product.listed = TRUE
		ORDER BY CONCAT(product.brand.name, product.name)
	""")
	Page<Product> searchByBrandAndOrName(String search, Pageable pageable);

	@EntityGraph(value = "Product.withBrandAndSubcategoryAndPictures", type = EntityGraph.EntityGraphType.LOAD)
	Page<Product> findAllByCategory(SubCategory category, Pageable pageable);

	@EntityGraph(value = "Product.withBrandAndSubcategoryAndPictures")
	Page<Product> findAllByCategoryAndListedTrue(SubCategory category, Pageable pageable);

	@EntityGraph(value = "Product.withBrandAndSubcategoryAndPictures", type = EntityGraph.EntityGraphType.LOAD)
	@Query("""
		SELECT product
		FROM Product product
		WHERE product.category.id = :categoryId AND LOWER(CONCAT(product.brand.name, ' ', product.name)) LIKE LOWER(CONCAT('%', :search, '%'))
			AND product.listed = TRUE
		ORDER BY CONCAT(product.brand.name, product.name)
	""")
	Page<Product> searchWithCategory(long categoryId, String search, Pageable pageable);

	@EntityGraph(value = "Product.withBrandAndSubcategoryAndPictures", type = EntityGraph.EntityGraphType.LOAD)
	Page<Product> findAllByBrand_Id(Long brandId, Pageable pageable);

	@EntityGraph(value = "Product.withBrandAndSubcategoryAndPictures", type = EntityGraph.EntityGraphType.LOAD)
	Page<Product> findAllByBrand_IdAndListedTrue(Long brandId, Pageable pageable);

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
}
