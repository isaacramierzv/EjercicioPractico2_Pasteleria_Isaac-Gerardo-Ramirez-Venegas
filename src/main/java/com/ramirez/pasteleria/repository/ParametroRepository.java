/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ramirez.pasteleria.repository;

/**
 *
 * @author izaac
 */
import com.ramirez.pasteleria.domain.Parametro;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParametroRepository extends JpaRepository<Parametro, Long> {

    Optional<Parametro> findByClave(String clave);

    boolean existsByClave(String clave);
}