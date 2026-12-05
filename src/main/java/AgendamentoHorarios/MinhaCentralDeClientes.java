package AgendamentoHorarios;

public interface MinhaCentralDeClientes {
public void cadastrarCliente(Cliente cliente)throws ClienteJaExisteException;
public void removerCliente(String nome,String cpf)throws  ClienteNaoExisteException;
public String procurarCliente(String nome, String cpf)throws  ClienteNaoExisteException;
public String procurarTelefoneCliente(String nome,String cpf)throws  ClienteNaoExisteException;
public String procurarEmailCliente(String nome, String cpf)throws  ClienteNaoExisteException;
public Endereco procurarEnderecoCliente(String nome, String cpf)throws  ClienteNaoExisteException;

}
