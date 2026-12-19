package model;

import java.time.LocalDate;

public class Reserva {
    private final int id;
    private final Livro livro;
    private final Membro membro;
    private final LocalDate dataReserva;
    private boolean ativa;

    public Reserva(int id, Livro livro, Membro membro, LocalDate dataReserva) {
        this.id = id;
        this.livro = livro;
        this.membro = membro;
        this.dataReserva = dataReserva;
        this.ativa = true;
    }

    public int getId() {
        return id;
    }

    public Livro getLivro() {
        return livro;
    }

    public Membro getMembro() {
        return membro;
    }

    public LocalDate getDataReserva() {
        return dataReserva;
    }

    public boolean isAtiva() {
        return ativa;
    }

    public void cancelar() {
        this.ativa = false;
    }

    @Override
    public String toString() {
        return "Reserva #" + id + " | Livro: \"" + livro.getTitulo() + "\" [" + livro.getIsbn() + "]"
                + " | Membro: " + membro.getNome() + " (" + membro.getMatricula() + ")"
                + " | Data: " + dataReserva + " | Ativa: " + (ativa ? "Sim" : "Não");
    }
}