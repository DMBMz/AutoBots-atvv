package com.autobots.automanager.entidades;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.PrePersist;

import org.springframework.hateoas.RepresentationModel;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Servico extends RepresentationModel<Servico> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false)
	private String nome;
	@Column(nullable = false)
	private double valor;
	@Column
	private String descricao;
	@Column(nullable = false)
	private Date cadastro = new Date();

	@PrePersist
	public void prePersist() {
		if (cadastro == null) {
			cadastro = new Date();
		}
	}

	@Override
	public boolean equals(Object obj) {
		return this == obj || (obj instanceof Servico && id != null && id.equals(((Servico) obj).getId()));
	}

	@Override
	public int hashCode() {
		return 31;
	}
}
