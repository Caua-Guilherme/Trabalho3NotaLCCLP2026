package AgendamentoHorarios.Repositories;

import AgendamentoHorarios.Models.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteRepositorio {

    List<Cliente> listarTodos();

    Optional<Cliente> buscarPorCpf(String cpf);

    void adicionar(Cliente cliente);

    boolean remover(Cliente cliente);
}
