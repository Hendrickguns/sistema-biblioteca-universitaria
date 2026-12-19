package model;

public class Aluno extends Membro {
    private String curso;

    public Aluno(String nome, String matricula, String curso) {
        super(nome, matricula);
        this.curso = (curso == null || curso.isBlank()) ? "Não informado" : curso.trim();
    }

    public String getCurso() {
        return curso;
    }

    @Override
    public String getTipoMembro() {
        return "Aluno";
    }

    @Override
    public String getDetalheVinculo() {
        return "Curso: " + curso;
    }
}