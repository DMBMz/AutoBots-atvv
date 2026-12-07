package com.autobots.automanager;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.autobots.automanager.entidades.CredencialUsuarioSenha;
import com.autobots.automanager.entidades.Documento;
import com.autobots.automanager.entidades.Email;
import com.autobots.automanager.entidades.Empresa;
import com.autobots.automanager.entidades.Endereco;
import com.autobots.automanager.entidades.Mercadoria;
import com.autobots.automanager.entidades.Servico;
import com.autobots.automanager.entidades.Telefone;
import com.autobots.automanager.entidades.Usuario;
import com.autobots.automanager.entidades.Veiculo;
import com.autobots.automanager.entidades.Venda;
import com.autobots.automanager.enumeracoes.PerfilUsuario;
import com.autobots.automanager.enumeracoes.TipoDocumento;
import com.autobots.automanager.enumeracoes.TipoVeiculo;
import com.autobots.automanager.repositorios.EmpresaRepositorio;

@SpringBootApplication
public class AutomanagerApplication implements CommandLineRunner {

	@Autowired
	private EmpresaRepositorio repositorioEmpresa;

	public static void main(String[] args) {
		SpringApplication.run(AutomanagerApplication.class, args);
	}

	private Date data(int ano, int mes, int dia) {
		return Date.from(LocalDate.of(ano, mes, dia).atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant());
	}

	@Override
	public void run(String... args) throws Exception {

		System.out.println("EasterEgg: Oi Prof. Gerson :) ");

		BCryptPasswordEncoder codificador = new BCryptPasswordEncoder();

		// =========================================================================
		// EMPRESA 1: TOYOTA (Unidade São Paulo)
		// =========================================================================
		Empresa toyota = new Empresa();
		toyota.setRazaoSocial("Car service toyota ltda");
		toyota.setNomeFantasia("Car service manutenção veicular - Toyota SP");
		toyota.setCadastro(data(2025, 1, 10));

		Endereco enderecoToyota = new Endereco();
		enderecoToyota.setEstado("São Paulo");
		enderecoToyota.setCidade("São Paulo");
		enderecoToyota.setBairro("Centro");
		enderecoToyota.setRua("Av. São João");
		enderecoToyota.setNumero("1000");
		enderecoToyota.setCodigoPostal("01035-000");
		toyota.setEndereco(enderecoToyota);

		Telefone telefoneToyota = new Telefone();
		telefoneToyota.setDdd("011");
		telefoneToyota.setNumero("986454527");
		toyota.getTelefones().add(telefoneToyota);

		// 1. Usuário Administrador (Toyota)
		Usuario administrador = new Usuario();
		administrador.setNome("Administrador do Sistema");
		administrador.setNomeSocial("Admin Toyota");
		administrador.getPerfis().add(PerfilUsuario.ADMINISTRADOR);

		Email emailAdmin = new Email();
		emailAdmin.setEndereco("admin@toyota.com");
		administrador.getEmails().add(emailAdmin);

		Telefone telAdmin = new Telefone();
		telAdmin.setDdd("011");
		telAdmin.setNumero("991112222");
		administrador.getTelefones().add(telAdmin);

		CredencialUsuarioSenha credencialAdmin = new CredencialUsuarioSenha();
		credencialAdmin.setInativo(false);
		credencialAdmin.setNomeUsuario("admin");
		credencialAdmin.setSenha(codificador.encode("123456"));
		credencialAdmin.setCriacao(data(2025, 1, 10));
		credencialAdmin.setUltimoAcesso(new Date());
		administrador.getCredenciais().add(credencialAdmin);

		Documento cpfAdmin = new Documento();
		cpfAdmin.setDataEmissao(data(2015, 5, 1));
		cpfAdmin.setNumero("11122233344");
		cpfAdmin.setTipo(TipoDocumento.CPF);
		administrador.getDocumentos().add(cpfAdmin);

		Endereco enderecoAdmin = new Endereco();
		enderecoAdmin.setEstado("São Paulo");
		enderecoAdmin.setCidade("São Paulo");
		enderecoAdmin.setBairro("Morumbi");
		enderecoAdmin.setRua("Av. Morumbi");
		enderecoAdmin.setNumero("100");
		enderecoAdmin.setCodigoPostal("05650-000");
		administrador.setEndereco(enderecoAdmin);

		toyota.getUsuarios().add(administrador);

		// 2. Usuário Gerente (Toyota)
		Usuario gerente = new Usuario();
		gerente.setNome("Carlos Silva");
		gerente.setNomeSocial("Gerente Carlos");
		gerente.getPerfis().add(PerfilUsuario.GERENTE);

		Email emailGerente = new Email();
		emailGerente.setEndereco("gerente@toyota.com");
		gerente.getEmails().add(emailGerente);

		Telefone telGerente = new Telefone();
		telGerente.setDdd("011");
		telGerente.setNumero("992223333");
		gerente.getTelefones().add(telGerente);

		CredencialUsuarioSenha credencialGerente = new CredencialUsuarioSenha();
		credencialGerente.setInativo(false);
		credencialGerente.setNomeUsuario("gerente");
		credencialGerente.setSenha(codificador.encode("123456"));
		credencialGerente.setCriacao(data(2025, 2, 1));
		credencialGerente.setUltimoAcesso(new Date());
		gerente.getCredenciais().add(credencialGerente);

		Documento cpfGerente = new Documento();
		cpfGerente.setDataEmissao(data(2016, 4, 15));
		cpfGerente.setNumero("55566677788");
		cpfGerente.setTipo(TipoDocumento.CPF);
		gerente.getDocumentos().add(cpfGerente);

		Endereco enderecoGerente = new Endereco();
		enderecoGerente.setEstado("São Paulo");
		enderecoGerente.setCidade("São Paulo");
		enderecoGerente.setBairro("Pinheiros");
		enderecoGerente.setRua("Rua dos Pinheiros");
		enderecoGerente.setNumero("200");
		enderecoGerente.setCodigoPostal("05422-000");
		gerente.setEndereco(enderecoGerente);

		toyota.getUsuarios().add(gerente);

		// 3. Usuário Vendedor (Toyota)
		Usuario vendedor = new Usuario();
		vendedor.setNome("Pedro Alcântara de Bragança e Bourbon");
		vendedor.setNomeSocial("Dom Pedro Vendedor");
		vendedor.getPerfis().add(PerfilUsuario.VENDEDOR);

		Email emailVendedor = new Email();
		emailVendedor.setEndereco("vendedor@toyota.com");
		vendedor.getEmails().add(emailVendedor);

		Endereco enderecoVendedor = new Endereco();
		enderecoVendedor.setEstado("São Paulo");
		enderecoVendedor.setCidade("São Paulo");
		enderecoVendedor.setBairro("Jardins");
		enderecoVendedor.setRua("Av. São Gabriel");
		enderecoVendedor.setNumero("45");
		enderecoVendedor.setCodigoPostal("01435-001");
		vendedor.setEndereco(enderecoVendedor);

		Telefone telefoneVendedor = new Telefone();
		telefoneVendedor.setDdd("011");
		telefoneVendedor.setNumero("9854633728");
		vendedor.getTelefones().add(telefoneVendedor);

		Documento cpfVendedor = new Documento();
		cpfVendedor.setDataEmissao(data(2018, 3, 20));
		cpfVendedor.setNumero("856473819229");
		cpfVendedor.setTipo(TipoDocumento.CPF);
		vendedor.getDocumentos().add(cpfVendedor);

		CredencialUsuarioSenha credencialVendedor = new CredencialUsuarioSenha();
		credencialVendedor.setInativo(false);
		credencialVendedor.setNomeUsuario("vendedor");
		credencialVendedor.setSenha(codificador.encode("123456"));
		credencialVendedor.setCriacao(data(2025, 3, 1));
		credencialVendedor.setUltimoAcesso(new Date());
		vendedor.getCredenciais().add(credencialVendedor);

		toyota.getUsuarios().add(vendedor);

		// 4. Usuário Cliente 1 (Toyota)
		Usuario cliente = new Usuario();
		cliente.setNome("Maria Leopoldina de Habsburgo");
		cliente.setNomeSocial("Dona Leopoldina");
		cliente.getPerfis().add(PerfilUsuario.CLIENTE);

		Email emailCliente = new Email();
		emailCliente.setEndereco("cliente@toyota.com");
		cliente.getEmails().add(emailCliente);

		Telefone telCliente = new Telefone();
		telCliente.setDdd("012");
		telCliente.setNumero("997778888");
		cliente.getTelefones().add(telCliente);

		Documento cpfCliente = new Documento();
		cpfCliente.setDataEmissao(data(2017, 6, 12));
		cpfCliente.setNumero("12584698533");
		cpfCliente.setTipo(TipoDocumento.CPF);
		cliente.getDocumentos().add(cpfCliente);

		CredencialUsuarioSenha credencialCliente = new CredencialUsuarioSenha();
		credencialCliente.setInativo(false);
		credencialCliente.setNomeUsuario("cliente");
		credencialCliente.setSenha(codificador.encode("123456"));
		credencialCliente.setCriacao(data(2025, 4, 1));
		credencialCliente.setUltimoAcesso(new Date());
		cliente.getCredenciais().add(credencialCliente);

		Endereco enderecoCliente = new Endereco();
		enderecoCliente.setEstado("São Paulo");
		enderecoCliente.setCidade("São José dos Campos");
		enderecoCliente.setBairro("Centro");
		enderecoCliente.setRua("Av. Dr. Nelson D'Ávila");
		enderecoCliente.setNumero("50");
		enderecoCliente.setCodigoPostal("12245-070");
		cliente.setEndereco(enderecoCliente);

		Veiculo veiculoToyota1 = new Veiculo();
		veiculoToyota1.setPlaca("ABC-0000");
		veiculoToyota1.setModelo("corolla-cross");
		veiculoToyota1.setTipo(TipoVeiculo.SUV);
		veiculoToyota1.setProprietario(cliente);
		cliente.getVeiculos().add(veiculoToyota1);

		toyota.getUsuarios().add(cliente);

		// 5. Usuário Cliente 2 (Toyota)
		Usuario cliente2 = new Usuario();
		cliente2.setNome("José Bonifácio de Andrada");
		cliente2.setNomeSocial("Bonifácio");
		cliente2.getPerfis().add(PerfilUsuario.CLIENTE);

		Email emailCliente2 = new Email();
		emailCliente2.setEndereco("bonifacio@toyota.com");
		cliente2.getEmails().add(emailCliente2);

		Telefone telCliente2 = new Telefone();
		telCliente2.setDdd("011");
		telCliente2.setNumero("988887777");
		cliente2.getTelefones().add(telCliente2);

		Documento cpfCliente2 = new Documento();
		cpfCliente2.setDataEmissao(data(2019, 8, 5));
		cpfCliente2.setNumero("32165498700");
		cpfCliente2.setTipo(TipoDocumento.CPF);
		cliente2.getDocumentos().add(cpfCliente2);

		CredencialUsuarioSenha credencialCliente2 = new CredencialUsuarioSenha();
		credencialCliente2.setInativo(false);
		credencialCliente2.setNomeUsuario("cliente2");
		credencialCliente2.setSenha(codificador.encode("123456"));
		credencialCliente2.setCriacao(data(2025, 5, 10));
		credencialCliente2.setUltimoAcesso(new Date());
		cliente2.getCredenciais().add(credencialCliente2);

		Endereco enderecoCliente2 = new Endereco();
		enderecoCliente2.setEstado("São Paulo");
		enderecoCliente2.setCidade("Campinas");
		enderecoCliente2.setBairro("Cambuí");
		enderecoCliente2.setRua("Rua Coronel Quirino");
		enderecoCliente2.setNumero("310");
		enderecoCliente2.setCodigoPostal("13025-001");
		cliente2.setEndereco(enderecoCliente2);

		Veiculo veiculoToyota2 = new Veiculo();
		veiculoToyota2.setPlaca("TOY-2026");
		veiculoToyota2.setModelo("hilux-srx");
		veiculoToyota2.setTipo(TipoVeiculo.PICKUP);
		veiculoToyota2.setProprietario(cliente2);
		cliente2.getVeiculos().add(veiculoToyota2);

		toyota.getUsuarios().add(cliente2);

		// Mercadorias (Toyota)
		Mercadoria rodaLigaLeve = new Mercadoria();
		rodaLigaLeve.setCadastro(data(2026, 1, 15));
		rodaLigaLeve.setFabricao(data(2025, 11, 1));
		rodaLigaLeve.setNome("Roda de liga leve modelo toyota etios");
		rodaLigaLeve.setValidade(data(2030, 11, 1));
		rodaLigaLeve.setQuantidade(30);
		rodaLigaLeve.setValor(300.0);
		rodaLigaLeve.setDescricao("Roda de liga leve original de fábrica da toyota para modelos do tipo hatch");
		toyota.getMercadorias().add(rodaLigaLeve);

		Mercadoria oleoMotor = new Mercadoria();
		oleoMotor.setCadastro(data(2026, 2, 10));
		oleoMotor.setFabricao(data(2025, 12, 1));
		oleoMotor.setNome("Óleo de motor Toyota Genuine Motor Oil 5W30");
		oleoMotor.setValidade(data(2028, 12, 1));
		oleoMotor.setQuantidade(100);
		oleoMotor.setValor(65.0);
		oleoMotor.setDescricao("Óleo sintético original homologado Toyota");
		toyota.getMercadorias().add(oleoMotor);

		// Mercadoria indisponível (quantidade = 0) para validar filtro de disponíveis no catálogo
		Mercadoria filtroEsgotado = new Mercadoria();
		filtroEsgotado.setCadastro(data(2026, 1, 20));
		filtroEsgotado.setFabricao(data(2025, 10, 1));
		filtroEsgotado.setNome("Filtro de ar esportivo esgotado");
		filtroEsgotado.setValidade(data(2029, 10, 1));
		filtroEsgotado.setQuantidade(0);
		filtroEsgotado.setValor(120.0);
		filtroEsgotado.setDescricao("Item temporariamente indisponível em estoque");
		toyota.getMercadorias().add(filtroEsgotado);

		// Serviços (Toyota)
		Servico trocaRodas = new Servico();
		trocaRodas.setCadastro(data(2026, 1, 5));
		trocaRodas.setDescricao("Troca das rodas do carro por novas");
		trocaRodas.setNome("Troca de rodas");
		trocaRodas.setValor(50.0);
		toyota.getServicos().add(trocaRodas);

		Servico alinhamento = new Servico();
		alinhamento.setCadastro(data(2026, 1, 5));
		alinhamento.setDescricao("Alinhamento das rodas do carro");
		alinhamento.setNome("Alinhamento de rodas");
		alinhamento.setValor(50.0);
		toyota.getServicos().add(alinhamento);

		Servico balanceamento = new Servico();
		balanceamento.setCadastro(data(2026, 1, 8));
		balanceamento.setDescricao("Balanceamento das rodas do carro");
		balanceamento.setNome("Balanceamento de rodas");
		balanceamento.setValor(30.0);
		toyota.getServicos().add(balanceamento);

		// Venda 1 (Toyota - Março/2026)
		Venda venda1 = new Venda();
		venda1.setCadastro(data(2026, 3, 15));
		venda1.setCliente(cliente);
		venda1.setFuncionario(vendedor);
		venda1.setIdentificacao("1234698745");
		venda1.setVeiculo(veiculoToyota1);
		venda1.getMercadorias().add(rodaLigaLeve);
		venda1.getServicos().add(trocaRodas);
		venda1.getServicos().add(alinhamento);
		veiculoToyota1.getVendas().add(venda1);
		toyota.getVendas().add(venda1);

		// Venda 2 (Toyota - Novembro/2026)
		Venda venda2 = new Venda();
		venda2.setCadastro(data(2026, 11, 20));
		venda2.setCliente(cliente2);
		venda2.setFuncionario(vendedor);
		venda2.setIdentificacao("1234698749");
		venda2.setVeiculo(veiculoToyota2);
		venda2.getMercadorias().add(oleoMotor);
		venda2.getServicos().add(balanceamento);
		veiculoToyota2.getVendas().add(venda2);
		toyota.getVendas().add(venda2);

		repositorioEmpresa.save(toyota);

		// =========================================================================
		// EMPRESA 2: VOLKSWAGEN (Unidade Rio de Janeiro)
		// =========================================================================
		Empresa volkswagen = new Empresa();
		volkswagen.setRazaoSocial("Volkswagen Auto Service Brasil Ltda");
		volkswagen.setNomeFantasia("Volkswagen Manutenção Veicular - RJ");
		volkswagen.setCadastro(data(2025, 6, 1));

		Endereco enderecoVw = new Endereco();
		enderecoVw.setEstado("Rio de Janeiro");
		enderecoVw.setCidade("Rio de Janeiro");
		enderecoVw.setBairro("Barra da Tijuca");
		enderecoVw.setRua("Av. das Américas");
		enderecoVw.setNumero("3500");
		enderecoVw.setCodigoPostal("22640-102");
		volkswagen.setEndereco(enderecoVw);

		Telefone telefoneVw = new Telefone();
		telefoneVw.setDdd("021");
		telefoneVw.setNumero("998765432");
		volkswagen.getTelefones().add(telefoneVw);

		// Gerente VW
		Usuario gerenteVw = new Usuario();
		gerenteVw.setNome("Fernanda Oliveira");
		gerenteVw.setNomeSocial("Gerente Fernanda VW");
		gerenteVw.getPerfis().add(PerfilUsuario.GERENTE);

		Email emailGerenteVw = new Email();
		emailGerenteVw.setEndereco("gerente@volkswagen.com");
		gerenteVw.getEmails().add(emailGerenteVw);

		Telefone telGerenteVw = new Telefone();
		telGerenteVw.setDdd("021");
		telGerenteVw.setNumero("993334444");
		gerenteVw.getTelefones().add(telGerenteVw);

		Documento cpfGerenteVw = new Documento();
		cpfGerenteVw.setDataEmissao(data(2016, 9, 10));
		cpfGerenteVw.setNumero("77788899900");
		cpfGerenteVw.setTipo(TipoDocumento.CPF);
		gerenteVw.getDocumentos().add(cpfGerenteVw);

		CredencialUsuarioSenha credGerenteVw = new CredencialUsuarioSenha();
		credGerenteVw.setInativo(false);
		credGerenteVw.setNomeUsuario("gerentevw");
		credGerenteVw.setSenha(codificador.encode("123456"));
		credGerenteVw.setCriacao(data(2025, 6, 1));
		credGerenteVw.setUltimoAcesso(new Date());
		gerenteVw.getCredenciais().add(credGerenteVw);

		Endereco endGerenteVw = new Endereco();
		endGerenteVw.setEstado("Rio de Janeiro");
		endGerenteVw.setCidade("Rio de Janeiro");
		endGerenteVw.setBairro("Botafogo");
		endGerenteVw.setRua("Rua Voluntários da Pátria");
		endGerenteVw.setNumero("120");
		endGerenteVw.setCodigoPostal("22270-010");
		gerenteVw.setEndereco(endGerenteVw);

		volkswagen.getUsuarios().add(gerenteVw);

		// Vendedor VW
		Usuario vendedorVw = new Usuario();
		vendedorVw.setNome("Lucas Mendes");
		vendedorVw.setNomeSocial("Lucas VW");
		vendedorVw.getPerfis().add(PerfilUsuario.VENDEDOR);

		Email emailVendedorVw = new Email();
		emailVendedorVw.setEndereco("vendedor@volkswagen.com");
		vendedorVw.getEmails().add(emailVendedorVw);

		Telefone telVendedorVw = new Telefone();
		telVendedorVw.setDdd("021");
		telVendedorVw.setNumero("994445555");
		vendedorVw.getTelefones().add(telVendedorVw);

		Documento cpfVendedorVw = new Documento();
		cpfVendedorVw.setDataEmissao(data(2019, 2, 14));
		cpfVendedorVw.setNumero("44455566677");
		cpfVendedorVw.setTipo(TipoDocumento.CPF);
		vendedorVw.getDocumentos().add(cpfVendedorVw);

		CredencialUsuarioSenha credVendedorVw = new CredencialUsuarioSenha();
		credVendedorVw.setInativo(false);
		credVendedorVw.setNomeUsuario("vendedorvw");
		credVendedorVw.setSenha(codificador.encode("123456"));
		credVendedorVw.setCriacao(data(2025, 6, 15));
		credVendedorVw.setUltimoAcesso(new Date());
		vendedorVw.getCredenciais().add(credVendedorVw);

		Endereco endVendedorVw = new Endereco();
		endVendedorVw.setEstado("Rio de Janeiro");
		endVendedorVw.setCidade("Niterói");
		endVendedorVw.setBairro("Icaraí");
		endVendedorVw.setRua("Rua Moreira César");
		endVendedorVw.setNumero("88");
		endVendedorVw.setCodigoPostal("24230-052");
		vendedorVw.setEndereco(endVendedorVw);

		volkswagen.getUsuarios().add(vendedorVw);

		// Cliente VW
		Usuario clienteVw = new Usuario();
		clienteVw.setNome("Beatriz Ferreira");
		clienteVw.setNomeSocial("Bia Ferreira");
		clienteVw.getPerfis().add(PerfilUsuario.CLIENTE);

		Email emailClienteVw = new Email();
		emailClienteVw.setEndereco("beatriz@volkswagen.com");
		clienteVw.getEmails().add(emailClienteVw);

		Telefone telClienteVw = new Telefone();
		telClienteVw.setDdd("021");
		telClienteVw.setNumero("995556666");
		clienteVw.getTelefones().add(telClienteVw);

		Documento cpfClienteVw = new Documento();
		cpfClienteVw.setDataEmissao(data(2020, 7, 22));
		cpfClienteVw.setNumero("99988877766");
		cpfClienteVw.setTipo(TipoDocumento.CPF);
		clienteVw.getDocumentos().add(cpfClienteVw);

		CredencialUsuarioSenha credClienteVw = new CredencialUsuarioSenha();
		credClienteVw.setInativo(false);
		credClienteVw.setNomeUsuario("clientevw");
		credClienteVw.setSenha(codificador.encode("123456"));
		credClienteVw.setCriacao(data(2025, 7, 1));
		credClienteVw.setUltimoAcesso(new Date());
		clienteVw.getCredenciais().add(credClienteVw);

		Endereco endClienteVw = new Endereco();
		endClienteVw.setEstado("Rio de Janeiro");
		endClienteVw.setCidade("Rio de Janeiro");
		endClienteVw.setBairro("Copacabana");
		endClienteVw.setRua("Av. Atlântica");
		endClienteVw.setNumero("1500");
		endClienteVw.setCodigoPostal("22021-000");
		clienteVw.setEndereco(endClienteVw);

		Veiculo veiculoVw = new Veiculo();
		veiculoVw.setPlaca("VWB-2026");
		veiculoVw.setModelo("t-cross-highline");
		veiculoVw.setTipo(TipoVeiculo.SUV);
		veiculoVw.setProprietario(clienteVw);
		clienteVw.getVeiculos().add(veiculoVw);

		volkswagen.getUsuarios().add(clienteVw);

		// Mercadorias VW
		Mercadoria pastilhaFreio = new Mercadoria();
		pastilhaFreio.setCadastro(data(2026, 3, 1));
		pastilhaFreio.setFabricao(data(2026, 1, 10));
		pastilhaFreio.setNome("Pastilha de freio dianteira original VW");
		pastilhaFreio.setValidade(data(2031, 1, 10));
		pastilhaFreio.setQuantidade(45);
		pastilhaFreio.setValor(240.0);
		pastilhaFreio.setDescricao("Jogo de pastilhas de freio dianteiras homologadas Volkswagen");
		volkswagen.getMercadorias().add(pastilhaFreio);

		Mercadoria velaIgnicao = new Mercadoria();
		velaIgnicao.setCadastro(data(2026, 4, 12));
		velaIgnicao.setFabricao(data(2026, 2, 1));
		velaIgnicao.setNome("Vela de ignição Iridium VW TSI");
		velaIgnicao.setValidade(data(2032, 2, 1));
		velaIgnicao.setQuantidade(60);
		velaIgnicao.setValor(95.0);
		velaIgnicao.setDescricao("Vela de ignição para motores 200 TSI e 250 TSI");
		volkswagen.getMercadorias().add(velaIgnicao);

		// Serviços VW
		Servico revisao20k = new Servico();
		revisao20k.setCadastro(data(2026, 2, 1));
		revisao20k.setNome("Revisão programada 20.000 km");
		revisao20k.setDescricao("Inspeção completa de 40 itens e scanner eletrônico VW");
		revisao20k.setValor(450.0);
		volkswagen.getServicos().add(revisao20k);

		Servico trocaPastilhas = new Servico();
		trocaPastilhas.setCadastro(data(2026, 2, 1));
		trocaPastilhas.setNome("Troca de pastilhas de freio");
		trocaPastilhas.setDescricao("Substituição das pastilhas e inspeção dos discos");
		trocaPastilhas.setValor(140.0);
		volkswagen.getServicos().add(trocaPastilhas);

		// Venda VW (Junho/2026)
		Venda vendaVw = new Venda();
		vendaVw.setCadastro(data(2026, 6, 10));
		vendaVw.setCliente(clienteVw);
		vendaVw.setFuncionario(vendedorVw);
		vendaVw.setIdentificacao("VW-2026-0001");
		vendaVw.setVeiculo(veiculoVw);
		vendaVw.getMercadorias().add(pastilhaFreio);
		vendaVw.getMercadorias().add(velaIgnicao);
		vendaVw.getServicos().add(revisao20k);
		vendaVw.getServicos().add(trocaPastilhas);
		veiculoVw.getVendas().add(vendaVw);
		volkswagen.getVendas().add(vendaVw);

		repositorioEmpresa.save(volkswagen);
	}
}
