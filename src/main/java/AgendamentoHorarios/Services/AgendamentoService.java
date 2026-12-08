package AgendamentoHorarios.Services;

import AgendamentoHorarios.Exceptions.HorarioIndisponivelException;
import AgendamentoHorarios.Models.Cliente;
import AgendamentoHorarios.Models.HorarioAgd;
import AgendamentoHorarios.Repositories.AgendamentoRepositorio;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AgendamentoService {

    private static final LocalTime ABERTURA = LocalTime.of(9, 0);
    private static final LocalTime FECHAMENTO = LocalTime.of(18, 0);
    private static final int DURACAO_MINUTOS = 30;

    private final AgendamentoRepositorio repositorio;

    public AgendamentoService(AgendamentoRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    public HorarioAgd agendar(Cliente cliente, LocalDateTime inicio)
            throws HorarioIndisponivelException {
        LocalDateTime fim = inicio.plusMinutes(DURACAO_MINUTOS);

        validarNaoPassou(inicio);
        validarFuncionamento(inicio, fim);
        validarDisponibilidade(inicio, fim);

        HorarioAgd agendamento = new HorarioAgd(cliente, inicio, fim);
        repositorio.adicionar(agendamento);
        return agendamento;
    }

    public boolean cancelar(HorarioAgd agendamento) {
        return repositorio.remover(agendamento);
    }

    public void removerDoCliente(String cpf) {
        repositorio.removerPorCpf(cpf);
    }

    public List<LocalDateTime> horariosLivres(LocalDate data) {
        List<LocalDateTime> livres = new ArrayList<>();
        LocalDateTime agora = LocalDateTime.now();
        LocalDateTime atual = LocalDateTime.of(data, ABERTURA);
        LocalDateTime limite = LocalDateTime.of(data, FECHAMENTO);

        while (!atual.plusMinutes(DURACAO_MINUTOS).isAfter(limite)) {
            LocalDateTime fim = atual.plusMinutes(DURACAO_MINUTOS);
            if (atual.isAfter(agora) && !existeConflito(atual, fim)) {
                livres.add(atual);
            }
            atual = fim;
        }
        return livres;
    }

    public List<HorarioAgd> listarPorData(LocalDate data) {
        List<HorarioAgd> resultado = new ArrayList<>();
        for (HorarioAgd h : repositorio.listarTodos()) {
            if (h.getInicio().toLocalDate().equals(data)) {
                resultado.add(h);
            }
        }
        Collections.sort(resultado);
        return resultado;
    }

    public List<HorarioAgd> listarPorCliente(Cliente cliente) {
        LocalDateTime agora = LocalDateTime.now();
        List<HorarioAgd> resultado = new ArrayList<>();
        for (HorarioAgd h : repositorio.listarTodos()) {
            if (h.getCliente().getCPF().equals(cliente.getCPF())
                    && h.getFim().isAfter(agora)) {
                resultado.add(h);
            }
        }
        Collections.sort(resultado);
        return resultado;
    }

    private void validarNaoPassou(LocalDateTime inicio) throws HorarioIndisponivelException {
        if (inicio.isBefore(LocalDateTime.now())) {
            throw new HorarioIndisponivelException("Esse horário já passou.");
        }
    }

    private void validarFuncionamento(LocalDateTime inicio, LocalDateTime fim)
            throws HorarioIndisponivelException {
        boolean antesDeAbrir = inicio.toLocalTime().isBefore(ABERTURA);
        boolean depoisDeFechar = fim.toLocalTime().isAfter(FECHAMENTO);
        boolean viraODia = fim.toLocalDate().isAfter(inicio.toLocalDate());
        if (antesDeAbrir || depoisDeFechar || viraODia) {
            throw new HorarioIndisponivelException("Fora do horário de funcionamento ("
                    + ABERTURA + " às " + FECHAMENTO + ").");
        }
    }

    private void validarDisponibilidade(LocalDateTime inicio, LocalDateTime fim)
            throws HorarioIndisponivelException {
        if (existeConflito(inicio, fim)) {
            throw new HorarioIndisponivelException("Esse horário já está ocupado.");
        }
    }

    private boolean existeConflito(LocalDateTime inicio, LocalDateTime fim) {
        for (HorarioAgd h : repositorio.listarTodos()) {
            if (h.conflitaCom(inicio, fim)) {
                return true;
            }
        }
        return false;
    }
}