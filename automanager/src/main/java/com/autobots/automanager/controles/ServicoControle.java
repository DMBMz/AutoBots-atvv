package com.autobots.automanager.controles;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.automanager.entidades.Empresa;
import com.autobots.automanager.entidades.Servico;
import com.autobots.automanager.entidades.Venda;
import com.autobots.automanager.modelos.AdicionadorLinkServico;
import com.autobots.automanager.modelos.EmpresaSelecionador;
import com.autobots.automanager.modelos.ServicoAtualizador;
import com.autobots.automanager.modelos.ServicoSelecionador;
import com.autobots.automanager.repositorios.EmpresaRepositorio;
import com.autobots.automanager.repositorios.ServicoRepositorio;
import com.autobots.automanager.repositorios.VendaRepositorio;
import com.autobots.automanager.seguranca.AutorizadorRegras;

@RestController
public class ServicoControle {

	@Autowired
	private ServicoRepositorio repositorio;

	@Autowired
	private EmpresaRepositorio empresaRepositorio;

	@Autowired
	private VendaRepositorio vendaRepositorio;

	@Autowired
	private ServicoSelecionador selecionador;

	@Autowired
	private EmpresaSelecionador empresaSelecionador;

	@Autowired
	private ServicoAtualizador atualizador;

	@Autowired
	private AdicionadorLinkServico adicionadorLink;

	@Autowired
	private AutorizadorRegras autorizadorRegras;

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@GetMapping("/servico/{id}")
	public ResponseEntity<Servico> obterServico(@PathVariable long id) {
		if (!autorizadorRegras.podeLerServicosEMercadorias()) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		List<Servico> servicos = repositorio.findAll();
		Servico servico = selecionador.selecionar(servicos, id);
		if (servico == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		} else {
			adicionadorLink.adicionarLink(servico);
			return new ResponseEntity<>(servico, HttpStatus.FOUND);
		}
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@GetMapping("/servicos")
	public ResponseEntity<List<Servico>> obterServicos() {
		if (!autorizadorRegras.podeLerServicosEMercadorias()) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		List<Servico> servicos = repositorio.findAll();
		if (servicos.isEmpty()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		} else {
			adicionadorLink.adicionarLink(servicos);
			return new ResponseEntity<>(servicos, HttpStatus.FOUND);
		}
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
	@PostMapping("/servico/cadastro")
	public ResponseEntity<?> cadastrarServico(@RequestBody Servico servico) {
		if (!autorizadorRegras.podeModificarServicosEMercadorias()) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		HttpStatus status = HttpStatus.CONFLICT;
		if (servico.getId() == null) {
			repositorio.save(servico);
			status = HttpStatus.CREATED;
		}
		return new ResponseEntity<>(status);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
	@PostMapping("/servico/cadastro/{empresaId}")
	public ResponseEntity<?> cadastrarServicoEmpresa(@PathVariable long empresaId, @RequestBody Servico servico) {
		if (!autorizadorRegras.podeModificarServicosEMercadorias()) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Empresa empresa = empresaSelecionador.selecionar(empresaRepositorio.findAll(), empresaId);
		if (empresa == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (servico.getId() != null) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
		empresa.getServicos().add(servico);
		empresaRepositorio.save(empresa);
		return new ResponseEntity<>(HttpStatus.CREATED);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
	@PutMapping("/servico/atualizar")
	public ResponseEntity<?> atualizarServico(@RequestBody Servico atualizacao) {
		if (!autorizadorRegras.podeModificarServicosEMercadorias()) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		HttpStatus status = HttpStatus.CONFLICT;
		if (atualizacao.getId() != null) {
			Servico servico = repositorio.findById(atualizacao.getId()).orElse(null);
			if (servico != null) {
				atualizador.atualizar(servico, atualizacao);
				repositorio.save(servico);
				status = HttpStatus.OK;
			} else {
				status = HttpStatus.BAD_REQUEST;
			}
		} else {
			status = HttpStatus.BAD_REQUEST;
		}
		return new ResponseEntity<>(status);
	}

	private void desvincularERemoverServico(Servico servico) {
		Long id = servico.getId();
		for (Empresa empresa : empresaRepositorio.findAll()) {
			if (empresa.getServicos().removeIf(s -> s.getId() != null && s.getId().equals(id))) {
				empresaRepositorio.save(empresa);
			}
		}
		for (Venda venda : vendaRepositorio.findAll()) {
			if (venda.getServicos().removeIf(s -> s.getId() != null && s.getId().equals(id))) {
				vendaRepositorio.save(venda);
			}
		}
		repositorio.delete(servico);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
	@DeleteMapping("/servico/excluir")
	public ResponseEntity<?> excluirServico(@RequestBody Servico exclusao) {
		if (!autorizadorRegras.podeModificarServicosEMercadorias()) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		HttpStatus status = HttpStatus.BAD_REQUEST;
		if (exclusao.getId() != null) {
			Servico servico = repositorio.findById(exclusao.getId()).orElse(null);
			if (servico != null) {
				desvincularERemoverServico(servico);
				status = HttpStatus.OK;
			}
		}
		return new ResponseEntity<>(status);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
	@DeleteMapping("/servico/excluir/{id}")
	public ResponseEntity<?> excluirServicoPorId(@PathVariable long id) {
		if (!autorizadorRegras.podeModificarServicosEMercadorias()) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		HttpStatus status = HttpStatus.BAD_REQUEST;
		Servico servico = repositorio.findById(id).orElse(null);
		if (servico != null) {
			desvincularERemoverServico(servico);
			status = HttpStatus.OK;
		}
		return new ResponseEntity<>(status);
	}
}
