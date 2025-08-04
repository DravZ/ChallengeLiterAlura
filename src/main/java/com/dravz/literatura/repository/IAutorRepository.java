package com.dravz.literatura.repository;

import com.dravz.literatura.model.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface IAutorRepository extends JpaRepository<Autor, Long> {

    Optional<Autor> findByNombre(String nombre);

    @Query("SELECT a FROM  Autor a WHERE a.anioFallecimiento > :anio AND a.anioNacimiento <= :anio ")
    List<Autor> findAutoresVivosHastaAnio(Integer anio);
}
