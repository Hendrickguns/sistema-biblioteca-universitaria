package model;

public class Bibliotecario extends Usuario {
    private String registroFuncional;

    public Bibliotecario(String nome, String matricula, String registroFuncional) {
        super(nome, matricula);
        this.registroFuncional = (registroFuncional == null || registroFuncional.isBlank())
                ? "REG-PADRAO"
                : registroFuncional.trim();
    }

    public String getRegistroFuncional() {
        return registroFuncional;
    }

    @Override
    public String getPapel() {
        return "Bibliotecário/Administrador";
    }

    @Override
    public boolean podeGerenciarAcervo() {
        return true;
    }

    @Override
    public String descreverPerfil() {
        return "[" + getPapel() + "] " + nome + " | Matrícula: " + matricula
                + " | Registro: " + registroFuncional + " | Ativo: " + (ativo ? "Sim" : "Não");
    }
}