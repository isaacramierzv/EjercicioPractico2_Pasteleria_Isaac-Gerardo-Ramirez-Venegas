/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ramirez.pasteleria.repository;

/**
 *
 * @author izaac
 */
import com.ramirez.pasteleria.domain.CategoriaPostre;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaPostreRepository extends JpaRepository<CategoriaPostre, Long> {
}
