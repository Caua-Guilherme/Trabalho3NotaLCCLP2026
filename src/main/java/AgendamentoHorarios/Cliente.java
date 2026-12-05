package AgendamentoHorarios;

import java.util.ArrayList;
import java.util.List;

public class Cliente {
    private String nome ;
    private String CPF ;
    private List<Telefone> Telefones = new ArrayList<>() ;
    private Endereco Endereco ;
    private String Email ;

        public Cliente(String nome, String CPF, List<Telefone> Telefones, Endereco Endereco, String Email) {
        this.nome = nome;
        this.CPF = CPF;
        this.Telefones = Telefones;
        this.Endereco = Endereco;
        this.Email = Email;
    }
    public Cliente(String nome, String cpf, String ler, String lerred, String email) {
    }   public String getCPF() {
        return CPF;
    }

    public void setCPF(String CPF) {
        this.CPF = CPF;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Endereco getEndereco() {
        return Endereco;
    }

    public void setEndereco(Endereco endereco) {
        this.Endereco = endereco;
    }

    public List<Telefone> getTelefones() {
        return Telefones;
    }

    public void setTelefones(List<Telefone> telefones) {
        Telefones = telefones;
    }

    public String getEmail() {
        return Email;
    }

    public void setEmail(String email) {
        this.Email = email;
    }




    @Override
    public String toString() {
        return "Cliente{" +
                "nome='" + nome + '\'' +
                ", Telefones=" + Telefones +
                ", Endereco=" + Endereco +
                ", Email=" + Email +
                '}';
    }
}
