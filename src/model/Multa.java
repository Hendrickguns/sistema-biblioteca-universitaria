package model;

import exception.RegraNegocioException;

public class Multa {
    private final int id;
    private final Membro membro;
    private final Emprestimo emprestimo;
    private final double valor;
    private SituacaoMulta situacao;

    public Multa(int id, Membro membro, Emprestimo emprestimo, double valor) {
        this.id = id;
        this.membro = membro;
        this.emprestimo = emprestimo;
        this.valor = valor;
        this.situacao = SituacaoMulta.PENDENTE;
    }

    public int getId() {
        return id;
    }

    public Membro getMembro() {
        return membro;
    }

    public Emprestimo getEmprestimo() {
        return emprestimo;
    }

    public double getValor() {
        return valor;
    }

    public SituacaoMulta getSituacao() {
        return situacao;
    }

    public void registrarPagamento() throws RegraNegocioException {
        if (this.situacao == SituacaoMulta.PAGA) {
            throw new RegraNegocioException("A multa #" + id + " já consta como paga.");
        }
        this.situacao = SituacaoMulta.PAGA;
    }

    @Override
    public String toString() {
        return String.format("Multa #%d | Membro: %s (%s) | Empréstimo #%d | Valor: R$ %.2f | Situação: %s",
                id, membro.getNome(), membro.getMatricula(), emprestimo.getId(), valor, situacao);
    }
}