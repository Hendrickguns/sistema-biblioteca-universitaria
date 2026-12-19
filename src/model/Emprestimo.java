package model;

import exception.RegraNegocioException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Emprestimo {
    public static final int PRAZO_PADRAO_DIAS = 14;

    private final int id;
    private final Exemplar exemplar;
    private final Membro membro;
    private final LocalDate dataRetirada;
    private final LocalDate prazoDevolucao;
    private LocalDate dataEfetivaDevolucao;

    public Emprestimo(int id, Exemplar exemplar, Membro membro, LocalDate dataRetirada) {
        this.id = id;
        this.exemplar = exemplar;
        this.membro = membro;
        this.dataRetirada = dataRetirada;
        this.prazoDevolucao = dataRetirada.plusDays(PRAZO_PADRAO_DIAS);
        this.dataEfetivaDevolucao = null;
    }

    public int getId() {
        return id;
    }

    public Exemplar getExemplar() {
        return exemplar;
    }

    public Membro getMembro() {
        return membro;
    }

    public LocalDate getDataRetirada() {
        return dataRetirada;
    }

    public LocalDate getPrazoDevolucao() {
        return prazoDevolucao;
    }

    public LocalDate getDataEfetivaDevolucao() {
        return dataEfetivaDevolucao;
    }

    public boolean isAtivo() {
        return dataEfetivaDevolucao == null;
    }

    public void registrarDevolucao(LocalDate dataDevolucao) throws RegraNegocioException {
        if (!isAtivo()) {
            throw new RegraNegocioException("O empréstimo #" + id + " já foi encerrado anteriormente.");
        }
        if (dataDevolucao == null || dataDevolucao.isBefore(dataRetirada)) {
            throw new RegraNegocioException("A data de devolução não pode ser anterior à data de retirada.");
        }
        this.dataEfetivaDevolucao = dataDevolucao;
    }

    public long calcularDiasAtraso() {
        if (dataEfetivaDevolucao == null) {
            return 0;
        }
        long dias = ChronoUnit.DAYS.between(prazoDevolucao, dataEfetivaDevolucao);
        return Math.max(0, dias);
    }

    @Override
    public String toString() {
        String situacao = isAtivo() ? "ATIVO" : "DEVOLVIDO em " + dataEfetivaDevolucao;
        return "Empréstimo #" + id + " | Exemplar: " + exemplar.getCodigoPatrimonio()
                + " (\"" + exemplar.getLivro().getTitulo() + "\")"
                + " | Membro: " + membro.getNome() + " (" + membro.getMatricula() + ")"
                + " | Retirada: " + dataRetirada + " | Prazo: " + prazoDevolucao
                + " | Situação: " + situacao;
    }
}