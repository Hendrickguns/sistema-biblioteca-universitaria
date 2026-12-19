import exception.BibliotecaException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import model.*;
import service.BibliotecaService;

public class SistemaBibliotecaTP2 {
    private static final Scanner scanner = new Scanner(System.in);
    private static final BibliotecaService service = new BibliotecaService();
    private static Usuario usuarioLogado;

    public static void main(String[] args) {
        carregarDadosIniciais();

        int opcao = -1;
        while (opcao != 0) {
            exibirMenu();
            try {
                opcao = Integer.parseInt(scanner.nextLine().trim());
                processarOpcao(opcao);
            } catch (NumberFormatException e) {
                System.out.println("[Erro de entrada] Digite apenas o número da opção.");
            } catch (DateTimeParseException e) {
                System.out.println("[Erro de data] Use o formato AAAA-MM-DD (ex.: 2026-12-20).");
            } catch (BibliotecaException | IllegalArgumentException e) {
                System.out.println("[Operação bloqueada] " + e.getMessage());
            }
        }
        System.out.println("Sistema encerrado.");
    }

    private static void carregarDadosIniciais() {
        try {
            Bibliotecario admin = new Bibliotecario("Carla Mendes", "ADM01", "CRB-1024");
            service.registrarAdministradorInicial(admin);
            usuarioLogado = admin;

            service.cadastrarUsuario(admin, new Aluno("Hendrick Gomes", "ALU01", "Engenharia de Software"));
            service.cadastrarUsuario(admin, new Professor("Marcos Silva", "PRO01", "Computação"));
            service.cadastrarUsuario(admin, new Funcionario("Julia Souza", "FUN01", "Secretaria Acadêmica"));

            service.cadastrarLivro(admin, "978-0132350884", "Código Limpo", "Robert C. Martin");
            service.cadastrarExemplar(admin, "978-0132350884", "PAT-001", EstadoConservacao.OTIMO);
            service.cadastrarExemplar(admin, "978-0132350884", "PAT-002", EstadoConservacao.DANIFICADO);

            service.cadastrarLivro(admin, "978-0134494166", "Arquitetura Limpa", "Robert C. Martin");
            service.cadastrarExemplar(admin, "978-0134494166", "PAT-003", EstadoConservacao.BOM);
            service.cadastrarExemplar(admin, "978-0134494166", "PAT-004", EstadoConservacao.REGULAR);
        } catch (BibliotecaException e) {
            System.out.println("Erro ao iniciar dados: " + e.getMessage());
        }
    }

    private static void exibirMenu() {
        System.out.println("\n======================================================");
        System.out.println("  SISTEMA DE BIBLIOTECA UNIVERSITÁRIA (TP2 - OOP)");
        System.out.println("  Usuário atual: " + usuarioLogado.getNome() + " [" + usuarioLogado.getPapel() + "]");
        System.out.println("======================================================");
        System.out.println("1 - Trocar perfil logado (Bibliotecário / Membro)");
        System.out.println("2 - Consultar acervo e exemplares");
        System.out.println("3 - Listar usuários (demonstração de polimorfismo)");
        System.out.println("4 - Cadastrar livro e exemplar (Bibliotecário)");
        System.out.println("5 - Cadastrar membro (Bibliotecário)");
        System.out.println("6 - Regularizar exemplar danificado (Bibliotecário)");
        System.out.println("7 - Realizar empréstimo (prazo 14 dias / máx. 3 ativos)");
        System.out.println("8 - Registrar devolução (calcula multa se atrasar)");
        System.out.println("9 - Realizar reserva de livro");
        System.out.println("10 - Listar empréstimos, reservas e multas");
        System.out.println("11 - Quitar multa (Bibliotecário)");
        System.out.println("0 - Sair");
        System.out.print("Escolha uma opção: ");
    }

    private static void processarOpcao(int opcao) throws BibliotecaException {
        switch (opcao) {
            case 1 -> trocarPerfil();
            case 2 -> consultarAcervo();
            case 3 -> listarUsuarios();
            case 4 -> cadastrarLivroEExemplar();
            case 5 -> cadastrarMembro();
            case 6 -> regularizarExemplar();
            case 7 -> realizarEmprestimo();
            case 8 -> registrarDevolucao();
            case 9 -> realizarReserva();
            case 10 -> listarMovimentacoes();
            case 11 -> quitarMulta();
            case 0 -> {}
            default -> System.out.println("Opção inválida.");
        }
    }

    private static void trocarPerfil() throws BibliotecaException {
        System.out.println("\nMatrículas pré-cadastradas: ADM01 (Bibliotecário), ALU01 (Aluno), PRO01 (Professor), FUN01 (Funcionário)");
        System.out.print("Informe a matrícula: ");
        String mat = scanner.nextLine().trim();
        usuarioLogado = service.buscarUsuario(mat);
        System.out.println("Perfil alterado para: " + usuarioLogado.descreverPerfil());
    }

    private static void consultarAcervo() {
        System.out.print("Termo de busca (Enter para listar todos): ");
        String termo = scanner.nextLine();
        List<Livro> livros = service.consultarAcervo(termo);
        if (livros.isEmpty()) {
            System.out.println("Nenhum livro encontrado.");
            return;
        }
        for (Livro l : livros) {
            System.out.println("\n" + l);
            for (Exemplar ex : l.getExemplares()) {
                System.out.println("   -> " + ex);
            }
        }
    }

    private static void listarUsuarios() {
        System.out.println("\n--- Usuários cadastrados (chamada polimórfica descreverPerfil()) ---");
        for (Usuario u : service.listarUsuarios()) {
            System.out.println(" - " + u.descreverPerfil());
        }
    }

    private static void cadastrarLivroEExemplar() throws BibliotecaException {
        System.out.print("ISBN: ");
        String isbn = scanner.nextLine();
        System.out.print("Título: ");
        String titulo = scanner.nextLine();
        System.out.print("Autor: ");
        String autor = scanner.nextLine();
        Livro livro = service.cadastrarLivro(usuarioLogado, isbn, titulo, autor);

        System.out.print("Código de patrimônio do 1º exemplar (ex.: PAT-005): ");
        String cod = scanner.nextLine();
        Exemplar ex = service.cadastrarExemplar(usuarioLogado, livro.getIsbn(), cod, EstadoConservacao.OTIMO);
        System.out.println("Cadastrado com sucesso: " + ex);
    }

    private static void cadastrarMembro() throws BibliotecaException {
        System.out.print("Tipo (1-Aluno, 2-Professor, 3-Funcionário): ");
        int tipo = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Nome: ");
        String nome = scanner.nextLine();
        System.out.print("Matrícula: ");
        String mat = scanner.nextLine();

        Membro novo;
        if (tipo == 1) {
            System.out.print("Curso: ");
            novo = new Aluno(nome, mat, scanner.nextLine());
        } else if (tipo == 2) {
            System.out.print("Departamento: ");
            novo = new Professor(nome, mat, scanner.nextLine());
        } else if (tipo == 3) {
            System.out.print("Setor: ");
            novo = new Funcionario(nome, mat, scanner.nextLine());
        } else {
            throw new IllegalArgumentException("Tipo de membro inválido.");
        }
        service.cadastrarUsuario(usuarioLogado, novo);
        System.out.println("Membro cadastrado: " + novo.descreverPerfil());
    }

    private static void regularizarExemplar() throws BibliotecaException {
        System.out.print("Código de patrimônio do exemplar (ex.: PAT-002): ");
        String cod = scanner.nextLine().trim();
        service.regularizarExemplar(usuarioLogado, cod, EstadoConservacao.BOM);
        System.out.println("Exemplar " + cod + " regularizado para BOM e disponível para empréstimo.");
    }

    private static void realizarEmprestimo() throws BibliotecaException {
        System.out.print("Matrícula do membro (ex.: ALU01): ");
        String mat = scanner.nextLine().trim();
        System.out.print("Código de patrimônio do exemplar (ex.: PAT-001): ");
        String cod = scanner.nextLine().trim();
        System.out.print("Data de retirada (AAAA-MM-DD ou Enter para hoje): ");
        String dataStr = scanner.nextLine().trim();
        LocalDate data = dataStr.isEmpty() ? LocalDate.now() : LocalDate.parse(dataStr);

        Emprestimo emp = service.realizarEmprestimo(usuarioLogado, mat, cod, data);
        System.out.println("Empréstimo registrado: " + emp);
    }

    private static void registrarDevolucao() throws BibliotecaException {
        System.out.print("ID do empréstimo: ");
        int id = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Data efetiva de devolução (AAAA-MM-DD ou Enter para hoje): ");
        String dataStr = scanner.nextLine().trim();
        LocalDate dataDev = dataStr.isEmpty() ? LocalDate.now() : LocalDate.parse(dataStr);

        Multa multa = service.registrarDevolucao(usuarioLogado, id, dataDev);
        System.out.println("Devolução registrada com sucesso!");
        if (multa != null) {
            System.out.println("Atraso detectado! " + multa);
        } else {
            System.out.println("Devolvido dentro do prazo (sem multa).");
        }
    }

    private static void realizarReserva() throws BibliotecaException {
        System.out.print("Matrícula do membro (ex.: PRO01): ");
        String mat = scanner.nextLine().trim();
        System.out.print("ISBN do livro (ex.: 978-0132350884): ");
        String isbn = scanner.nextLine().trim();

        Reserva res = service.realizarReserva(usuarioLogado, mat, isbn, LocalDate.now());
        System.out.println("Reserva confirmada: " + res);
    }

    private static void listarMovimentacoes() {
        System.out.println("\n--- Empréstimos ---");
        for (Emprestimo e : service.listarEmprestimos()) {
            System.out.println(" - " + e);
        }
        System.out.println("\n--- Reservas ---");
        for (Reserva r : service.listarReservas()) {
            System.out.println(" - " + r);
        }
        System.out.println("\n--- Multas ---");
        for (Multa m : service.listarMultas()) {
            System.out.println(" - " + m);
        }
    }

    private static void quitarMulta() throws BibliotecaException {
        System.out.print("ID da multa: ");
        int id = Integer.parseInt(scanner.nextLine().trim());
        service.quitarMulta(usuarioLogado, id);
        System.out.println("Multa #" + id + " quitada com sucesso.");
    }
}