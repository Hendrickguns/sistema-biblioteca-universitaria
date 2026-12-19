package model;

public class Professor extends Membro {
    private String departamento;

    public Professor(String nome, String matricula, String departamento) {
        super(nome, matricula);
        this.departamento = (departamento == null || departamento.isBlank()) ? "Não informado" : departamento.trim();
    }

    public String getDepartamento() {
        return departamento;
    }

    @Override
    public String getTipoMembro() {
        return "Professor";
    }

    @Override
    public String getDetalheVinculo() {
        return "Departamento: " + departamento;
    }
}