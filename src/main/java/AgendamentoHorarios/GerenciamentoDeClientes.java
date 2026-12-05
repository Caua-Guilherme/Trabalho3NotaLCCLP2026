package AgendamentoHorarios;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class GerenciamentoDeClientes implements MinhaCentralDeClientes{

    private Map<String, Cliente> clientes = new HashMap<>();

    @Override
    public void cadastrarCliente(Cliente cliente) throws ClienteJaExisteException {
        if (clientes.containsKey(cliente.getCPF())) {
            throw new ClienteJaExisteException(
                    "Já existe um cliente com o CPF " + cliente.getCPF());
        }
        clientes.put(cliente.getCPF(), cliente);
    }

    @Override
    public void removerCliente(String nome, String cpf) throws ClienteNaoExisteException {
        buscar(nome, cpf); // lança exceção se não existir
        clientes.remove(cpf);
    }

    @Override
    public String procurarCliente(String nome, String cpf) throws ClienteNaoExisteException {
        return buscar(nome, cpf).toString();
    }

    @Override
    public String procurarTelefoneCliente(String nome, String cpf) throws ClienteNaoExisteException {
        return buscar(nome, cpf).toString();
    }

    @Override
    public String procurarEmailCliente(String nome, String cpf) throws ClienteNaoExisteException {
        return buscar(nome, cpf).getEmail();
    }

    @Override
    public String procurarEnderecoCliente(String nome, String cpf) throws ClienteNaoExisteException {
        return String.valueOf(buscar(nome, cpf).getEndereco());
    }

    private Cliente buscar(String nome, String cpf) throws ClienteNaoExisteException {
        Cliente cliente = clientes.get(cpf);
        if (cliente == null || !cliente.getNome().equalsIgnoreCase(nome)) {
            throw new ClienteNaoExisteException(
                    "Cliente não encontrado: " + nome + " / CPF " + cpf);
        }
        return cliente;
    }
}


