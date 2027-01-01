package com.quipux.colegio.models;

import jakarta.persistence.*;

// @Entity indica que esta clase es una entidad de JPA: sus objetos se guardan en la base de datos.
@Entity
// @Table asigna el nombre exacto de la tabla asociada.
@Table(name = "hechizos")
public class HechizoEntity {

    // @Id marca el identificador único y @GeneratedValue lo autogenera con IDENTITY (autoincremental).
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @Column obliga a que el nombre se guarde en la columna "nombre" y no acepte valores nulos.
    @Column(name = "nombre", nullable = false)
    private String nombre;
    private String tipoMagia; // Ejemplo: Fuego, Agua, Oscura
    private Integer nivelPoder;
    
    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTipoMagia() { return tipoMagia; }
    public void setTipoMagia(String tipoMagia) { this.tipoMagia = tipoMagia; }
    public Integer getNivelPoder() { return nivelPoder; }
    public void setNivelPoder(Integer nivelPoder) { this.nivelPoder = nivelPoder; }
}
