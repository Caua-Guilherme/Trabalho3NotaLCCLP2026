package AgendamentoHorarios;

public class Telefone {
    private String Telefone;

    public Telefone(String telefone){
        this.Telefone = telefone;
    }

    public String getTelefone() {
        return Telefone;
    }

    public void setTelefone(String telefone) {
        Telefone = telefone;
    }

    @Override
    public String toString() {
        return "Telefone{" +
                "Telefone='" + Telefone + '\'' +
                '}';
    }
}
