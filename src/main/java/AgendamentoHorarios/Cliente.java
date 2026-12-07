package AgendamentoHorarios;

import java.util.ArrayList;
import java.util.List;

public class Cliente {
    private String nome ;
    private String cpf ;
    private List<Telefone> telefones = new ArrayList<>() ;
    private Endereco endereco ;
    private String email ;

        public Cliente(String nome, String CPF, List<Telefone> Telefones, Endereco Endereco, String Email) {
        this.nome = nome;
        this.cpf = CPF;
        this.telefones = Telefones;
        this.endereco = Endereco;
        this.email = Email;
    }
    public Cliente(String nome, String cpf, String ler, Endereco endereco, String email) {
    }   public String getCPF() {
        return cpf;
    }

    public void setCPF(String CPF) {
        this.cpf = CPF;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public void setEndereco(Endereco endereco) {
        this.endereco = endereco;
    }

    public String getTelefones() {
        return telefones.toString();
    }

    public void setTelefones(List<Telefone> telefones) {
        telefones = telefones;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }




    @Override
    public String toString() {
        return "Cliente{" +
                "nome='" + nome + '\'' +
                ", Telefones=" + telefones +
                ", Endereco=" + endereco +
                ", Email=" + email +
                '}';
    }
}
