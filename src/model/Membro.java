package model;

import exception.RegraNegocioException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Membro extends Usuario {
    public static final int MAX_EMPRESTIMOS = 3;

    private final Emprestimo[] emprestimosAtivos;
    private final List<Multa> multas;

    public Membro(String nome, String matricula) {
        super(nome, matricula);
        this.emprestimosAtivos = new Emprestimo[MAX_EMPRESTIMOS];
        this.multas = new ArrayList<>();
    }

    public int getQuantidadeEmprestimosAtivos() {
        int total = 0;
        for (Emprestimo emp : emprestimosAtivos) {
            if (emp != null) {
                total++;
            }
        }
        return total;
    }

    public boolean podeRealizarNovoEmprestimo() {
        return isCadastroValido() && getQuantidadeEmprestimosAtivos() < MAX_EMPRESTIMOS;
    }

    public void adicionarEmprestimoAtivo(Emprestimo emprestimo) throws RegraNegocioException {
        for (int i = 0; i < emprestimosAtivos.length; i++) {
            if (emprestimosAtivos[i] == null) {
                emprestimosAtivos[i] = emprestimo;
                return;
            }
        }
        throw new RegraNegocioException(
                "O membro " + nome + " já atingiu o limite máximo de " + MAX_EMPRESTIMOS + " empréstimos simultâneos.");
    }

    public void removerEmprestimoAtivo(Emprestimo emprestimo) {
        for (int i = 0; i < emprestimosAtivos.length; i++) {
            if (emprestimosAtivos[i] != null && emprestimosAtivos[i].getId() == emprestimo.getId()) {
                emprestimosAtivos[i] = null;
                return;
            }
        }
    }

    public Emprestimo[] getEmprestimosAtivos() {
        return emprestimosAtivos.clone();
    }

    public void adicionarMulta(Multa multa) {
        multas.add(multa);
    }

    public List<Multa> getMultas() {
        return Collections.unmodifiableList(multas);
    }

    @Override
    public String getPapel() {
        return "Membro (" + getTipoMembro() + ")";
    }

    @Override
    public boolean podeGerenciarAcervo() {
        return false;
    }

    @Override
    public String descreverPerfil() {
        return "[" + getPapel() + "] " + nome + " | Matrícula: " + matricula
                + " | " + getDetalheVinculo()
                + " | Empréstimos ativos: " + getQuantidadeEmprestimosAtivos() + "/" + MAX_EMPRESTIMOS
                + " | Cadastro válido: " + (isCadastroValido() ? "Sim" : "Não");
    }

    public abstract String getTipoMembro();

    public abstract String getDetalheVinculo();
}