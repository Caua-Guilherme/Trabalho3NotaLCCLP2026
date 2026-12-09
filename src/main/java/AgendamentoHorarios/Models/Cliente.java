package AgendamentoHorarios.Models;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Cliente {
    private String nome;
    private String cpf;
    private List<Telefone> telefones;
    private Endereco endereco;
    private String email;

    public Cliente(String nome, String cpf, List<Telefone> telefones,
                   Endereco endereco, String email) {
        this.nome = nome;
        this.cpf = normalizarCpf(cpf);
        this.telefones = telefones != null ? telefones : new ArrayList<>();
        this.endereco = endereco != null ? endereco : new Endereco();
        this.email = email;
    }

    public static String normalizarCpf(String cpf) {
        return cpf == null ? "" : cpf.replaceAll("\\D", "");
    }

    public String getCPF() { return cpf; }
    public void setCPF(String cpf) { this.cpf = normalizarCpf(cpf); }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Endereco getEndereco() { return endereco; }
    public void setEndereco(Endereco endereco) { this.endereco = endereco; }

    public List<Telefone> getTelefones() { return telefones; }
    public void setTelefones(List<Telefone> telefones) {
        this.telefones = telefones != null ? telefones : new ArrayList<>();
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return "Cliente{" +
                "nome='" + nome + '\'' +
                ", cpf='" + cpf + '\'' +
                ", telefones=" + telefones +
                ", endereco=" + endereco +
                ", email='" + email + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Cliente cliente = (Cliente) o;
        return Objects.equals(cpf, cliente.cpf);
    }
//hashcode bacana e equals() maneiro
    @Override
    public int hashCode() {
        return Objects.hashCode(cpf);
    }
}

