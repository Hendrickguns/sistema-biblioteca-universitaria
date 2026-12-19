package model;

import exception.RegraNegocioException;

public class Exemplar {
    private final String codigoPatrimonio;
    private EstadoConservacao estadoConservacao;
    private StatusExemplar status;
    private final Livro livro;

    public Exemplar(String codigoPatrimonio, EstadoConservacao estadoConservacao, Livro livro) {
        if (codigoPatrimonio == null || codigoPatrimonio.isBlank()) {
            throw new IllegalArgumentException("Código de patrimônio é obrigatório.");
        }
        if (livro == null) {
            throw new IllegalArgumentException("Todo exemplar precisa estar vinculado a um livro.");
        }
        this.codigoPatrimonio = codigoPatrimonio.trim();
        this.livro = livro;
        this.estadoConservacao = (estadoConservacao == null) ? EstadoConservacao.BOM : estadoConservacao;
        this.status = (this.estadoConservacao == EstadoConservacao.DANIFICADO)
                ? StatusExemplar.INDISPONIVEL
                : StatusExemplar.DISPONIVEL;
    }

    public String getCodigoPatrimonio() {
        return codigoPatrimonio;
    }

    public EstadoConservacao getEstadoConservacao() {
        return estadoConservacao;
    }

    public StatusExemplar getStatus() {
        return status;
    }

    public Livro getLivro() {
        return livro;
    }

    public boolean podeSerEmprestado() {
        return status == StatusExemplar.DISPONIVEL && estadoConservacao != EstadoConservacao.DANIFICADO;
    }

    public void marcarEmprestado() throws RegraNegocioException {
        if (!podeSerEmprestado()) {
            throw new RegraNegocioException(
                    "Exemplar " + codigoPatrimonio + " não pode ser emprestado (Status: " + status
                            + ", Conservação: " + estadoConservacao + ").");
        }
        this.status = StatusExemplar.EMPRESTADO;
    }

    public void registrarDevolucao() {
        if (estadoConservacao == EstadoConservacao.DANIFICADO) {
            this.status = StatusExemplar.INDISPONIVEL;
        } else {
            this.status = StatusExemplar.DISPONIVEL;
        }
    }

    public void marcarDanificado() {
        this.estadoConservacao = EstadoConservacao.DANIFICADO;
        if (this.status != StatusExemplar.EMPRESTADO) {
            this.status = StatusExemplar.INDISPONIVEL;
        }
    }

    public void regularizar(EstadoConservacao novoEstado) throws RegraNegocioException {
        if (this.status == StatusExemplar.EMPRESTADO) {
            throw new RegraNegocioException("Não é possível regularizar um exemplar que está emprestado.");
        }
        if (novoEstado == null || novoEstado == EstadoConservacao.DANIFICADO) {
            throw new RegraNegocioException("Informe um estado adequado (OTIMO, BOM ou REGULAR) para regularizar.");
        }
        this.estadoConservacao = novoEstado;
        this.status = StatusExemplar.DISPONIVEL;
    }

    @Override
    public String toString() {
        return "Exemplar [" + codigoPatrimonio + "] Livro: \"" + livro.getTitulo()
                + "\" | Conservação: " + estadoConservacao + " | Status: " + status;
    }
}