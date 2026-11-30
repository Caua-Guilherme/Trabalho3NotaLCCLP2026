package AgendamentoHorarios;

public class Telefone {
    private String telefone;

    public Telefone(String telefone) {
        this.telefone = telefone;
    }
    public Telefone() {}
    public String getTelefone() {
        return telefone;
    }
    public void setTelefone(String telefone) {}
    @Override
    public String toString() {
        return "Telefone{" + "telefone=" + telefone + '}';
    }
}