package AgendamentoHorarios.UI;

import AgendamentoHorarios.Exceptions.ClienteJaExisteException;
import AgendamentoHorarios.Exceptions.ClienteNaoExisteException;
import AgendamentoHorarios.Exceptions.HorarioIndisponivelException;
import AgendamentoHorarios.Exceptions.RepositorioException;
import AgendamentoHorarios.Models.Cliente;
import AgendamentoHorarios.Models.Endereco;
import AgendamentoHorarios.Models.HorarioAgd;
import AgendamentoHorarios.Models.Telefone;
import AgendamentoHorarios.Services.AgendamentoService;
import AgendamentoHorarios.Services.ClienteService;
import AgendamentoHorarios.UI.Dialogos.OperacaoCancelada;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MenuDialogo {

    private static final String[] OPCOES = {
            "Cadastrar cliente",
            "Listar clientes",
            "Consultar cliente",
            "Remover cliente",
            "Agendar horário",
            "Ver agenda de um dia",
            "Ver agendamentos de um cliente",
            "Cancelar agendamento",
            "Sair"
    };
    private static final int SAIR = OPCOES.length - 1;

    private final ClienteService clientes;
    private final AgendamentoService agendamentos;
    private final Dialogos dialogos = new Dialogos();

    public MenuDialogo(ClienteService clientes, AgendamentoService agendamentos) {
        this.clientes = clientes;
        this.agendamentos = agendamentos;
    }

    public void executar() {
        while (true) {
            int opcao;
            try {
                opcao = dialogos.escolherIndice("Escolha uma opção:", OPCOES);
            } catch (OperacaoCancelada fechouMenu) {
                return;
            }
            if (opcao == SAIR) {
                return;
            }
            tratar(opcao);
        }
    }

    private void tratar(int opcao) {
        try {
            switch (opcao) {
                case 0: cadastrarCliente(); break;
                case 1: listarClientes(); break;
                case 2: consultarCliente(); break;
                case 3: removerCliente(); break;
                case 4: agendar(); break;
                case 5: verAgendaDoDia(); break;
                case 6: verAgendamentosDoCliente(); break;
                case 7: cancelarAgendamento(); break;
                default: break;
            }
        } catch (OperacaoCancelada cancelada) {

        } catch (ClienteJaExisteException | ClienteNaoExisteException
                 | HorarioIndisponivelException | RepositorioException
                 | IllegalArgumentException e) {
            dialogos.erro(e.getMessage());
        }
    }



    private void cadastrarCliente() throws ClienteJaExisteException {
        String nome = dialogos.textoObrigatorio("Nome:");
        String cpf = dialogos.textoObrigatorio("CPF:");
        List<Telefone> telefones = lerTelefones(dialogos.texto("Telefones (separe por vírgula):"));
        String email = dialogos.texto("E-mail:");
        Endereco endereco = criarEndereco(dialogos.texto("Endereço:"));

        clientes.cadastrarCliente(new Cliente(nome, cpf, telefones, endereco, email));
        dialogos.info("Cliente cadastrado.");
    }

    private void listarClientes() {
        List<Cliente> lista = clientes.listarTodos();
        if (lista.isEmpty()) {
            dialogos.info("Nenhum cliente cadastrado.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (Cliente c : lista) {
            sb.append(c.getNome()).append(" | CPF: ").append(c.getCPF()).append('\n');
        }
        dialogos.mostrarTexto("Clientes (" + lista.size() + ")", sb.toString());
    }

    private void consultarCliente() throws ClienteNaoExisteException {
        Cliente c = identificarCliente();
        String telefones = clientes.procurarTelefoneCliente(c.getNome(), c.getCPF());
        String email = clientes.procurarEmailCliente(c.getNome(), c.getCPF());
        dialogos.mostrarTexto("Cliente", c + "\n\nTelefones: " + telefones + "\nE-mail: " + email);
    }

    private void removerCliente() throws ClienteNaoExisteException {
        Cliente c = identificarCliente();
        if (!dialogos.confirmar("Remover " + c.getNome() + " e todos os seus agendamentos?")) {
            return;
        }
        clientes.removerCliente(c.getNome(), c.getCPF());
        agendamentos.removerDoCliente(c.getCPF());
        dialogos.info("Cliente removido.");
    }

    private void agendar() throws ClienteNaoExisteException, HorarioIndisponivelException {
        Cliente cliente = identificarCliente();
        LocalDate data = dialogos.data("Data do agendamento");

        List<LocalDateTime> livres = agendamentos.horariosLivres(data);
        if (livres.isEmpty()) {
            dialogos.info("Não há horários livres em " + data.format(Dialogos.DATA) + ".");
            return;
        }

        String[] rotulos = new String[livres.size()];
        for (int i = 0; i < livres.size(); i++) {
            rotulos[i] = livres.get(i).format(Dialogos.HORA);
        }
        int indice = dialogos.escolherIndice("Horários livres em "
                + data.format(Dialogos.DATA) + ":", rotulos);
        LocalDateTime inicio = livres.get(indice);

        HorarioAgd h = agendamentos.agendar(cliente, inicio);
        dialogos.info("Agendado: " + cliente.getNome() + " em "
                + h.getInicio().format(Dialogos.DATA) + " às " + h.getInicio().format(Dialogos.HORA));
    }

    private void verAgendaDoDia() {
        LocalDate data = dialogos.data("Data da agenda");
        List<HorarioAgd> lista = agendamentos.listarPorData(data);
        if (lista.isEmpty()) {
            dialogos.info("Nenhum agendamento em " + data.format(Dialogos.DATA) + ".");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (HorarioAgd h : lista) {
            sb.append(h.getInicio().format(Dialogos.HORA)).append(" - ")
                    .append(h.getFim().format(Dialogos.HORA)).append(" | ")
                    .append(h.getCliente().getNome()).append('\n');
        }
        dialogos.mostrarTexto("Agenda de " + data.format(Dialogos.DATA), sb.toString());
    }

    private void verAgendamentosDoCliente() throws ClienteNaoExisteException {
        Cliente cliente = identificarCliente();
        List<HorarioAgd> lista = agendamentos.listarPorCliente(cliente);
        if (lista.isEmpty()) {
            dialogos.info("Nenhum agendamento futuro para " + cliente.getNome() + ".");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (HorarioAgd h : lista) {
            sb.append(descrever(h)).append('\n');
        }
        dialogos.mostrarTexto("Agendamentos de " + cliente.getNome(), sb.toString());
    }

    private void cancelarAgendamento() throws ClienteNaoExisteException {
        Cliente cliente = identificarCliente();
        List<HorarioAgd> lista = agendamentos.listarPorCliente(cliente);
        if (lista.isEmpty()) {
            dialogos.info("Nenhum agendamento futuro para cancelar.");
            return;
        }

        String[] rotulos = new String[lista.size()];
        for (int i = 0; i < lista.size(); i++) {
            rotulos[i] = descrever(lista.get(i));
        }
        int indice = dialogos.escolherIndice("Qual agendamento cancelar?", rotulos);
        HorarioAgd escolhido = lista.get(indice);

        if (dialogos.confirmar("Cancelar o agendamento de " + descrever(escolhido) + "?")) {
            agendamentos.cancelar(escolhido);
            dialogos.info("Agendamento cancelado.");
        }
    }


    private Cliente identificarCliente() throws ClienteNaoExisteException {
        String nome = dialogos.textoObrigatorio("Nome do cliente:");
        String cpf = dialogos.textoObrigatorio("CPF:");
        return clientes.buscar(nome, cpf);
    }

    private String descrever(HorarioAgd h) {
        return h.getInicio().format(Dialogos.DATA) + " "
                + h.getInicio().format(Dialogos.HORA) + " - " + h.getFim().format(Dialogos.HORA);
    }

    private List<Telefone> lerTelefones(String texto) {
        List<Telefone> lista = new ArrayList<>();
        for (String t : texto.split(",")) {
            if (!t.isBlank()) {
                lista.add(new Telefone(t.trim()));
            }
        }
        return lista;
    }


    private Endereco criarEndereco(String texto) {
        return Endereco.fromArquivo(texto);
    }
}