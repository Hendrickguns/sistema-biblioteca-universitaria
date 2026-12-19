package model;

public abstract class Usuario {
    protected String nome;
    protected String matricula;
    protected boolean ativo;

    public Usuario(String nome, String matricula) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do usuário é obrigatório.");
        }
        if (matricula == null || matricula.isBlank()) {
            throw new IllegalArgumentException("A matrícula do usuário é obrigatória.");
        }
        this.nome = nome.trim();
        this.matricula = matricula.trim();
        this.ativo = true;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome != null && !nome.isBlank()) {
            this.nome = nome.trim();
        }
    }

    public String getMatricula() {
        return matricula;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public boolean isCadastroValido() {
        return ativo && nome != null && !nome.isBlank() && matricula != null && !matricula.isBlank();
    }

    public abstract String getPapel();

    public abstract boolean podeGerenciarAcervo();

    public abstract String descreverPerfil();
}