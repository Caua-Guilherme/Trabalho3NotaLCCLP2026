package AgendamentoHorarios;

import java.util.List;

public class Cliente {
    private String nome ;
    private CPF CPF ;
    private List<Telefones> Telefones ;
    private Endereco Endereco ;
    private Email Email ;

    public Cliente(){
    }

    public Cliente(String nome, CPF CPF, Telefone Telefone, Endereco Endereco, Email Email) {
        this.nome = nome;
        this.CPF = CPF;
        this.Telefones = Telefones;
        this.Endereco = Endereco;
        this.Email = Email;
    }
    public Cliente() {
    }   public CPF getCPF() {
        return CPF;
    }

    public void setCPF(CPF CPF) {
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
        Endereco = endereco;
    }

    public List<Telefones> getTelefones() {
        return Telefones;
    }

    public void setTelefones(List<Telefones> telefones) {
        Telefones = telefones;
    }

    public Email getEmail() {
        return Email;
    }

    public void setEmail(Email email) {
        Email = email;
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
