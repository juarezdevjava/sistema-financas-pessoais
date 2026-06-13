package com.jbsystem.core.model.categoria;

import com.jbsystem.core.model.enumeration.TipoCategoria;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity 
@Table(name = "categoria")
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString(onlyExplicitlyIncluded = true)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Categoria {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	@EqualsAndHashCode.Include
    @ToString.Include
    private Long id;

    @NotEmpty(message = "{nome.notempt}")
	@Column(name = "nome", nullable = false)
    @ToString.Include
    private String nome;
    
    private String descricao;

    @NotNull(message = "{categoria.tipo.notnull}")
	@Enumerated(EnumType.STRING)
	@Column(name="tipo_categoria")
    private TipoCategoria tipoCategoria;

}
