package AgendamentoHorarios.Models.Interfaces;

import AgendamentoHorarios.Exceptions.ClienteJaExisteException;
import AgendamentoHorarios.Exceptions.ClienteNaoExisteException;
import AgendamentoHorarios.Models.Cliente;
import AgendamentoHorarios.Models.Endereco;

public interface MinhaCentralDeClientes {
    void cadastrarCliente(Cliente cliente) throws ClienteJaExisteException;
    void removerCliente(String nome, String cpf) throws ClienteNaoExisteException;
    String procurarCliente(String nome, String cpf) throws ClienteNaoExisteException;
    String procurarTelefoneCliente(String nome, String cpf) throws ClienteNaoExisteException;
    String procurarEmailCliente(String nome, String cpf) throws ClienteNaoExisteException;
    Endereco procurarEnderecoCliente(String nome, String cpf) throws ClienteNaoExisteException;
}