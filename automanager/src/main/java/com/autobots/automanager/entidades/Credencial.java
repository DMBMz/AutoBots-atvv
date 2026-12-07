package com.autobots.automanager.entidades;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;

import org.springframework.hateoas.RepresentationModel;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@JsonTypeInfo(use = JsonTypeInfo.Id.DEDUCTION)
@JsonSubTypes({
	@JsonSubTypes.Type(CredencialUsuarioSenha.class),
	@JsonSubTypes.Type(CredencialCodigoBarra.class)
})
public abstract class Credencial extends RepresentationModel<Credencial> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false)
	private Date criacao = new Date();
	@Column
	private Date ultimoAcesso;
	@Column(nullable = false)
	private boolean inativo;

	@javax.persistence.PrePersist
	public void prePersist() {
		if (criacao == null) {
			criacao = new Date();
		}
	}

	@Override
	public boolean equals(Object obj) {
		return this == obj || (obj instanceof Credencial && id != null && id.equals(((Credencial) obj).getId()));
	}

	@Override
	public int hashCode() {
		return 31;
	}
}

