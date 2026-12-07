package AgendamentoHorarios.Repositories;

import AgendamentoHorarios.Models.HorarioAgd;

import java.util.List;

public interface AgendamentoRepositorio {

    List<HorarioAgd> listarTodos();

    void adicionar(HorarioAgd agendamento);

    boolean remover(HorarioAgd agendamento);

    /** @return true se removeu ao menos um agendamento. */
    boolean removerPorCpf(String cpf);
}
