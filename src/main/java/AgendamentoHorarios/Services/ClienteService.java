package AgendamentoHorarios.Services;

import AgendamentoHorarios.Exceptions.ClienteJaExisteException;
import AgendamentoHorarios.Exceptions.ClienteNaoExisteException;
import AgendamentoHorarios.Models.Cliente;
import AgendamentoHorarios.Models.Endereco;
import AgendamentoHorarios.Models.Interfaces.MinhaCentralDeClientes;
import AgendamentoHorarios.Models.Telefone;
import AgendamentoHorarios.Repositories.ClienteRepositorio;

import java.util.List;
import java.util.Optional;

public class ClienteService implements MinhaCentralDeClientes {

    private final ClienteRepositorio repositorio;

    public ClienteService(ClienteRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public void cadastrarCliente(Cliente cliente) throws ClienteJaExisteException {
        if (repositorio.buscarPorCpf(cliente.getCPF()).isPresent()) {
            throw new ClienteJaExisteException("Já existe um cliente com esse CPF.");
        }
        repositorio.adicionar(cliente);
    }

    @Override
    public void removerCliente(String nome, String cpf) throws ClienteNaoExisteException {
        repositorio.remover(buscar(nome, cpf));
    }

    @Override
    public String procurarCliente(String nome, String cpf) throws ClienteNaoExisteException {
        return buscar(nome, cpf).toString();
    }

    @Override
    public String procurarTelefoneCliente(String nome, String cpf) throws ClienteNaoExisteException {
        List<Telefone> telefones = buscar(nome, cpf).getTelefones();
        if (telefones.isEmpty()) {
            return "Nenhum telefone cadastrado.";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < telefones.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(telefones.get(i).getNumero());
        }
        return sb.toString();
    }

    @Override
    public String procurarEmailCliente(String nome, String cpf) throws ClienteNaoExisteException {
        return buscar(nome, cpf).getEmail();
    }

    @Override
    public Endereco procurarEnderecoCliente(String nome, String cpf) throws ClienteNaoExisteException {
        return buscar(nome, cpf).getEndereco();
    }

    public List<Cliente> listarTodos() {
        return repositorio.listarTodos();
    }

    public Cliente buscar(String nome, String cpf) throws ClienteNaoExisteException {
        Cliente cliente = buscarPorCpf(cpf);
        if (!cliente.getNome().equalsIgnoreCase(nome)) {
            throw new ClienteNaoExisteException("Cliente não encontrado.");
        }
        return cliente;
    }

    public Cliente buscarPorCpf(String cpf) throws ClienteNaoExisteException {
        Optional<Cliente> cliente = repositorio.buscarPorCpf(cpf);
        if (cliente.isEmpty()) {
            throw new ClienteNaoExisteException("Cliente não encontrado.");
        }
        return cliente.get();
    }
}