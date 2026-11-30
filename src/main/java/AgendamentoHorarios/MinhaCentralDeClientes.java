package AgendamentoHorarios;

public interface MinhaCentralDeClientes {
public void cadastrarCliente(String nome,CPF cpf,Telefone telefone,Endereco endereco, Email email)throws ClienteJaExisteException;
public void removerCliente(String nome,CPF cpf)throws  ClienteNaoExisteException;
public String procurarCliente(String nome, CPF cpf)throws  ClienteNaoExisteException;
public String procurarTelefoneCliente(String nome,CPF cpf)throws  ClienteNaoExisteException;
public String procurarEmailCliente(String nome, CPF cpf)throws  ClienteNaoExisteException;
public String procurarEnderecoCliente(String nome, CPF cpf)throws  ClienteNaoExisteException;

}
