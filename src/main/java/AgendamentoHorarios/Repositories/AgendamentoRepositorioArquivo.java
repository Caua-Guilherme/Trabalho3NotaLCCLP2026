package AgendamentoHorarios.Repositories;

import AgendamentoHorarios.Exceptions.RepositorioException;
import AgendamentoHorarios.Models.Cliente;
import AgendamentoHorarios.Models.HorarioAgd;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class AgendamentoRepositorioArquivo implements AgendamentoRepositorio {

    private static final String ARQUIVO_PADRAO = "agendamentos.txt";
    private static final String SEPARADOR_CAMPO = ";";

    private static final int TOTAL_CAMPOS = 3;
    private static final int CAMPO_CPF = 0;
    private static final int CAMPO_INICIO = 1;
    private static final int CAMPO_FIM = 2;

    private final Path arquivo;
    private final ClienteRepositorio clientes;
    private final List<HorarioAgd> agendamentos = new ArrayList<>();

    public AgendamentoRepositorioArquivo(ClienteRepositorio clientes) {
        this(clientes, Path.of(ARQUIVO_PADRAO));
    }

    public AgendamentoRepositorioArquivo(ClienteRepositorio clientes, Path arquivo) {
        this.clientes = clientes;
        this.arquivo = arquivo;
        carregar();
    }

    @Override
    public List<HorarioAgd> listarTodos() {
        return Collections.unmodifiableList(agendamentos);
    }

    @Override
    public void adicionar(HorarioAgd agendamento) {
        agendamentos.add(agendamento);
        salvar();
    }

    @Override
    public boolean remover(HorarioAgd agendamento) {
        boolean removeu = agendamentos.remove(agendamento);
        if (removeu) {
            salvar();
        }
        return removeu;
    }

    @Override
    public boolean removerPorCpf(String cpf) {
        String cpfNormalizado = Cliente.normalizarCpf(cpf);
        boolean removeu = false;
        for (int i = agendamentos.size() - 1; i >= 0; i--) {
            if (agendamentos.get(i).getCliente().getCPF().equals(cpfNormalizado)) {
                agendamentos.remove(i);
                removeu = true;
            }
        }
        if (removeu) {
            salvar();
        }
        return removeu;
    }

    private void carregar() {
        if (!Files.exists(arquivo)) {
            return;
        }
        try {
            for (String linha : Files.readAllLines(arquivo, StandardCharsets.UTF_8)) {
                Optional<HorarioAgd> h = converter(linha);
                if (h.isPresent()) {
                    agendamentos.add(h.get());
                }
            }
        } catch (IOException e) {
            throw new RepositorioException("Erro ao ler o arquivo de agendamentos.", e);
        }
    }

    private void salvar() {
        List<String> linhas = new ArrayList<>();
        for (HorarioAgd h : agendamentos) {
            linhas.add(h.toArquivo());
        }
        try {
            Files.write(arquivo, linhas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RepositorioException("Erro ao gravar o arquivo de agendamentos.", e);
        }
    }

    private Optional<HorarioAgd> converter(String linha) {
        String[] p = linha.split(SEPARADOR_CAMPO, -1);
        if (p.length != TOTAL_CAMPOS) {
            return Optional.empty();
        }
        Optional<Cliente> cliente = clientes.buscarPorCpf(p[CAMPO_CPF]);
        if (cliente.isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(new HorarioAgd(cliente.get(),
                    LocalDateTime.parse(p[CAMPO_INICIO]),
                    LocalDateTime.parse(p[CAMPO_FIM])));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }
}