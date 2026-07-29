package com.shortestpath.shortest_path_finder.persistence.repository;

import com.shortestpath.shortest_path_finder.persistence.entity.GraphEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository interface for GraphEntity.
 *
 * Spring Data JPA automatically generates the implementation
 * of this interface at runtime.
 *
 * By extending JpaRepository, this repository inherits a rich
 * set of CRUD (Create, Read, Update, Delete) operations without
 * requiring any manual implementation.
 *
 * Generic Parameters:
 * -------------------
 * GraphEntity
 *      The entity type managed by this repository.
 *
 * Long
 *      The type of the entity's primary key.
 */
public interface GraphRepository extends JpaRepository<GraphEntity, Long> {

    /*
     * No methods are needed for now.
     *
     * JpaRepository already provides:
     *
     * save(entity)
     * saveAll(entities)
     *
     * findById(id)
     * findAll()
     * existsById(id)
     *
     * delete(entity)
     * deleteById(id)
     * deleteAll()
     *
     * count()
     *
     * and many more.
     *
     * Later, if the application needs custom queries,
     * they can simply be declared here, for example:
     *
     * Optional<GraphEntity> findByName(String name);
     *
     * Spring Data JPA will automatically generate the
     * implementation based on the method name.
     */
}