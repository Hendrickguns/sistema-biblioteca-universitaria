package service;

import exception.AcessoNegadoException;
import exception.BibliotecaException;
import exception.EntidadeNaoEncontradaException;
import exception.RegraNegocioException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.*;

public class BibliotecaService {
    public static final double VALOR_MULTA_DIARIA = 2.00;

    private final Map<String, Livro> livrosPorIsbn = new HashMap<>();
    private final Map<String, Exemplar> exemplaresPorCodigo = new HashMap<>();
    private final Map<String, Usuario> usuariosPorMatricula = new HashMap<>();

    private final List<Emprestimo> emprestimos = new ArrayList<>();
    private final List<Reserva> reservas = new ArrayList<>();
    private final List<Multa> multas = new ArrayList<>();

    private int proximoIdEmprestimo = 1;
    private int proximoIdReserva = 1;
    private int proximoIdMulta = 1;

    private void exigirAdmin(Usuario operador) throws AcessoNegadoException {
        if (operador == null || !operador.podeGerenciarAcervo()) {
            throw new AcessoNegadoException(
                    "Operação restrita ao Bibliotecário/Administrador.");
        }
    }

    private Membro buscarMembroAutorizado(Usuario operador, String matriculaMembro)
            throws BibliotecaException {
        if (operador == null) {
            throw new AcessoNegadoException("Nenhum usuário autenticado.");
        }
        if (!operador.podeGerenciarAcervo() && !operador.getMatricula().equals(matriculaMembro)) {
            throw new AcessoNegadoException(
                    "Um membro só pode realizar esta operação para a própria matrícula.");
        }
        Usuario u = usuariosPorMatricula.get(matriculaMembro);
        if (!(u instanceof Membro)) {
            throw new EntidadeNaoEncontradaException(
                    "Membro com matrícula '" + matriculaMembro + "' não encontrado.");
        }
        return (Membro) u;
    }

    // Cadastro inicial do primeiro administrador (bootstrap do sistema)
    public void registrarAdministradorInicial(Bibliotecario admin) {
        usuariosPorMatricula.put(admin.getMatricula(), admin);
    }

    public Usuario buscarUsuario(String matricula) throws EntidadeNaoEncontradaException {
        Usuario u = usuariosPorMatricula.get(matricula);
        if (u == null) {
            throw new EntidadeNaoEncontradaException("Usuário '" + matricula + "' não encontrado.");
        }
        return u;
    }

    public Livro cadastrarLivro(Usuario operador, String isbn, String titulo, String autor)
            throws BibliotecaException {
        exigirAdmin(operador);
        if (livrosPorIsbn.containsKey(isbn)) {
            throw new RegraNegocioException("Já existe um livro cadastrado com o ISBN " + isbn + ".");
        }
        Livro livro = new Livro(isbn, titulo, autor);
        livrosPorIsbn.put(livro.getIsbn(), livro);
        return livro;
    }

    public Exemplar cadastrarExemplar(Usuario operador, String isbn, String codigoPatrimonio,
            EstadoConservacao estado) throws BibliotecaException {
        exigirAdmin(operador);
        Livro livro = livrosPorIsbn.get(isbn);
        if (livro == null) {
            throw new EntidadeNaoEncontradaException("Livro com ISBN '" + isbn + "' não encontrado.");
        }
        if (exemplaresPorCodigo.containsKey(codigoPatrimonio)) {
            throw new RegraNegocioException("Já existe exemplar com código de patrimônio " + codigoPatrimonio + ".");
        }
        Exemplar exemplar = new Exemplar(codigoPatrimonio, estado, livro);
        livro.adicionarExemplar(exemplar);
        exemplaresPorCodigo.put(exemplar.getCodigoPatrimonio(), exemplar);
        return exemplar;
    }

    public void cadastrarUsuario(Usuario operador, Usuario novoUsuario) throws BibliotecaException {
        exigirAdmin(operador);
        if (usuariosPorMatricula.containsKey(novoUsuario.getMatricula())) {
            throw new RegraNegocioException("Já existe usuário com matrícula " + novoUsuario.getMatricula() + ".");
        }
        usuariosPorMatricula.put(novoUsuario.getMatricula(), novoUsuario);
    }

    public void regularizarExemplar(Usuario operador, String codigoPatrimonio, EstadoConservacao novoEstado)
            throws BibliotecaException {
        exigirAdmin(operador);
        Exemplar ex = exemplaresPorCodigo.get(codigoPatrimonio);
        if (ex == null) {
            throw new EntidadeNaoEncontradaException("Exemplar '" + codigoPatrimonio + "' não encontrado.");
        }
        ex.regularizar(novoEstado);
    }

    public void marcarExemplarDanificado(Usuario operador, String codigoPatrimonio)
            throws BibliotecaException {
        exigirAdmin(operador);
        Exemplar ex = exemplaresPorCodigo.get(codigoPatrimonio);
        if (ex == null) {
            throw new EntidadeNaoEncontradaException("Exemplar '" + codigoPatrimonio + "' não encontrado.");
        }
        ex.marcarDanificado();
    }

    public List<Livro> consultarAcervo(String termo) {
        List<Livro> resultado = new ArrayList<>();
        String filtro = (termo == null) ? "" : termo.trim().toLowerCase();
        for (Livro livro : livrosPorIsbn.values()) {
            if (filtro.isEmpty()
                    || livro.getTitulo().toLowerCase().contains(filtro)
                    || livro.getAutor().toLowerCase().contains(filtro)
                    || livro.getIsbn().toLowerCase().contains(filtro)) {
                resultado.add(livro);
            }
        }
        return resultado;
    }

    public Emprestimo realizarEmprestimo(Usuario operador, String matriculaMembro,
            String codigoPatrimonio, LocalDate dataRetirada) throws BibliotecaException {
        Membro membro = buscarMembroAutorizado(operador, matriculaMembro);
        if (!membro.isCadastroValido()) {
            throw new RegraNegocioException("O membro não possui cadastro válido/ativo para empréstimos.");
        }
        if (!membro.podeRealizarNovoEmprestimo()) {
            throw new RegraNegocioException(
                    "Limite atingido: cada membro pode ter no máximo " + Membro.MAX_EMPRESTIMOS
                            + " empréstimos simultâneos ativos.");
        }

        Exemplar exemplar = exemplaresPorCodigo.get(codigoPatrimonio);
        if (exemplar == null) {
            throw new EntidadeNaoEncontradaException("Exemplar '" + codigoPatrimonio + "' não encontrado.");
        }
        if (!exemplar.podeSerEmprestado()) {
            throw new RegraNegocioException(
                    "Exemplar indisponível para empréstimo (Status: " + exemplar.getStatus()
                            + ", Conservação: " + exemplar.getEstadoConservacao() + ").");
        }

        Emprestimo emprestimo = new Emprestimo(proximoIdEmprestimo++, exemplar, membro, dataRetirada);
        exemplar.marcarEmprestado();
        membro.adicionarEmprestimoAtivo(emprestimo);
        emprestimos.add(emprestimo);
        return emprestimo;
    }

    public Multa registrarDevolucao(Usuario operador, int idEmprestimo, LocalDate dataDevolucao)
            throws BibliotecaException {
        Emprestimo alvo = null;
        for (Emprestimo emp : emprestimos) {
            if (emp.getId() == idEmprestimo) {
                alvo = emp;
                break;
            }
        }
        if (alvo == null) {
            throw new EntidadeNaoEncontradaException("Empréstimo #" + idEmprestimo + " não encontrado.");
        }
        if (!operador.podeGerenciarAcervo()
                && !operador.getMatricula().equals(alvo.getMembro().getMatricula())) {
            throw new AcessoNegadoException("Você não tem permissão para devolver o empréstimo de outro membro.");
        }

        alvo.registrarDevolucao(dataDevolucao);
        alvo.getExemplar().registrarDevolucao();
        alvo.getMembro().removerEmprestimoAtivo(alvo);

        long diasAtraso = alvo.calcularDiasAtraso();
        if (diasAtraso > 0) {
            double valor = diasAtraso * VALOR_MULTA_DIARIA;
            Multa multa = new Multa(proximoIdMulta++, alvo.getMembro(), alvo, valor);
            multas.add(multa);
            alvo.getMembro().adicionarMulta(multa);
            return multa;
        }
        return null;
    }

    public Reserva realizarReserva(Usuario operador, String matriculaMembro, String isbn, LocalDate dataReserva)
            throws BibliotecaException {
        Membro membro = buscarMembroAutorizado(operador, matriculaMembro);
        if (!membro.isCadastroValido()) {
            throw new RegraNegocioException("O membro precisa de cadastro válido para reservar.");
        }

        Livro livro = livrosPorIsbn.get(isbn);
        if (livro == null) {
            throw new EntidadeNaoEncontradaException("Livro com ISBN '" + isbn + "' não encontrado.");
        }
        if (livro.getExemplares().isEmpty()) {
            throw new RegraNegocioException("Este livro ainda não possui exemplares cadastrados no acervo.");
        }
        if (livro.todosExemplaresDisponiveis() || !livro.possuiExemplarEmprestado()) {
            throw new RegraNegocioException(
                    "Reserva não permitida: o livro deve possuir exemplares emprestados no momento "
                            + "(não é permitido reservar quando todos os exemplares estão disponíveis).");
        }

        for (Reserva r : reservas) {
            if (r.isAtiva() && r.getLivro().getIsbn().equals(isbn)
                    && r.getMembro().getMatricula().equals(matriculaMembro)) {
                throw new RegraNegocioException("Este membro já possui uma reserva ativa para este livro.");
            }
        }

        Reserva reserva = new Reserva(proximoIdReserva++, livro, membro, dataReserva);
        reservas.add(reserva);
        return reserva;
    }

    public void quitarMulta(Usuario operador, int idMulta) throws BibliotecaException {
        exigirAdmin(operador);
        for (Multa m : multas) {
            if (m.getId() == idMulta) {
                m.registrarPagamento();
                return;
            }
        }
        throw new EntidadeNaoEncontradaException("Multa #" + idMulta + " não encontrada.");
    }

    public List<Usuario> listarUsuarios() {
        return new ArrayList<>(usuariosPorMatricula.values());
    }

    public List<Emprestimo> listarEmprestimos() {
        return Collections.unmodifiableList(emprestimos);
    }

    public List<Reserva> listarReservas() {
        return Collections.unmodifiableList(reservas);
    }

    public List<Multa> listarMultas() {
        return Collections.unmodifiableList(multas);
    }
}