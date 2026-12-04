/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ramirez.pasteleria.repository;

/**
 *
 * @author izaac
 */
import com.ramirez.pasteleria.domain.Postre;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostreRepository extends JpaRepository<Postre, Long> {

    // Catálogo: solo postres activos
    List<Postre> findByActivoTrueOrderByNombreAsc();

    // Consulta 1: derivada
    List<Postre> findByCategoriaIdAndActivoTrueOrderByNombreAsc(Long categoriaId);

    // Consulta 2: JPQL
    @Query("SELECT p FROM Postre p WHERE p.existencias > 0 " +
           "AND p.precio BETWEEN :min AND :max ORDER BY p.nombre")
    List<Postre> buscarPorRangoPrecio(@Param("min") BigDecimal min,
                                      @Param("max") BigDecimal max);
}