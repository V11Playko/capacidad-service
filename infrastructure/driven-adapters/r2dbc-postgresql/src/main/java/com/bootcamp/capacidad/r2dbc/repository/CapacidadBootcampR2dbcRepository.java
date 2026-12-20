package com.bootcamp.capacidad.r2dbc.repository;

import com.bootcamp.capacidad.r2dbc.entity.CapacidadBootcampEntity;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface CapacidadBootcampR2dbcRepository extends ReactiveCrudRepository<CapacidadBootcampEntity, Long>,
        ReactiveQueryByExampleExecutor<CapacidadBootcampEntity> {

    Flux<CapacidadBootcampEntity> findByIdBootcampIn(List<Long> idsBootcamp);

    @Query("""
            SELECT id_bootcamp FROM capacidad_bootcamp
            GROUP BY id_bootcamp
            ORDER BY COUNT(*) ASC, id_bootcamp ASC
            LIMIT :size OFFSET :offset
            """)
    Flux<Long> findIdsBootcampOrdenadosPorCantidadAsc(@Param("size") int size, @Param("offset") long offset);

    @Query("""
            SELECT id_bootcamp FROM capacidad_bootcamp
            GROUP BY id_bootcamp
            ORDER BY COUNT(*) DESC, id_bootcamp ASC
            LIMIT :size OFFSET :offset
            """)
    Flux<Long> findIdsBootcampOrdenadosPorCantidadDesc(@Param("size") int size, @Param("offset") long offset);

    @Modifying
    @Query("DELETE FROM capacidad_bootcamp WHERE id_bootcamp = :idBootcamp")
    Mono<Integer> deleteByBootcamp(@Param("idBootcamp") Long idBootcamp);

    @Query("SELECT DISTINCT id_capacidad FROM capacidad_bootcamp WHERE id_capacidad IN (:idsCapacidad)")
    Flux<Long> findIdsCapacidadConVinculo(@Param("idsCapacidad") List<Long> idsCapacidad);
}
