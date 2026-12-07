package com.autobots.automanager.controles;

import java.util.ArrayList;
import java.util.Date;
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
import com.autobots.automanager.entidades.Usuario;
import com.autobots.automanager.entidades.Veiculo;
import com.autobots.automanager.entidades.Venda;
import com.autobots.automanager.modelos.AdicionadorLinkVenda;
import com.autobots.automanager.modelos.EmpresaSelecionador;
import com.autobots.automanager.modelos.VendaAtualizador;
import com.autobots.automanager.modelos.VendaSelecionador;
import com.autobots.automanager.repositorios.EmpresaRepositorio;
import com.autobots.automanager.repositorios.UsuarioRepositorio;
import com.autobots.automanager.repositorios.VeiculoRepositorio;
import com.autobots.automanager.repositorios.VendaRepositorio;
import com.autobots.automanager.seguranca.AutorizadorRegras;

@RestController
public class VendaControle {

	@Autowired
	private VendaRepositorio repositorio;

	@Autowired
	private EmpresaRepositorio empresaRepositorio;

	@Autowired
	private UsuarioRepositorio usuarioRepositorio;

	@Autowired
	private VeiculoRepositorio veiculoRepositorio;

	@Autowired
	private VendaSelecionador selecionador;

	@Autowired
	private EmpresaSelecionador empresaSelecionador;

	@Autowired
	private VendaAtualizador atualizador;

	@Autowired
	private AdicionadorLinkVenda adicionadorLink;

	@Autowired
	private AutorizadorRegras autorizadorRegras;

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR', 'CLIENTE')")
	@GetMapping("/venda/{id}")
	public ResponseEntity<Venda> obterVenda(@PathVariable long id) {
		if (!autorizadorRegras.podeLerVenda(id)) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		List<Venda> vendas = repositorio.findAll();
		Venda venda = selecionador.selecionar(vendas, id);
		if (venda == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		} else {
			adicionadorLink.adicionarLink(venda);
			return new ResponseEntity<>(venda, HttpStatus.FOUND);
		}
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR', 'CLIENTE')")
	@GetMapping("/vendas")
	public ResponseEntity<List<Venda>> obterVendas() {
		List<Venda> todas = repositorio.findAll();
		List<Venda> permitidas = new ArrayList<>();

		for (Venda v : todas) {
			if (autorizadorRegras.podeLerVenda(v.getId())) {
				permitidas.add(v);
			}
		}

		if (permitidas.isEmpty()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		} else {
			adicionadorLink.adicionarLink(permitidas);
			return new ResponseEntity<>(permitidas, HttpStatus.FOUND);
		}
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@PostMapping("/venda/cadastro")
	public ResponseEntity<?> cadastrarVenda(@RequestBody Venda venda) {
		if (!autorizadorRegras.podeCadastrarVenda(venda)) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		HttpStatus status = HttpStatus.CONFLICT;
		if (venda.getId() == null) {
			if (venda.getCadastro() == null) {
				venda.setCadastro(new Date());
			}
			repositorio.save(venda);
			status = HttpStatus.CREATED;
		}
		return new ResponseEntity<>(status);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE', 'VENDEDOR')")
	@PostMapping("/venda/cadastro/{empresaId}")
	public ResponseEntity<?> cadastrarVendaEmpresa(@PathVariable long empresaId, @RequestBody Venda venda) {
		if (!autorizadorRegras.podeCadastrarVenda(venda)) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Empresa empresa = empresaSelecionador.selecionar(empresaRepositorio.findAll(), empresaId);
		if (empresa == null) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (venda.getId() != null) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
		if (venda.getCadastro() == null) {
			venda.setCadastro(new Date());
		}
		empresa.getVendas().add(venda);
		empresaRepositorio.save(empresa);
		return new ResponseEntity<>(HttpStatus.CREATED);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
	@PutMapping("/venda/atualizar")
	public ResponseEntity<?> atualizarVenda(@RequestBody Venda atualizacao) {
		if (atualizacao.getId() == null) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
		if (!autorizadorRegras.podeModificarVenda(atualizacao.getId())) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Venda venda = repositorio.findById(atualizacao.getId()).orElse(null);
		if (venda != null) {
			atualizador.atualizar(venda, atualizacao);
			repositorio.save(venda);
			return new ResponseEntity<>(HttpStatus.OK);
		} else {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
	}

	private void desvincularERemoverVenda(Venda venda) {
		Long id = venda.getId();
		for (Empresa empresa : empresaRepositorio.findAll()) {
			if (empresa.getVendas().removeIf(v -> v.getId() != null && v.getId().equals(id))) {
				empresaRepositorio.save(empresa);
			}
		}
		for (Usuario usuario : usuarioRepositorio.findAll()) {
			if (usuario.getVendas().removeIf(v -> v.getId() != null && v.getId().equals(id))) {
				usuarioRepositorio.save(usuario);
			}
		}
		for (Veiculo veiculo : veiculoRepositorio.findAll()) {
			if (veiculo.getVendas().removeIf(v -> v.getId() != null && v.getId().equals(id))) {
				veiculoRepositorio.save(veiculo);
			}
		}
		venda.setCliente(null);
		venda.setFuncionario(null);
		venda.setVeiculo(null);
		venda.getMercadorias().clear();
		venda.getServicos().clear();
		repositorio.save(venda);
		repositorio.delete(venda);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
	@DeleteMapping("/venda/excluir")
	public ResponseEntity<?> excluirVenda(@RequestBody Venda exclusao) {
		if (exclusao.getId() == null) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
		if (!autorizadorRegras.podeModificarVenda(exclusao.getId())) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Venda venda = repositorio.findById(exclusao.getId()).orElse(null);
		if (venda != null) {
			desvincularERemoverVenda(venda);
			return new ResponseEntity<>(HttpStatus.OK);
		}
		return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
	@DeleteMapping("/venda/excluir/{id}")
	public ResponseEntity<?> excluirVendaPorId(@PathVariable long id) {
		if (!autorizadorRegras.podeModificarVenda(id)) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Venda venda = repositorio.findById(id).orElse(null);
		if (venda != null) {
			desvincularERemoverVenda(venda);
			return new ResponseEntity<>(HttpStatus.OK);
		}
		return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
	}
}
