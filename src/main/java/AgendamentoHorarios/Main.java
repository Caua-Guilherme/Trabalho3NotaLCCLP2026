package AgendamentoHorarios;

import AgendamentoHorarios.Exceptions.RepositorioException;
import AgendamentoHorarios.Repositories.AgendamentoRepositorio;
import AgendamentoHorarios.Repositories.AgendamentoRepositorioArquivo;
import AgendamentoHorarios.Repositories.ClienteRepositorio;
import AgendamentoHorarios.Repositories.ClienteRepositorioArquivo;
import AgendamentoHorarios.Services.AgendamentoService;
import AgendamentoHorarios.Services.ClienteService;
import AgendamentoHorarios.UI.MenuDialogo;

public class Main {

    public static void main(String[] args) {
        try {
            ClienteRepositorio clienteRepo = new ClienteRepositorioArquivo();
            AgendamentoRepositorio agendamentoRepo = new AgendamentoRepositorioArquivo(clienteRepo);

            new MenuDialogo(new ClienteService(clienteRepo),
                    new AgendamentoService(agendamentoRepo)).executar();
        } catch (RepositorioException e) {
            System.out.println("Erro ao iniciar: " + e.getMessage());
        }
    }
}