package AgendamentoHorarios;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.JOptionPane;

public class GerenciamentoDeAgendamentos {

    private static final String ARQUIVO = "agendamentos.txt";

    private static final LocalTime ABERTURA = LocalTime.of(9, 0);
    private static final LocalTime FECHAMENTO = LocalTime.of(18, 0);
    private static final int DURACAO_MINUTOS = 30;

    private final GerenciamentoDeClientes central;
    private final List<HorarioAgd> agendamentos = new ArrayList<>();

    public GerenciamentoDeAgendamentos(GerenciamentoDeClientes central) {
        this.central = central;
        carregar();
    }

    private void carregar() {
        File arquivo = new File(ARQUIVO);
        if (!arquivo.exists()) {
            return;
        }
        try (BufferedReader br = new BufferedReader(
                new FileReader(arquivo, StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                String[] p = linha.split(";", -1);
                if (p.length != 3) {
                    continue;
                }
                try {
                    Cliente c = central.buscarPorCpf(p[0]);
                    agendamentos.add(new HorarioAgd(c,
                            LocalDateTime.parse(p[1]), LocalDateTime.parse(p[2])));
                } catch (ClienteNaoExisteException | DateTimeParseException e) {

                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Erro ao ler agendamentos: " + e.getMessage());
        }
    }

    private void salvar() {
        try (BufferedWriter bw = new BufferedWriter(
                new FileWriter(ARQUIVO, StandardCharsets.UTF_8))) {
            for (HorarioAgd h : agendamentos) {
                bw.write(h.toArquivo());
                bw.newLine();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Erro ao gravar agendamentos: " + e.getMessage());
        }
    }

    public HorarioAgd agendar(Cliente cliente, LocalDateTime inicio)
            throws HorarioIndisponivelException {
        LocalDateTime fim = inicio.plusMinutes(DURACAO_MINUTOS);

        if (inicio.isBefore(LocalDateTime.now())) {
            throw new HorarioIndisponivelException("Esse horário já passou.");
        }
        if (inicio.toLocalTime().isBefore(ABERTURA)
                || fim.toLocalTime().isAfter(FECHAMENTO)
                || fim.toLocalDate().isAfter(inicio.toLocalDate())) {
            throw new HorarioIndisponivelException("Fora do horário de funcionamento ("
                    + ABERTURA + " às " + FECHAMENTO + ").");
        }
        if (!ocupadoPorOutro(inicio, fim)) {
            HorarioAgd h = new HorarioAgd(cliente, inicio, fim);
            agendamentos.add(h);
            salvar();
            return h;
        }
        throw new HorarioIndisponivelException("Esse horário já está ocupado.");
    }

    public boolean cancelar(HorarioAgd h) {
        boolean removeu = agendamentos.remove(h);
        if (removeu) {
            salvar();
        }
        return removeu;
    }

    public void removerDoCliente(String cpf) {
        String cpfNormalizado = Cliente.normalizarCpf(cpf);
        agendamentos.removeIf(h -> h.getCliente().getCPF().equals(cpfNormalizado));
        salvar();
    }

    public List<LocalDateTime> horariosLivres(LocalDate data) {
        List<LocalDateTime> livres = new ArrayList<>();
        LocalDateTime atual = LocalDateTime.of(data, ABERTURA);
        LocalDateTime limite = LocalDateTime.of(data, FECHAMENTO);
        LocalDateTime agora = LocalDateTime.now();

        while (!atual.plusMinutes(DURACAO_MINUTOS).isAfter(limite)) {
            LocalDateTime fim = atual.plusMinutes(DURACAO_MINUTOS);
            if (atual.isAfter(agora) && !ocupadoPorOutro(atual, fim)) {
                livres.add(atual);
            }
            atual = fim;
        }
        return livres;
    }

    public List<HorarioAgd> listarPorData(LocalDate data) {
        List<HorarioAgd> lista = new ArrayList<>();
        for (HorarioAgd h : agendamentos) {
            if (h.getInicio().toLocalDate().equals(data)) {
                lista.add(h);
            }
        }
        lista.sort(Comparator.comparing(HorarioAgd::getInicio));
        return lista;
    }

    public List<HorarioAgd> listarPorCliente(Cliente cliente) {
        List<HorarioAgd> lista = new ArrayList<>();
        for (HorarioAgd h : agendamentos) {
            if (h.getCliente().getCPF().equals(cliente.getCPF())
                    && h.getFim().isAfter(LocalDateTime.now())) {
                lista.add(h);
            }
        }
        lista.sort(Comparator.comparing(HorarioAgd::getInicio));
        return lista;
    }

    private boolean ocupadoPorOutro(LocalDateTime inicio, LocalDateTime fim) {
        for (HorarioAgd h : agendamentos) {
            if (h.conflitaCom(inicio, fim)) {
                return true;
            }
        }
        return false;
    }
}