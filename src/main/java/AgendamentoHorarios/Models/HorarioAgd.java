package AgendamentoHorarios.Models;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class HorarioAgd implements Comparable<HorarioAgd> {
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private Cliente cliente;
    private LocalDateTime inicio;
    private LocalDateTime fim;

    public HorarioAgd(Cliente cliente, LocalDateTime inicio, LocalDateTime fim) {
        this.cliente = cliente;
        this.inicio = inicio;
        this.fim = fim;
    }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public LocalDateTime getInicio() { return inicio; }
    public void setInicio(LocalDateTime inicio) { this.inicio = inicio; }

    public LocalDateTime getFim() { return fim; }
    public void setFim(LocalDateTime fim) { this.fim = fim; }

    public boolean conflitaCom(LocalDateTime outroInicio, LocalDateTime outroFim) {
        return outroInicio.isBefore(fim) && outroFim.isAfter(inicio);
    }

    public String toArquivo() {
        return cliente.getCPF() + ";" + inicio + ";" + fim;
    }

    @Override
    public int compareTo(HorarioAgd outro) {
        return inicio.compareTo(outro.inicio);
    }

    @Override
    public String toString() {
        return inicio.format(DATA_HORA) + " às " + fim.format(HORA)
                + " - " + cliente.getNome();
    }
}