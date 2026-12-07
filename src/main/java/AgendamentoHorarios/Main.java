package AgendamentoHorarios;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class Main {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private static String ler(String mensagem) {
        String texto = JOptionPane.showInputDialog(mensagem);
        return texto == null ? "" : texto.trim();
    }

    private static void mostrar(String mensagem) {
        JOptionPane.showMessageDialog(null, mensagem);
    }

    public static void main(String[] args) {
        GerenciamentoDeClientes central = new GerenciamentoDeClientes();
        GerenciamentoDeAgendamentos agenda = new GerenciamentoDeAgendamentos(central);
        boolean continuar = true;

        while (continuar) {
            String opt = ler("=== CLIENTES ===\n"
                    + "1. Cadastrar cliente\n2. Remover cliente\n3. Procurar cliente\n"
                    + "4. Ver telefone\n5. Ver e-mail\n6. Ver endereço\n"
                    + "=== AGENDA ===\n"
                    + "7. Agendar horário\n8. Cancelar agendamento\n"
                    + "9. Ver horários livres\n10. Meus agendamentos\n"
                    + "11. Agenda do dia\n"
                    + "0. Sair");
            try {
                switch (opt) {
                    case "1": cadastrar(central); break;
                    case "2": remover(central, agenda); break;
                    case "3": consultar(central, 3); break;
                    case "4": consultar(central, 4); break;
                    case "5": consultar(central, 5); break;
                    case "6": consultar(central, 6); break;
                    case "7": agendar(central, agenda); break;
                    case "8": cancelar(central, agenda); break;
                    case "9": verLivres(agenda); break;
                    case "10": meusAgendamentos(central, agenda); break;
                    case "11": agendaDoDia(agenda); break;
                    case "0":
                    case "": // Cancelar ou vazio
                        continuar = false;
                        break;
                    default:
                        mostrar("Opção inválida!");
                }
            } catch (ClienteJaExisteException | ClienteNaoExisteException
                     | HorarioIndisponivelException e) {
                mostrar(e.getMessage());
            }
        }
    }

    private static void cadastrar(GerenciamentoDeClientes central)
            throws ClienteJaExisteException {
        String nome = ler("Nome:");
        String cpf = ler("CPF:");
        if (nome.isEmpty() || Cliente.normalizarCpf(cpf).isEmpty()) {
            mostrar("Nome e CPF são obrigatórios.");
            return;
        }
        List<Telefone> tels = new ArrayList<>();
        for (String t : ler("Telefone(s), separados por vírgula:").split(",")) {
            if (!t.trim().isEmpty()) {
                tels.add(new Telefone(t.trim()));
            }
        }
        String email = ler("E-mail:");
        Endereco end = new Endereco(ler("Número:"), ler("Logradouro:"),
                ler("Bairro:"), ler("Cidade:"), ler("Estado:"));

        central.cadastrarCliente(new Cliente(nome, cpf, tels, end, email));
        mostrar("Cliente cadastrado!");
    }

    private static void remover(GerenciamentoDeClientes central, GerenciamentoDeAgendamentos agenda)
            throws ClienteNaoExisteException {
        String[] id = lerNomeECpf();
        if (id == null) return;
        central.removerCliente(id[0], id[1]);
        agenda.removerDoCliente(id[1]);
        mostrar("Cliente removido!");
    }

    private static void consultar(GerenciamentoDeClientes central, int tipo)
            throws ClienteNaoExisteException {
        String[] id = lerNomeECpf();
        if (id == null) return;
        switch (tipo) {
            case 3: mostrar(central.procurarCliente(id[0], id[1])); break;
            case 4: mostrar(central.procurarTelefoneCliente(id[0], id[1])); break;
            case 5: mostrar(central.procurarEmailCliente(id[0], id[1])); break;
            default: mostrar(central.procurarEnderecoCliente(id[0], id[1]).toString());
        }
    }

    private static void agendar(GerenciamentoDeClientes central, GerenciamentoDeAgendamentos agenda)
            throws ClienteNaoExisteException, HorarioIndisponivelException {
        String[] id = lerNomeECpf();
        if (id == null) return;
        Cliente cliente = central.buscar(id[0], id[1]);

        LocalDate data = lerData();
        if (data == null) return;

        List<LocalDateTime> livres = agenda.horariosLivres(data);
        if (livres.isEmpty()) {
            mostrar("Não há horários livres em " + data.format(DATA) + ".");
            return;
        }

        StringBuilder sb = new StringBuilder("Horários livres em " + data.format(DATA) + ":\n");
        for (int i = 0; i < livres.size(); i++) {
            sb.append(i + 1).append(") ").append(livres.get(i).format(HORA)).append("\n");
        }
        sb.append("\nDigite o número do horário:");

        int idx = lerIndice(sb.toString(), livres.size());
        if (idx < 0) return;

        HorarioAgd h = agenda.agendar(cliente, livres.get(idx));
        mostrar("Agendado!\n" + h);
    }

    private static void cancelar(GerenciamentoDeClientes central, GerenciamentoDeAgendamentos agenda)
            throws ClienteNaoExisteException {
        String[] id = lerNomeECpf();
        if (id == null) return;
        Cliente cliente = central.buscar(id[0], id[1]);

        List<HorarioAgd> lista = agenda.listarPorCliente(cliente);
        if (lista.isEmpty()) {
            mostrar("Você não tem agendamentos futuros.");
            return;
        }

        StringBuilder sb = new StringBuilder("Seus agendamentos:\n");
        for (int i = 0; i < lista.size(); i++) {
            sb.append(i + 1).append(") ").append(lista.get(i)).append("\n");
        }
        sb.append("\nDigite o número do agendamento a cancelar:");

        int idx = lerIndice(sb.toString(), lista.size());
        if (idx < 0) return;

        agenda.cancelar(lista.get(idx));
        mostrar("Agendamento cancelado!");
    }

    private static void verLivres(GerenciamentoDeAgendamentos agenda) {
        LocalDate data = lerData();
        if (data == null) return;

        List<LocalDateTime> livres = agenda.horariosLivres(data);
        if (livres.isEmpty()) {
            mostrar("Não há horários livres em " + data.format(DATA) + ".");
            return;
        }
        StringBuilder sb = new StringBuilder("Horários livres em " + data.format(DATA) + ":\n");
        for (LocalDateTime h : livres) {
            sb.append(h.format(HORA)).append("  ");
        }
        mostrar(sb.toString());
    }

    private static void meusAgendamentos(GerenciamentoDeClientes central, GerenciamentoDeAgendamentos agenda)
            throws ClienteNaoExisteException {
        String[] id = lerNomeECpf();
        if (id == null) return;
        Cliente cliente = central.buscar(id[0], id[1]);

        List<HorarioAgd> lista = agenda.listarPorCliente(cliente);
        if (lista.isEmpty()) {
            mostrar("Nenhum agendamento futuro.");
            return;
        }
        StringBuilder sb = new StringBuilder("Seus agendamentos:\n");
        for (HorarioAgd h : lista) {
            sb.append(h).append("\n");
        }
        mostrar(sb.toString());
    }

    private static void agendaDoDia(GerenciamentoDeAgendamentos agenda) {
        LocalDate data = lerData();
        if (data == null) return;

        List<HorarioAgd> lista = agenda.listarPorData(data);
        if (lista.isEmpty()) {
            mostrar("Nenhum agendamento em " + data.format(DATA) + ".");
            return;
        }
        StringBuilder sb = new StringBuilder("Agenda de " + data.format(DATA) + ":\n");
        for (HorarioAgd h : lista) {
            sb.append(h).append("\n");
        }
        mostrar(sb.toString());
    }

    private static String[] lerNomeECpf() {
        String nome = ler("Nome:");
        String cpf = ler("CPF:");
        if (nome.isEmpty() || Cliente.normalizarCpf(cpf).isEmpty()) {
            mostrar("Nome e CPF são obrigatórios.");
            return null;
        }
        return new String[]{nome, cpf};
    }

    private static LocalDate lerData() {
        String texto = ler("Data (dd/MM/yyyy):");
        if (texto.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(texto, DATA);
        } catch (DateTimeParseException e) {
            mostrar("Data inválida. Use o formato dd/MM/yyyy, por exemplo 25/12/2026.");
            return null;
        }
    }

    private static int lerIndice(String pergunta, int total) {
        String r = ler(pergunta);
        try {
            int idx = Integer.parseInt(r) - 1;
            if (idx >= 0 && idx < total) {
                return idx;
            }
        } catch (NumberFormatException e) {

        }
        mostrar("Escolha inválida.");
        return -1;
    }
}
//eu não aguento maaaaaaaaaaaaaaaaaaaaaaaaaaaaais :(