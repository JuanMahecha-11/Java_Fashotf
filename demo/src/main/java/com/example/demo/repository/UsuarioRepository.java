package com.example.demo.repository;

import com.example.demo.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByCorreoIgnoreCase(String correo);
    boolean existsByCorreoIgnoreCase(String correo);
    boolean existsByCorreoIgnoreCaseAndIdNot(String correo, Long id);
    long countByRol_Id(Long roleId);

    @EntityGraph(attributePaths = "rol")
    java.util.List<Usuario> findAllByOrderByIdDesc();

    @Query("""
            select r.tipoRol, count(u.id)
            from Role r left join Usuario u on u.rol = r
            group by r.id, r.tipoRol order by r.tipoRol
            """)
    java.util.List<Object[]> summarizeByRole();
}
