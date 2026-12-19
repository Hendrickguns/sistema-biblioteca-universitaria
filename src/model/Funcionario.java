package model;

public class Funcionario extends Membro {
    private String setor;

    public Funcionario(String nome, String matricula, String setor) {
        super(nome, matricula);
        this.setor = (setor == null || setor.isBlank()) ? "Não informado" : setor.trim();
    }

    public String getSetor() {
        return setor;
    }

    @Override
    public String getTipoMembro() {
        return "Funcionário";
    }

    @Override
    public String getDetalheVinculo() {
        return "Setor: " + setor;
    }
}